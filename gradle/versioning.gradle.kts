import groovy.json.JsonSlurper
import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.Project
import org.gradle.api.provider.Property
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.TaskAction
import java.io.File

object VersionTooling {
    fun readManifest(rootDir: File): Map<*, *> {
        val versionFile = File(rootDir, "version.json")
        if (!versionFile.exists()) {
            throw GradleException("Missing version.json at ${versionFile.absolutePath}")
        }
        val parsed = JsonSlurper().parse(versionFile)
        if (parsed !is Map<*, *>) {
            throw GradleException("version.json must be a JSON object")
        }
        return parsed
    }

    fun resolveChannel(project: Project, manifest: Map<*, *>): String {
        val prop = project.findProperty("releaseChannel")?.toString()?.trim()?.lowercase()
        val channel = if (!prop.isNullOrEmpty()) prop else manifest["activeChannel"]?.toString()?.trim()?.lowercase() ?: "stable"
        if (channel != "stable" && channel != "beta") {
            throw GradleException("Invalid releaseChannel '$channel'. Expected 'stable' or 'beta'.")
        }
        return channel
    }

    fun runGit(rootDir: File, vararg args: String): Pair<Int, String> {
        val process = ProcessBuilder(listOf("git") + args.toList())
            .directory(rootDir)
            .redirectErrorStream(true)
            .start()
        val out = process.inputStream.bufferedReader(Charsets.UTF_8).readText().trim()
        val code = process.waitFor()
        return code to out
    }
}

abstract class PrintVersionInfoTask : DefaultTask() {
    @get:Input abstract val rootPath: Property<String>
    @get:Input abstract val channel: Property<String>
    @get:Input abstract val versionName: Property<String>
    @get:Input abstract val versionCode: Property<Int>
    @get:Input abstract val minSupportedCode: Property<Int>

    @TaskAction
    fun run() {
        val rootDir = File(rootPath.get())
        val wfFile = File(rootDir, ".github/workflow-version.json")
        val wfVersion = if (wfFile.exists()) {
            (JsonSlurper().parse(wfFile) as? Map<*, *>)?.get("workflowVersion")?.toString() ?: "unknown"
        } else "missing"
        println("App Channel      : ${channel.get()}")
        println("App Version Name : ${versionName.get()}")
        println("App Version Code : ${versionCode.get()}")
        println("Min Supported    : ${minSupportedCode.get()}")
        println("Workflow Version : $wfVersion")
    }
}

abstract class ValidateVersionHistoryTask : DefaultTask() {
    @get:Input abstract val rootPath: Property<String>
    @get:Input abstract val selectedChannel: Property<String>
    @get:Input abstract val allowMissingGit: Property<Boolean>

