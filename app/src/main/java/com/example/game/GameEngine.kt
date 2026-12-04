package com.example.game

import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

enum class ObstacleKind {
    CACTUS_SMALL,
    CACTUS_TALL,
    CACTUS_CLUSTER,
    PTERO_LOW,   // Jumpable
    PTERO_MID    // Duckable at head height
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
 * Pure Kotlin endless runner simulation using fixed-capacity object pools (zero per-frame allocations).
 * World space: width = 1000f, ground line at 75% screen height, Dino positioned around x = 175f.
 */
class GameEngine(
    obstaclePoolCapacity: Int = 16,
    particlePoolCapacity: Int = 32,
    speedLinePoolCapacity: Int = 14,
    private val random: Random = Random.Default
) {
    companion object {
        const val WORLD_WIDTH = 1000f
        const val DINO_X = 175f
        const val DINO_STAND_WIDTH = 52f
        const val DINO_STAND_HEIGHT = 64f
        const val DINO_DUCK_WIDTH = 70f
        const val DINO_DUCK_HEIGHT = 36f
        const val BASE_SPEED = 420f
        const val MAX_SPEED = 980f
        const val JUMP_VELOCITY = 760f
        const val GRAVITY = 2150f
        const val FAST_FALL_GRAVITY_MULT = 2.4f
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
    var speed: Float = BASE_SPEED
        private set

    var dinoY: Float = 0f // height above ground (>= 0)
        private set
    var dinoVy: Float = 0f
        private set
    var isDucking: Boolean = false
        private set
    var invulnerableTimer: Float = 0f
        private set
    var squashTimer: Float = 0f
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
    private var nextSpawnDistance: Float = 360f
    private var distanceSinceLastSpawn: Float = 0f
    private var dustEmitTimer: Float = 0f
    private var speedLineTimer: Float = 0f
    private var lastMilestoneReached: Int = 0

    data class StepEvents(
        val jumped: Boolean = false,
        val landed: Boolean = false,
        val hitObstacle: Boolean = false,
        val milestoneReached: Int? = null,
        val gameOver: Boolean = false
    )

    fun reset() {
        score = 0
        distanceScoreAccum = 0f
        survivalSeconds = 0f
        obstaclesPassed = 0
        lives = 3
        speed = BASE_SPEED
        dinoY = 0f
        dinoVy = 0f
        isDucking = false
        invulnerableTimer = 0f
        squashTimer = 0f
        traumaShake = 0f
        runAnimTimer = 0f
        groundScrollOffset = 0f
        mountainScrollOffset = 0f
        cloudScrollOffset = 0f
        jumpBufferedTimer = 0f
        nextSpawnDistance = 420f
        distanceSinceLastSpawn = 0f
        dustEmitTimer = 0f
        speedLineTimer = 0f
        lastMilestoneReached = 0
        for (o in obstacles) o.active = false
        for (p in dustParticles) p.active = false
        for (s in speedLines) s.active = false
    }

    fun onJumpPressed() {
        jumpBufferedTimer = JUMP_BUFFER_WINDOW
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
        if (lives <= 0) return StepEvents(gameOver = true)

        var jumped = false
        var landed = false
        var hit = false
        var milestone: Int? = null

        survivalSeconds += dt
        speed = min(MAX_SPEED, BASE_SPEED + survivalSeconds * 11.5f)

        // Score advances smoothly with distance
        distanceScoreAccum += speed * dt * 0.042f
        val newScore = distanceScoreAccum.toInt()
        if (newScore > score) {
            score = newScore
            val milestoneBucket = (score / 200) * 200
            if (milestoneBucket >= 200 && milestoneBucket > lastMilestoneReached) {
                lastMilestoneReached = milestoneBucket
                milestone = milestoneBucket
            }
        }

        // Scroll offsets (parallax)
        val dx = speed * dt
        groundScrollOffset = (groundScrollOffset + dx) % 1000f
        mountainScrollOffset = (mountainScrollOffset + dx * 0.16f) % 1000f
        cloudScrollOffset = (cloudScrollOffset + dx * 0.06f) % 1000f
        runAnimTimer += dt * (speed / BASE_SPEED)

        if (invulnerableTimer > 0f) invulnerableTimer = max(0f, invulnerableTimer - dt)
        if (squashTimer > 0f) squashTimer = max(0f, squashTimer - dt)
        if (traumaShake > 0f) traumaShake = max(0f, traumaShake - dt * 2.6f)
        if (jumpBufferedTimer > 0f) jumpBufferedTimer = max(0f, jumpBufferedTimer - dt)

        // Execute jump if grounded and buffered
        if (jumpBufferedTimer > 0f && dinoY <= 0.5f) {
            dinoY = 0f
            dinoVy = JUMP_VELOCITY
            jumpBufferedTimer = 0f
            isDucking = false
            jumped = true
            if (pixelEffectsEnabled) spawnDustBurst(maxDustParticles, count = 4)
        }

        // Vertical physics
        if (dinoY > 0f || dinoVy > 0f) {
            val gravMult = if (isDucking && dinoVy < 0f) FAST_FALL_GRAVITY_MULT else if (isDucking) 1.7f else 1f
            dinoVy -= GRAVITY * gravMult * dt
            dinoY += dinoVy * dt
            if (dinoY <= 0f) {
                dinoY = 0f
                dinoVy = 0f
                squashTimer = 0.11f
                landed = true
                if (pixelEffectsEnabled) spawnDustBurst(maxDustParticles, count = 4)
            }
        } else if (pixelEffectsEnabled) {
            dustEmitTimer += dt
            if (dustEmitTimer >= 0.095f) {
                dustEmitTimer = 0f
                spawnDustBurst(maxDustParticles, count = 1)
            }
        }

        // Update particles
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
        if (pixelEffectsEnabled && speed > BASE_SPEED + 120f) {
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

        // Spawn obstacles respecting invariant minimum safe gap
        distanceSinceLastSpawn += dx
        if (distanceSinceLastSpawn >= nextSpawnDistance) {
            spawnObstacle()
            distanceSinceLastSpawn = 0f
            nextSpawnDistance = computeGuaranteedSafeGap(speed)
        }

        // Player hitbox (forgiving inner padding for crisp arcade feel)
        val dinoW = if (isDucking && dinoY <= 2f) DINO_DUCK_WIDTH else DINO_STAND_WIDTH
        val dinoH = if (isDucking && dinoY <= 2f) DINO_DUCK_HEIGHT else DINO_STAND_HEIGHT
        val pLeft = DINO_X + 10f
        val pRight = DINO_X + dinoW - 10f
        val pBottom = dinoY + 4f
        val pTop = dinoY + dinoH - 6f

        for (o in obstacles) {
            if (!o.active) continue
            o.x -= dx
            if (o.kind == ObstacleKind.PTERO_LOW || o.kind == ObstacleKind.PTERO_MID) {
                o.wingPhase += dt * 9f
            }

            if (!o.scored && o.x + o.width < DINO_X) {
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
                    invulnerableTimer = INVULNERABLE_DURATION
                    traumaShake = 1.0f
                    hit = true
                }
            }
        }

        return StepEvents(
            jumped = jumped,
            landed = landed,
            hitObstacle = hit,
            milestoneReached = milestone,
            gameOver = lives <= 0
        )
    }

    /**
     * Gameplay Invariant: Always guarantees enough horizontal space to land from a full jump
     * and react before the next obstacle arrives.
     */
    fun computeGuaranteedSafeGap(currentSpeed: Float): Float {
        val jumpAirTime = (2f * JUMP_VELOCITY) / GRAVITY // ~0.707s
        val minJumpSpan = currentSpeed * jumpAirTime
        val reactionBuffer = 155f + (currentSpeed * 0.14f)
        val minSafeGap = minJumpSpan + reactionBuffer
        val randomExtra = random.nextFloat() * 240f
        return minSafeGap + randomExtra
    }

    private fun spawnObstacle() {
        val slot = obstacles.firstOrNull { !it.active } ?: return
        val allowPtero = score >= 120
        val roll = random.nextFloat()
        val kind = when {
            allowPtero && roll > 0.78f -> ObstacleKind.PTERO_MID
            allowPtero && roll > 0.64f -> ObstacleKind.PTERO_LOW
            roll > 0.42f -> ObstacleKind.CACTUS_CLUSTER
            roll > 0.22f -> ObstacleKind.CACTUS_TALL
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
                slot.yOffset = 18f; slot.width = 56f; slot.height = 36f
            }
            ObstacleKind.PTERO_MID -> {
                // Passes right through standing dino head (44..80), safely cleared by DUCK (height 36)
                slot.yOffset = 44f; slot.width = 58f; slot.height = 34f
            }
        }
    }

    private fun spawnDustBurst(maxActive: Int, count: Int) {
        var activeCount = dustParticles.count { it.active }
        var spawned = 0
        for (p in dustParticles) {
            if (activeCount >= maxActive || spawned >= count) break
            if (!p.active) {
                p.active = true
                p.x = DINO_X + 14f + random.nextFloat() * 14f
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
