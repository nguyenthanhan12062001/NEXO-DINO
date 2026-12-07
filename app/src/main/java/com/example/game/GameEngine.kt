package com.example.game

import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

enum class ObstacleKind {
    CACTUS_SMALL,
    CACTUS_TALL,
    CACTUS_CLUSTER,
    PTERO_LOW,   // Skims low over ground -> must JUMP
    PTERO_MID,   // Head height -> DUCK underneath or high-jump over
    PTERO_HIGH   // Flies high overhead -> run/duck safely, panic-jumping hits it
}

class ObstacleSlot {
    var active: Boolean = false
    var kind: ObstacleKind = ObstacleKind.CACTUS_SMALL
    var x: Float = 0f          // Normalized world units (0..1000 width)
    var yOffset: Float = 0f    // Height above ground in world units
    var width: Float = 36f
    var height: Float = 54f
    var scored: Boolean = false
    var hitPlayer: Boolean = false
    var wingPhase: Float = 0f
}

class DustParticle {
    var active: Boolean = false
    var x: Float = 0f
    var y: Float = 0f
    var vx: Float = 0f
    var vy: Float = 0f
    var life: Float = 0f
    var maxLife: Float = 0.4f
    var size: Float = 4f
}

class SpeedLine {
    var active: Boolean = false
    var x: Float = 0f
    var y: Float = 0f
    var length: Float = 40f
    var speedFactor: Float = 1.4f
}

/**
 * Pure Kotlin Chrome-Dino-style endless runner simulation:
 * - Balanced two-stage acceleration curve (~22s early glide to left anchor, ~120s to MAX_SPEED)
 * - Variable jump height, mid-air fast fall with heavy-landing dust burst, and collision hitstop
 * - 3 cactus types + 3 pterodactyl altitudes + curated 2-obstacle rhythm waves above 300 pts
 * - Fixed-capacity object pools (zero per-frame allocations)
 */