    @TaskAction
    fun run() {
        val rootDir = File(rootPath.get())
        val ch = selectedChannel.get()
        val allowNoGit = allowMissingGit.get()
        val currentManifest = VersionTooling.readManifest(rootDir)
        val stable = currentManifest["stable"] as? Map<*, *>
            ?: throw GradleException("version.json missing 'stable' block")
        val beta = currentManifest["beta"] as? Map<*, *>
            ?: throw GradleException("version.json missing 'beta' block")
        val history = (currentManifest["history"] as? List<*>)?.mapNotNull { it as? Map<*, *> } ?: emptyList()

        val stableCode = (stable["versionCode"] as? Number)?.toInt() ?: throw GradleException("Invalid stable.versionCode")
        val betaCode = (beta["versionCode"] as? Number)?.toInt() ?: throw GradleException("Invalid beta.versionCode")
        val stableName = stable["versionName"]?.toString() ?: throw GradleException("Invalid stable.versionName")
        val betaName = beta["versionName"]?.toString() ?: throw GradleException("Invalid beta.versionName")

        if (stableCode < 1 || betaCode < 1) {
            throw GradleException("versionCode must be >= 1")
        }
        if (stableName == betaName || stableCode == betaCode) {
            throw GradleException("Stable and Beta channels must maintain distinct versionName and versionCode")
        }

        val seenCodes = mutableMapOf<Int, String>()
        val seenNamesByChannel = mutableSetOf<String>()
        var maxHistoryCode = 0
        history.forEachIndexed { idx, entry ->
            val entryCh = entry["channel"]?.toString() ?: throw GradleException("History[$idx] missing channel")
            val name = entry["versionName"]?.toString() ?: throw GradleException("History[$idx] missing versionName")
            val code = (entry["versionCode"] as? Number)?.toInt() ?: throw GradleException("History[$idx] missing versionCode")
            if (code <= maxHistoryCode) {
                throw GradleException("History[$idx] versionCode ($code) is not strictly increasing (prev max=$maxHistoryCode)")
            }
            maxHistoryCode = code
            val prevOwner = seenCodes.put(code, "$entryCh:$name")
            if (prevOwner != null) {
                throw GradleException("Duplicate versionCode $code found for $prevOwner and $entryCh:$name")
            }
            if (!seenNamesByChannel.add("$entryCh:$name")) {
                throw GradleException("Duplicate versionName '$name' in channel '$entryCh'")
            }
        }

        val activeCode = if (ch == "stable") stableCode else betaCode
        val activeName = if (ch == "stable") stableName else betaName
        val matchingHistory = history.find { it["channel"]?.toString() == ch && it["versionName"]?.toString() == activeName }
        if (matchingHistory != null) {
            val histCode = (matchingHistory["versionCode"] as Number).toInt()
            if (histCode != activeCode) {
                throw GradleException("Released version $ch:$activeName cannot change versionCode from $histCode to $activeCode")
            }
        } else if (activeCode <= maxHistoryCode) {
            throw GradleException("New version $ch:$activeName has versionCode $activeCode <= max historical versionCode $maxHistoryCode")
        }

        val gitDir = File(rootDir, ".git")
        if (!gitDir.exists()) {
            if (allowNoGit) {
                println("WARNING: .git directory not present; skipped Git history/tag verification due to -PallowMissingGitHistory=true")
                return
            } else {
                throw GradleException("Git repository (.git) is required to verify version history and tags (or pass -PallowMissingGitHistory=true locally)")
            }
        }

        val (shallowCode, shallowOut) = VersionTooling.runGit(rootDir, "rev-parse", "--is-shallow-repository")
        if (shallowCode != 0) {
            throw GradleException("Unable to inspect Git repository: $shallowOut")
        }
        if (shallowOut == "true" && !allowNoGit) {
            throw GradleException("Git repository is shallow; checkout with fetch-depth: 0 is required for full version history verification")
        }

        val (logExit, logOut) = VersionTooling.runGit(rootDir, "log", "--format=%H", "--", "version.json")
        if (logExit == 0 && logOut.isNotBlank()) {
            val historicalReleased = mutableMapOf<String, Int>()
            val historicalCodes = mutableMapOf<Int, String>()
            val commits = logOut.lines().filter { it.isNotBlank() }.reversed()
            for (sha in commits) {
                val (showExit, showJson) = VersionTooling.runGit(rootDir, "show", "$sha:version.json")
                if (showExit != 0 || showJson.isBlank()) continue
                val past = try { JsonSlurper().parseText(showJson) as? Map<*, *> } catch (_: Exception) { null } ?: continue
                val pastHistory = (past["history"] as? List<*>)?.mapNotNull { it as? Map<*, *> } ?: emptyList()
                for (item in pastHistory) {
                    if (item["status"]?.toString() == "released") {
                        val key = "${item["channel"]}:${item["versionName"]}"
                        val code = (item["versionCode"] as? Number)?.toInt() ?: continue
                        val existingCode = historicalReleased[key]
                        if (existingCode != null && existingCode != code) {
                            throw GradleException("Git history violation at $sha: released version $key changed versionCode ($existingCode -> $code)")
                        }
                        historicalReleased[key] = code
                        val existingKey = historicalCodes[code]
                        if (existingKey != null && existingKey != key) {
                            throw GradleException("Git history violation at $sha: versionCode $code reused by both $existingKey and $key")
                        }
                        historicalCodes[code] = key
                    }
                }
            }
            historicalReleased.forEach { (key, code) ->
                val parts = key.split(":", limit = 2)
                val histCh = parts[0]
                val histName = parts[1]
                val curMatch = history.find { it["channel"]?.toString() == histCh && it["versionName"]?.toString() == histName }
                if (curMatch == null) {
                    throw GradleException("Previously released version $key (code $code) was removed from history")
                }
                val curCode = (curMatch["versionCode"] as? Number)?.toInt()
                if (curCode != code) {
                    throw GradleException("Previously released version $key changed versionCode ($code -> $curCode)")
                }
            }
            val maxHistoricalReleasedCode = historicalCodes.keys.maxOrNull() ?: 0
            if (matchingHistory == null && activeCode <= maxHistoricalReleasedCode) {
                throw GradleException("Active versionCode $activeCode must be greater than historical released max $maxHistoricalReleasedCode")
            }
        }

        for (entry in history) {
            if (entry["status"]?.toString() == "released") {
                val tag = entry["tag"]?.toString() ?: continue
                val recordedCommit = entry["commit"]?.toString()?.trim().orEmpty()
                if (recordedCommit.isNotEmpty()) {
                    val (tagExit, tagCommit) = VersionTooling.runGit(rootDir, "rev-list", "-n", "1", tag)
                    if (tagExit != 0 || tagCommit.isBlank()) {
                        throw GradleException("Missing release tag '$tag' for released version ${entry["versionName"]}")
                    }
                    if (!tagCommit.startsWith(recordedCommit) && !recordedCommit.startsWith(tagCommit)) {
                        throw GradleException("Tag '$tag' points to $tagCommit instead of recorded commit $recordedCommit")
                    }
                }
            }
        }
        println("Version history validation passed ($ch: $activeName / $activeCode)")
    }
}

abstract class GenerateChangelogTask : DefaultTask() {
    @get:Input abstract val rootPath: Property<String>

    @TaskAction
    fun run() {
        val rootDir = File(rootPath.get())
        val currentManifest = VersionTooling.readManifest(rootDir)
        val history = (currentManifest["history"] as? List<*>)?.mapNotNull { it as? Map<*, *> } ?: emptyList()

        fun renderSection(title: String, channelFilter: String): String {
            val entries = history.filter { it["channel"]?.toString() == channelFilter }.reversed()
            val sb = StringBuilder()
            sb.append("## $title\n\n")
            if (entries.isEmpty()) {
                sb.append("_No releases recorded yet._\n\n")
                return sb.toString()
            }
            for (entry in entries) {
                val name = entry["versionName"]?.toString() ?: "?"
                val code = (entry["versionCode"] as? Number)?.toInt() ?: 0
                val date = entry["releaseDate"]?.toString() ?: "TBD"
                val tag = entry["tag"]?.toString() ?: ""
                sb.append("### $name (versionCode: $code) — $date\n")
                sb.append("- Channel: `$channelFilter`")
                if (tag.isNotBlank()) sb.append(" | Tag: `$tag`")
                sb.append("\n")
                val notes = (entry["releaseNotes"] as? List<*>)?.mapNotNull { it?.toString() } ?: emptyList()
                if (notes.isNotEmpty()) {
                    sb.append("- Release Notes:\n")
                    notes.forEach { sb.append("  - $it\n") }
                }
                if (File(rootDir, ".git").exists() && tag.isNotBlank()) {
                    val (existsExit, _) = VersionTooling.runGit(rootDir, "rev-parse", "-q", "--verify", "refs/tags/$tag")
                    if (existsExit == 0) {
                        val (commitsExit, commitsOut) = VersionTooling.runGit(rootDir, "log", "-n", "15", "--pretty=format:%h %s", tag)
                        if (commitsExit == 0 && commitsOut.isNotBlank()) {
                            sb.append("- Git Commits:\n")
                            commitsOut.lines().forEach { line -> sb.append("  - $line\n") }
                        }
                    }
                }
                sb.append("\n")
            }
            return sb.toString()
        }

        val content = buildString {
            append("# Nexo Dino Changelog\n\n")
            append("_Generated automatically from `version.json` and Git history. Stable and Beta channels are tracked independently._\n\n")
            append(renderSection("Stable Releases", "stable"))
            append(renderSection("Beta Releases", "beta"))
        }
        File(rootDir, "CHANGELOG.md").writeText(content)
        println("Generated CHANGELOG.md successfully.")
    }
}

val manifest = VersionTooling.readManifest(rootDir)
val resolvedChannel = VersionTooling.resolveChannel(project, manifest)
val channelBlock = manifest[resolvedChannel] as? Map<*, *>
    ?: throw GradleException("Missing '$resolvedChannel' section in version.json")

val resolvedVersionCode = (channelBlock["versionCode"] as? Number)?.toInt()
    ?: throw GradleException("Missing integer versionCode in version.json -> $resolvedChannel")
val resolvedVersionName = channelBlock["versionName"]?.toString()?.takeIf { it.isNotBlank() }
    ?: throw GradleException("Missing versionName in version.json -> $resolvedChannel")
val resolvedMinSupportedCode = (manifest["minimumSupportedVersionCode"] as? Number)?.toInt() ?: 1

extra["nexoChannel"] = resolvedChannel
extra["nexoVersionCode"] = resolvedVersionCode
extra["nexoVersionName"] = resolvedVersionName
extra["nexoMinSupportedVersionCode"] = resolvedMinSupportedCode

val rootAbsPath = rootDir.absolutePath
val allowMissingGitProp = project.findProperty("allowMissingGitHistory")?.toString()?.toBoolean() ?: false

tasks.register("printVersionInfo", PrintVersionInfoTask::class.java) {
    group = "versioning"
    description = "Prints active app version from version.json and workflow version from .github/workflow-version.json"
    rootPath.set(rootAbsPath)
    channel.set(resolvedChannel)
    versionName.set(resolvedVersionName)
    versionCode.set(resolvedVersionCode)
    minSupportedCode.set(resolvedMinSupportedCode)
}

tasks.register("validateVersionHistory", ValidateVersionHistoryTask::class.java) {
    group = "versioning"
    description = "Validates version.json rules, monotonic versionCode, released identity immutability, and Git tag consistency"
    rootPath.set(rootAbsPath)
    selectedChannel.set(resolvedChannel)
    allowMissingGit.set(allowMissingGitProp)
}

tasks.register("generateChangelog", GenerateChangelogTask::class.java) {
    group = "versioning"
    description = "Generates CHANGELOG.md with separated Stable and Beta sections from version.json and Git history"
    rootPath.set(rootAbsPath)
}