class GameEngine(
    obstaclePoolCapacity: Int = 16,
    particlePoolCapacity: Int = 32,
    speedLinePoolCapacity: Int = 14,
    private val random: Random = Random.Default
) {
    companion object {
        const val WORLD_WIDTH = 1000f

        // Runner X placement: starts near screen center at slow speed, glides left as speed ramps up,
        // then stabilizes at DINO_LEFT_SETTLE_X once high speed is reached.
        const val DINO_START_CENTER_X = 430f
        const val DINO_LEFT_SETTLE_X = 128f
        const val DINO_X = DINO_LEFT_SETTLE_X

        // Hitbox & sprite dimensions matching 22x24 standing and 28x14 ducking ratios
        const val DINO_STAND_WIDTH = 56f
        const val DINO_STAND_HEIGHT = 62f
        const val DINO_DUCK_WIDTH = 72f
        const val DINO_DUCK_HEIGHT = 36f

        // Rebalanced Chrome Dino pacing & gravity curve
        const val START_SPEED = 320f
        const val BASE_SPEED = START_SPEED
        const val LEFT_SETTLE_SPEED = 560f
        const val MAX_SPEED = 1020f
        const val EARLY_ACCEL_SCORE = 400f
        const val SPEED_PER_SCORE = 0.21f
        const val JUMP_VELOCITY = 820f
        const val GRAVITY = 2650f
        const val MIN_VARIABLE_JUMP_HEIGHT = 34f
        const val JUMP_CUT_GRAVITY_MULT = 2.25f
        const val FAST_FALL_GRAVITY_MULT = 3.2f
        const val LANDING_SQUASH_DURATION = 0.09f
        const val HITSTOP_DURATION = 0.055f
        const val INVULNERABLE_DURATION = 1.35f
        const val JUMP_BUFFER_WINDOW = 0.11f
    }

    val obstacles = Array(obstaclePoolCapacity.coerceAtLeast(8)) { ObstacleSlot() }
    val dustParticles = Array(particlePoolCapacity.coerceAtLeast(8)) { DustParticle() }
    val speedLines = Array(speedLinePoolCapacity.coerceAtLeast(4)) { SpeedLine() }

    var score: Int = 0
        private set
    var distanceScoreAccum: Float = 0f
        private set
    var survivalSeconds: Float = 0f
        private set
    var obstaclesPassed: Int = 0
        private set
    var lives: Int = 3
        private set
    var isDead: Boolean = false
        private set
    var speed: Float = START_SPEED
        private set

    var dinoX: Float = DINO_START_CENTER_X
        private set
    var dinoY: Float = 0f // height above ground (>= 0)
        private set
    var dinoVy: Float = 0f
        private set
    var isDucking: Boolean = false
        private set
    var isJumpHeld: Boolean = false
        private set
    var invulnerableTimer: Float = 0f
        private set
    var squashTimer: Float = 0f
        private set
    var hitstopTimer: Float = 0f
        private set
    var traumaShake: Float = 0f
        private set
    var runAnimTimer: Float = 0f
        private set
    var groundScrollOffset: Float = 0f
        private set
    var mountainScrollOffset: Float = 0f
        private set
    var cloudScrollOffset: Float = 0f
        private set

    private var jumpBufferedTimer: Float = 0f
    private var nextSpawnDistance: Float = 480f
    private var distanceSinceLastSpawn: Float = 0f
    private var dustEmitTimer: Float = 0f
    private var speedLineTimer: Float = 0f
    private var lastMilestoneReached: Int = 0
    private var wasFastFallingInAir: Boolean = false
    private var pendingWaveKind: ObstacleKind? = null

    data class StepEvents(
        val jumped: Boolean = false,
        val landed: Boolean = false,
        val heavyLanded: Boolean = false,
        val hitObstacle: Boolean = false,
        val milestoneReached: Int? = null,
        val gameOver: Boolean = false
    )

    val currentDinoPose: DinoPose
        get() = when {
            isDead || lives <= 0 -> DinoPose.DEAD
            dinoY > 2f -> if (dinoVy >= -45f) DinoPose.JUMP else DinoPose.FALL
            squashTimer > 0f -> DinoPose.LAND
            isDucking -> if (((runAnimTimer * 9f).toInt() % 2) == 0) DinoPose.DUCK_1 else DinoPose.DUCK_2
            else -> if (((runAnimTimer * 8f).toInt() % 2) == 0) DinoPose.RUN_1 else DinoPose.RUN_2
        }

    fun reset() {
        score = 0
        distanceScoreAccum = 0f
        survivalSeconds = 0f
        obstaclesPassed = 0
        lives = 3
        isDead = false
        speed = START_SPEED
        dinoX = DINO_START_CENTER_X
        dinoY = 0f
        dinoVy = 0f
        isDucking = false
        isJumpHeld = false
        invulnerableTimer = 0f
        squashTimer = 0f
        hitstopTimer = 0f
        traumaShake = 0f
        runAnimTimer = 0f
        groundScrollOffset = 0f
        mountainScrollOffset = 0f
        cloudScrollOffset = 0f
        jumpBufferedTimer = 0f
        nextSpawnDistance = 480f
        distanceSinceLastSpawn = 0f
        dustEmitTimer = 0f
        speedLineTimer = 0f
        lastMilestoneReached = 0
        wasFastFallingInAir = false
        pendingWaveKind = null
        for (o in obstacles) o.active = false
        for (p in dustParticles) p.active = false
        for (s in speedLines) s.active = false
    }

    fun onJumpPressed() {
        isJumpHeld = true
        jumpBufferedTimer = JUMP_BUFFER_WINDOW
    }

    fun onJumpReleased() {
        isJumpHeld = false
    }

    fun onDuckStateChanged(ducking: Boolean) {
        isDucking = ducking
    }

    fun step(
        rawDt: Float,
        maxDustParticles: Int,
        maxSpeedLines: Int,
        pixelEffectsEnabled: Boolean
    ): StepEvents {
        val dt = rawDt.coerceIn(0.001f, 0.05f)
        if (lives <= 0 || isDead) {
            isDead = true
            return StepEvents(gameOver = true)
        }

        // Tactile collision hitstop freezes action briefly (~55ms) before resuming
        if (hitstopTimer > 0f) {
            hitstopTimer = max(0f, hitstopTimer - dt)
            return StepEvents()
        }

        var jumped = false
        var landed = false
        var heavyLanded = false
        var hit = false
        var milestone: Int? = null

        survivalSeconds += dt
        // Rebalanced two-stage acceleration: ~22s smooth glide into cruise speed, gradual climb to MAX_SPEED
        val s = distanceScoreAccum
        speed = if (s <= EARLY_ACCEL_SCORE) {
            START_SPEED + (s / EARLY_ACCEL_SCORE) * (LEFT_SETTLE_SPEED - START_SPEED)
        } else {
            min(MAX_SPEED, LEFT_SETTLE_SPEED + (s - EARLY_ACCEL_SCORE) * SPEED_PER_SCORE)
        }

        // Smoothly glide Dino from near center (430f) toward left anchor (128f) in sync with acceleration
        val accelProgress = ((speed - START_SPEED) / (LEFT_SETTLE_SPEED - START_SPEED)).coerceIn(0f, 1f)
        val smoothT = accelProgress * accelProgress * (3f - 2f * accelProgress)
        val targetX = DINO_START_CENTER_X + (DINO_LEFT_SETTLE_X - DINO_START_CENTER_X) * smoothT
        val blend = min(1f, dt * 7f)
        dinoX = (dinoX + (targetX - dinoX) * blend).coerceIn(DINO_LEFT_SETTLE_X, DINO_START_CENTER_X)

        // Score advances smoothly with distance traveled
        val dx = speed * dt
        distanceScoreAccum += dx * 0.042f
        val newScore = distanceScoreAccum.toInt()
        if (newScore > score) {
            score = newScore
            val milestoneBucket = (score / 100) * 100
            if (milestoneBucket >= 100 && milestoneBucket > lastMilestoneReached) {
                lastMilestoneReached = milestoneBucket
                milestone = milestoneBucket
            }
        }

        // Scroll ground & parallax layers right-to-left synced with gameplay speed
        groundScrollOffset = (groundScrollOffset + dx) % 1000f
        mountainScrollOffset = (mountainScrollOffset + dx * 0.16f) % 1000f
        cloudScrollOffset = (cloudScrollOffset + dx * 0.06f) % 1000f
        runAnimTimer += dt * (speed / 440f)

        if (invulnerableTimer > 0f) invulnerableTimer = max(0f, invulnerableTimer - dt)
        if (squashTimer > 0f) squashTimer = max(0f, squashTimer - dt)
        if (traumaShake > 0f) traumaShake = max(0f, traumaShake - dt * 2.6f)
        if (jumpBufferedTimer > 0f) jumpBufferedTimer = max(0f, jumpBufferedTimer - dt)

        // Execute jump if grounded and buffered
        if (jumpBufferedTimer > 0f && dinoY <= 0.5f) {
            dinoY = 0f
            dinoVy = JUMP_VELOCITY
            jumpBufferedTimer = 0f
            squashTimer = 0f
            isDucking = false
            wasFastFallingInAir = false
            jumped = true
            if (pixelEffectsEnabled) spawnDustBurst(maxDustParticles, count = 4)
        }

        // Vertical physics with variable jump height & mid-air fast fall (never hovers)
        if (dinoY > 0f || dinoVy > 0f) {
            if (isDucking && dinoY > 12f) {
                wasFastFallingInAir = true
            }
            val gravMult = when {
                isDucking && dinoVy <= 0f -> FAST_FALL_GRAVITY_MULT
                isDucking && dinoVy > 0f -> 2.8f
                !isJumpHeld && dinoVy > 0f && dinoY >= MIN_VARIABLE_JUMP_HEIGHT -> JUMP_CUT_GRAVITY_MULT
                else -> 1f
            }
            dinoVy -= GRAVITY * gravMult * dt
            dinoY += dinoVy * dt
            if (dinoY <= 0f) {
                dinoY = 0f
                dinoVy = 0f
                squashTimer = LANDING_SQUASH_DURATION
                landed = true
                if (wasFastFallingInAir) {
                    heavyLanded = true
                    traumaShake = max(traumaShake, 0.18f)
                    if (pixelEffectsEnabled) spawnDustBurst(maxDustParticles, count = 7)
                } else if (pixelEffectsEnabled) {
                    spawnDustBurst(maxDustParticles, count = 4)
                }
                wasFastFallingInAir = false
            }
        } else if (pixelEffectsEnabled) {
            wasFastFallingInAir = false
            dustEmitTimer += dt
            if (dustEmitTimer >= 0.095f) {
                dustEmitTimer = 0f
                spawnDustBurst(maxDustParticles, count = 1)
            }
        }

        // Update dust particles
        for (p in dustParticles) {
            if (!p.active) continue
            p.life -= dt
            if (p.life <= 0f) {
                p.active = false
            } else {
                p.x += p.vx * dt
                p.y += p.vy * dt
            }
        }

        // Update speed lines when running fast
        if (pixelEffectsEnabled && speed > LEFT_SETTLE_SPEED - 20f) {
            speedLineTimer += dt
            if (speedLineTimer >= 0.14f) {
                speedLineTimer = 0f
                spawnSpeedLine(maxSpeedLines)
            }
        }
        for (line in speedLines) {
            if (!line.active) continue
            line.x -= speed * line.speedFactor * dt
            if (line.x + line.length < -20f) line.active = false
        }

        // Spawn obstacles & curated 2-obstacle rhythm waves respecting invariant minimum safe gap
        distanceSinceLastSpawn += dx
        if (distanceSinceLastSpawn >= nextSpawnDistance) {
            val isWaveFollowUp = pendingWaveKind != null
            val spawnedKind = spawnObstacle()
            distanceSinceLastSpawn = 0f
            nextSpawnDistance = if (pendingWaveKind != null) {
                // Curated rhythm follow-up spacing: still strictly exceeds air span + landing reaction buffer
                val jumpAirTime = (2f * JUMP_VELOCITY) / GRAVITY
                val minJumpSpan = speed * jumpAirTime
                minJumpSpan + 145f + speed * 0.14f
            } else if (isWaveFollowUp) {
                computeGuaranteedSafeGap(speed) * 1.08f
            } else {
                computeGuaranteedSafeGap(speed)
            }
            if (spawnedKind != null && !isWaveFollowUp && score >= 300 && random.nextFloat() < 0.28f) {
                pendingWaveKind = when (spawnedKind) {
                    ObstacleKind.CACTUS_SMALL -> if (random.nextBoolean()) ObstacleKind.PTERO_MID else ObstacleKind.CACTUS_SMALL
                    ObstacleKind.PTERO_LOW -> ObstacleKind.PTERO_HIGH
                    else -> null
                }
            }
        }

        // Player hitbox strictly coupled to current `dinoX` and posture
        val crouching = isDucking && dinoY <= 2f
        val dinoW = if (crouching) DINO_DUCK_WIDTH else DINO_STAND_WIDTH
        val dinoH = if (crouching) DINO_DUCK_HEIGHT else DINO_STAND_HEIGHT
        val pLeft = dinoX + if (crouching) 8f else 10f
        val pRight = dinoX + dinoW - if (crouching) 8f else 10f
        val pBottom = dinoY + 3f
        val pTop = dinoY + dinoH - if (crouching) 4f else 6f

        for (o in obstacles) {
            if (!o.active) continue
            // Pterodactyls fly slightly faster than ground speed at higher scores like Chrome Dino
            val obsSpeed = if (o.kind == ObstacleKind.PTERO_LOW ||
                o.kind == ObstacleKind.PTERO_MID ||
                o.kind == ObstacleKind.PTERO_HIGH
            ) {
                dx * 1.04f
            } else {
                dx
            }
            o.x -= obsSpeed
            if (o.kind == ObstacleKind.PTERO_LOW ||
                o.kind == ObstacleKind.PTERO_MID ||
                o.kind == ObstacleKind.PTERO_HIGH
            ) {
                o.wingPhase += dt * 9f
            }

            if (!o.scored && o.x + o.width < dinoX) {
                o.scored = true
                obstaclesPassed++
            }

            if (o.x + o.width < -60f) {
                o.active = false
                continue
            }

            if (!o.hitPlayer && invulnerableTimer <= 0f) {
                val oLeft = o.x + 6f
                val oRight = o.x + o.width - 6f
                val oBottom = o.yOffset + 3f
                val oTop = o.yOffset + o.height - 5f
                val overlaps = pRight > oLeft && pLeft < oRight && pTop > oBottom && pBottom < oTop
                if (overlaps) {
                    o.hitPlayer = true
                    lives = max(0, lives - 1)
                    if (lives <= 0) {
                        isDead = true
                        invulnerableTimer = 0f
                    } else {
                        invulnerableTimer = INVULNERABLE_DURATION
                        hitstopTimer = HITSTOP_DURATION
                    }
                    traumaShake = 1.0f
                    hit = true
                }
            }
        }

        return StepEvents(
            jumped = jumped,
            landed = landed,
            heavyLanded = heavyLanded,
            hitObstacle = hit,
            milestoneReached = milestone,
            gameOver = isDead || lives <= 0
        )
    }

    /**
     * Gameplay Invariant: Always guarantees enough horizontal space to land from a full jump
     * and react before the next obstacle arrives across all speeds up to MAX_SPEED.
     */
    fun computeGuaranteedSafeGap(currentSpeed: Float): Float {
        val speedNorm = ((currentSpeed - START_SPEED) / (MAX_SPEED - START_SPEED)).coerceIn(0f, 1f)
        val jumpAirTime = (2f * JUMP_VELOCITY) / GRAVITY
        val minJumpSpan = currentSpeed * jumpAirTime
        val reactionBuffer = 175f + (currentSpeed * 0.17f)
        val minSafeGap = minJumpSpan + reactionBuffer
        val maxRandomExtra = 250f - (speedNorm * 85f)
        val randomExtra = random.nextFloat() * maxRandomExtra
        return minSafeGap + randomExtra
    }

    private fun spawnObstacle(): ObstacleKind? {
        val slot = obstacles.firstOrNull { !it.active } ?: return null
        val forced = pendingWaveKind
        pendingWaveKind = null

        val allowPtero = score >= 160
        val allowCluster = score >= 70
        val roll = random.nextFloat()
        val kind = forced ?: when {
            allowPtero && roll > 0.88f -> ObstacleKind.PTERO_HIGH
            allowPtero && roll > 0.74f -> ObstacleKind.PTERO_MID
            allowPtero && roll > 0.62f -> ObstacleKind.PTERO_LOW
            allowCluster && roll > 0.36f -> ObstacleKind.CACTUS_CLUSTER
            roll > 0.18f -> ObstacleKind.CACTUS_TALL
            else -> ObstacleKind.CACTUS_SMALL
        }
        slot.active = true
        slot.kind = kind
        slot.x = WORLD_WIDTH + 40f
        slot.scored = false
        slot.hitPlayer = false
        slot.wingPhase = 0f
        when (kind) {
            ObstacleKind.CACTUS_SMALL -> {
                slot.yOffset = 0f; slot.width = 30f; slot.height = 46f
            }
            ObstacleKind.CACTUS_TALL -> {
                slot.yOffset = 0f; slot.width = 34f; slot.height = 66f
            }
            ObstacleKind.CACTUS_CLUSTER -> {
                slot.yOffset = 0f; slot.width = 64f; slot.height = 50f
            }
            ObstacleKind.PTERO_LOW -> {
                // Skims just above ground -> must JUMP over
                slot.yOffset = 12f; slot.width = 56f; slot.height = 34f
            }
            ObstacleKind.PTERO_MID -> {
                // Passes right across standing head (40..74) -> DUCK clears safely (top 32)
                slot.yOffset = 40f; slot.width = 56f; slot.height = 34f
            }
            ObstacleKind.PTERO_HIGH -> {
                // Overhead flight (68..100) -> standing & ducking pass cleanly underneath; high jump collides
                slot.yOffset = 68f; slot.width = 56f; slot.height = 32f
            }
        }
        return kind
    }

    private fun spawnDustBurst(maxActive: Int, count: Int) {
        var activeCount = dustParticles.count { it.active }
        var spawned = 0
        for (p in dustParticles) {
            if (activeCount >= maxActive || spawned >= count) break
            if (!p.active) {
                p.active = true
                p.x = dinoX + 12f + random.nextFloat() * 14f
                p.y = 2f + random.nextFloat() * 6f
                p.vx = -(80f + random.nextFloat() * 120f)
                p.vy = 20f + random.nextFloat() * 65f
                p.maxLife = 0.28f + random.nextFloat() * 0.16f
                p.life = p.maxLife
                p.size = 4f + random.nextFloat() * 4f
                activeCount++
                spawned++
            }
        }
    }

    private fun spawnSpeedLine(maxActive: Int) {
        if (speedLines.count { it.active } >= maxActive) return
        val slot = speedLines.firstOrNull { !it.active } ?: return
        slot.active = true
        slot.x = WORLD_WIDTH + 20f
        slot.y = 40f + random.nextFloat() * 240f
        slot.length = 38f + random.nextFloat() * 45f
        slot.speedFactor = 1.3f + random.nextFloat() * 0.5f
    }
}
