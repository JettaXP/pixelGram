package com.pixelgram.desktop.core

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.pixelgram.desktop.BuildConfig
import java.io.File
import java.net.HttpURLConnection
import java.net.URI
import java.net.URLDecoder
import kotlin.system.exitProcess

data class UpdateAsset(val name: String, val url: String, val size: Long)

sealed interface UpdateState {
    data object Idle : UpdateState
    data object Checking : UpdateState
    data object UpToDate : UpdateState
    data object Unavailable : UpdateState
    data object Building : UpdateState
    data class Available(val commit: String, val asset: UpdateAsset, val version: String?) : UpdateState
    data class Downloading(val asset: UpdateAsset, val version: String?) : UpdateState
    data class Ready(val file: File, val manual: String?) : UpdateState
    data class Failed(val message: String) : UpdateState
}

object Updater {
    private const val SpaceReserve = 200L * 1024 * 1024

    private const val Repository = "JettaXP/pixelGram"
    private const val LatestUrl = "https://api.github.com/repos/$Repository/releases/latest"
    private const val LatestPage = "https://github.com/$Repository/releases/latest"
    private const val TimeoutMs = 15_000
    private const val RunnerExitWaitSeconds = 120L
    private const val CleanUpAttempts = 10
    private const val CleanUpDelayMs = 1_000L
    private const val RunnerStartMs = 30_000L
    private const val RunnerPollMs = 100L

    var state by mutableStateOf<UpdateState>(UpdateState.Idle)
        private set
    var progress by mutableFloatStateOf(0f)
        private set

    val enabled: Boolean get() = BuildConfig.COMMIT != "dev" && System.getenv("FLATPAK_ID") == null

    var shutdown: () -> Unit = {}

    fun check() {
        if (!enabled || state is UpdateState.Checking || state is UpdateState.Downloading) return
        state = UpdateState.Checking
        Thread {
            state = runCatching { fetch() }.getOrElse {
                AppLog.write("Update check failed", it)
                null
            } ?: runCatching { fetchFromWeb() }.getOrElse {
                AppLog.write("Update check without the GitHub API failed", it)
                UpdateState.Unavailable
            }
        }.apply { isDaemon = true }.start()
    }

    private fun fetch(): UpdateState? {
        val latest = read(LatestUrl) ?: return null
        val commit = commitOf(latest) ?: return UpdateState.Unavailable
        val tag = Regex(""""tag_name"\s*:\s*"v?([^"]+)"""").find(latest)?.groupValues?.get(1) ?: return UpdateState.Unavailable
        if (commit.equals(BuildConfig.COMMIT, ignoreCase = true) || !isNewer(tag, BuildConfig.VERSION)) return UpdateState.UpToDate
        return available(latest, commit) ?: UpdateState.Building
    }

    private fun read(url: String, accept: String = "application/vnd.github+json"): String? {
        val connection = URI(url).toURL().openConnection() as HttpURLConnection
        connection.connectTimeout = TimeoutMs
        connection.readTimeout = TimeoutMs
        connection.setRequestProperty("Accept", accept)
        val code = connection.responseCode
        if (code != HttpURLConnection.HTTP_OK) {
            AppLog.write("Update check: $url answered $code")
            return null
        }
        return connection.inputStream.bufferedReader().use { it.readText() }
    }

    private fun isNewer(candidate: String, installed: String): Boolean {
        fun parts(value: String) = value.split('.').map { it.toIntOrNull() ?: 0 }
        val a = parts(candidate)
        val b = parts(installed)
        for (i in 0 until maxOf(a.size, b.size)) {
            val diff = a.getOrElse(i) { 0 } - b.getOrElse(i) { 0 }
            if (diff != 0) return diff > 0
        }
        return false
    }

    private fun fetchFromWeb(): UpdateState {
        val connection = URI(LatestPage).toURL().openConnection() as HttpURLConnection
        connection.instanceFollowRedirects = false
        connection.connectTimeout = TimeoutMs
        connection.readTimeout = TimeoutMs
        val location = try {
            connection.getHeaderField("Location")
        } finally {
            connection.disconnect()
        } ?: return UpdateState.Unavailable
        val version = location.substringAfterLast("/tag/v", "")
        if (!version.matches(Regex("""\d+\.\d+\.\d+"""))) return UpdateState.Unavailable
        if (!isNewer(version, BuildConfig.VERSION)) return UpdateState.UpToDate
        val page = read("https://github.com/$Repository/releases/expanded_assets/v$version", "text/html")
            ?: return UpdateState.Unavailable
        val asset = pickAsset(publishedAssets(version, page)) ?: return UpdateState.Building
        return UpdateState.Available("v$version", asset, version)
    }

    internal fun publishedAssets(version: String, page: String): List<UpdateAsset> {
        val prefix = "/$Repository/releases/download/v$version/"
        return Regex("""href="([^"]+)"""").findAll(page).mapNotNull { match ->
            val path = match.groupValues[1]
            if (!path.startsWith(prefix)) return@mapNotNull null
            val name = path.removePrefix(prefix)
            if (!name.matches(SafeAssetName)) return@mapNotNull null
            UpdateAsset(name, "https://github.com$path", 0L)
        }.toList()
    }

    private fun commitOf(json: String): String? =
        Regex(""""target_commitish"\s*:\s*"([^"]+)"""").find(json)?.groupValues?.get(1)

    private fun available(json: String, commit: String): UpdateState.Available? {
        val assets = Regex(""""browser_download_url"\s*:\s*"([^"]+)"""")
            .findAll(json)
            .map { match ->
                val url = match.groupValues[1]
                UpdateAsset(URLDecoder.decode(url.substringAfterLast('/'), Charsets.UTF_8), url, 0L)
            }
            .toList()
        val asset = pickAsset(assets) ?: return null
        val version = Regex("""pixel[Gg]ram-(\d+\.\d+\.\d+)""").find(asset.name)?.groupValues?.get(1)
            ?: Regex("""What's new in (\d+\.\d+\.\d+)""").find(json)?.groupValues?.get(1)
        return UpdateState.Available(commit.take(7), asset, version)
    }

    private val SafeAssetName = Regex("""[A-Za-z0-9._+-]+""")

    private fun pickAsset(assets: List<UpdateAsset>): UpdateAsset? {
        fun find(predicate: (String) -> Boolean) = assets.firstOrNull { it.name.matches(SafeAssetName) && predicate(it.name.lowercase()) }
        return when {
            AppPaths.isWindows -> windowsAsset(assets, AppPaths.isPortable, launcher()?.name.equals("pixelGram-runtime.exe", true))
            AppPaths.isMac -> find { it.endsWith(".dmg") }
            AppPaths.isLinux -> linuxAsset(assets, launcher()?.canonicalPath, System.getenv("APPIMAGE"))
            else -> null
        }
    }

    internal fun windowsAsset(assets: List<UpdateAsset>, portable: Boolean, arm: Boolean): UpdateAsset? {
        val suffixes = when {
            arm && portable -> listOf("-windows-portable-arm64.zip")
            arm -> listOf("-windows-arm64.msi")
            portable -> listOf("-windows-x64-portable.zip")
            else -> listOf("-windows-x64-setup.exe", "-windows-x64.msi")
        }
        return suffixes.firstNotNullOfOrNull { suffix ->
            assets.firstOrNull { it.name.matches(SafeAssetName) && it.name.endsWith(suffix, ignoreCase = true) }
        }
    }

    internal fun linuxAsset(assets: List<UpdateAsset>, launcherPath: String?, appImage: String?): UpdateAsset? {
        val suffix = when {
            !appImage.isNullOrBlank() -> ".AppImage"
            launcherPath?.startsWith("/usr/") == true || launcherPath?.startsWith("/opt/pixelgram/") == true -> ".pkg.tar.zst"
            else -> ".tar.gz"
        }
        return assets.firstOrNull { it.name.matches(SafeAssetName) && it.name.endsWith(suffix, ignoreCase = true) }
    }

    @Synchronized
    fun download() {
        AppLog.trace("download update")
        val available = state as? UpdateState.Available ?: return
        state = UpdateState.Downloading(available.asset, available.version)
        progress = 0f
        Thread {
            state = runCatching { save(available.asset) }.getOrElse {
                AppLog.write("Update download failed", it)
                UpdateState.Failed(it.message ?: "Download failed")
            }
        }.apply { isDaemon = true }.start()
    }

    fun clearDownloads() {
        File(AppPaths.dataDir, "updates").listFiles()?.forEach { it.delete() }
    }

    private fun save(asset: UpdateAsset): UpdateState {
        val dir = File(AppPaths.dataDir, "updates").apply { mkdirs() }
        dir.listFiles()?.forEach { it.delete() }
        val target = File(dir, asset.name)
        val part = File(dir, asset.name + ".part")
        if (asset.size > 0 && dir.usableSpace < asset.size + SpaceReserve) error(tr("Not enough free disk space to download the update."))
        return try {
            fetch(asset, part, target)
        } catch (e: Throwable) {
            part.delete()
            if (e.diskFull()) error(tr("Not enough free disk space to download the update."))
            throw e
        }
    }

    private fun fetch(asset: UpdateAsset, part: File, target: File): UpdateState {
        val uri = URI(asset.url)
        require(uri.scheme == "https" && uri.host == "github.com" && uri.path.startsWith("/$Repository/releases/download/", ignoreCase = true)) { "Unexpected download address" }
        val connection = uri.toURL().openConnection() as HttpURLConnection
        connection.connectTimeout = TimeoutMs
        connection.readTimeout = TimeoutMs
        connection.instanceFollowRedirects = true
        if (connection.responseCode != HttpURLConnection.HTTP_OK) error("Download answered ${connection.responseCode}")
        val total = connection.contentLengthLong.takeIf { it > 0 } ?: asset.size
        var done = 0L
        connection.inputStream.use { input ->
            part.outputStream().use { output ->
                val buffer = ByteArray(1 shl 16)
                while (true) {
                    val read = input.read(buffer)
                    if (read < 0) break
                    output.write(buffer, 0, read)
                    done += read
                    if (total > 0) progress = done.toFloat() / total
                }
            }
        }
        if (done == 0L || (total > 0 && done != total)) {
            part.delete()
            error("Download was cut off, try again")
        }
        if (!part.renameTo(target)) error("Couldn't save ${asset.name}")
        return UpdateState.Ready(target, manualStep(target))
    }

    internal fun manualStep(file: File): String? = when {
        file.name.endsWith(".msi") || file.name.endsWith("-setup.exe") || file.name.endsWith(".AppImage", ignoreCase = true) -> null
        file.name.endsWith(".pkg.tar.zst") -> "sudo pacman -U '${file.absolutePath.replace("'", "'\\''")}'"
        isArchive(file) && launcher() != null && AppPaths.appDir != null -> null
        else -> "Unpack ${file.name} over the current pixelGram folder."
    }

    private fun isArchive(file: File) = file.name.endsWith(".zip") || file.name.endsWith(".tar.gz")

    private fun launcher(): File? = System.getProperty("jpackage.app-path")?.let(::File)?.takeIf { it.isFile }

    private val marker: File get() = File(AppPaths.dataDir, "just-updated")

    fun consumeUpdated(): Boolean = marker.isFile && marker.delete()

    fun consumeFailure(): String? {
        val log = File(AppPaths.dataDir, "update-error.log").takeIf { it.isFile } ?: return null
        val reason = log.readLines().lastOrNull { it.isNotBlank() }?.trim()
        log.delete()
        return reason ?: "Unknown error"
    }

    private val runnerDir: File get() = File(AppPaths.dataDir, "updater")

    private val runnerLock = Any()

    @Volatile
    private var installing = false

    private fun startRunner(file: File, exe: File, target: File): Boolean = runCatching {
        val launcher = exe.absoluteFile.relativeTo(target.absoluteFile)
        require(!launcher.path.startsWith("..")) { "Launcher is outside the install folder" }
        val job = ApplyUpdate.Job(ProcessHandle.current().pid(), file, target, exe, marker, AppPaths.dataDir)
        val dir = runnerDir
        synchronized(runnerLock) {
            ApplyUpdate.deleteTree(dir)
            ApplyUpdate.copyApp(target, dir, skip = setOf(AppPaths.dataDir))
        }
        val runner = File(dir, launcher.path)
        require(runner.isFile) { "Updater copy has no launcher" }
        val ready = ApplyUpdate.readyFile(file).apply { delete() }
        val process = ApplyUpdate.launch(listOf(runner.absolutePath) + ApplyUpdate.arguments(job), dir)
        val deadline = System.currentTimeMillis() + RunnerStartMs
        while (!ready.isFile) {
            if (!process.isAlive || System.currentTimeMillis() > deadline) {
                process.destroy()
                error("Updater copy did not start")
            }
            Thread.sleep(RunnerPollMs)
        }
        ready.delete()
        true
    }.getOrElse {
        AppLog.write("Update window could not start, falling back to the script", it)
        false
    }

    fun cleanUp() {
        val dir = runnerDir
        if (!dir.isDirectory) return
        if (launcher()?.let { ApplyUpdate.isInside(it.toPath(), dir) } == true) return
        Thread {
            ProcessHandle.allProcesses()
                .filter { process -> process.info().command().map { ApplyUpdate.isInside(java.nio.file.Path.of(it), dir) }.orElse(false) }
                .forEach { process -> runCatching { process.onExit().get(RunnerExitWaitSeconds, java.util.concurrent.TimeUnit.SECONDS) } }
            synchronized(runnerLock) {
                var attempt = 0
                while (!ApplyUpdate.deleteTree(dir) && ++attempt < CleanUpAttempts) Thread.sleep(CleanUpDelayMs)
            }
        }.apply {
            isDaemon = true
            name = "pixelgram-updater-cleanup"
        }.start()
    }

    private fun applyArchive(file: File) {
        val exe = launcher() ?: error("Unknown launcher")
        val target = AppPaths.appDir ?: error("Unknown install folder")
        File(AppPaths.dataDir, "update-error.log").delete()
        if (startRunner(file, exe, target)) return
        val pid = ProcessHandle.current().pid().toString()
        val dir = file.parentFile
        if (AppPaths.isWindows) {
            val script = File(dir, "apply-update.ps1").apply { writeText(WindowsScript) }
            ProcessBuilder(
                "powershell", "-NoProfile", "-ExecutionPolicy", "Bypass", "-WindowStyle", "Hidden", "-File", script.absolutePath,
                "-ProcessId", pid, "-Archive", file.absolutePath, "-Target", target.absolutePath,
                "-Exe", exe.absolutePath, "-Marker", marker.absolutePath,
            ).start()
        } else {
            val script = File(dir, "apply-update.sh").apply { writeText(LinuxScript) }
            ApplyUpdate.launch(listOf("nohup", "sh", script.absolutePath, pid, file.absolutePath, target.absolutePath, exe.absolutePath, marker.absolutePath), null)
        }
    }

    private fun installPackage(ready: UpdateState.Ready, beforeExit: () -> Unit) {
        if (installing) return
        installing = true
        Thread {
            runCatching {
                require(ready.file.isFile) { "Update package is missing" }
                PackageTerminal.start(ready.file)
                beforeExit()
                shutdown()
                exitProcess(0)
            }.onFailure {
                installing = false
                AppLog.write("Update terminal failed", it)
                state = ready.copy(manual = "Could not start the terminal. Run manually:\n" + manualStep(ready.file))
            }
        }.apply {
            isDaemon = true
            name = "pixelgram-package-install"
        }.start()
    }

    fun install(beforeExit: () -> Unit) {
        AppLog.trace("install update")
        val ready = state as? UpdateState.Ready ?: return
        if (AppPaths.isLinux && ready.file.name.endsWith(".pkg.tar.zst")) {
            installPackage(ready, beforeExit)
            return
        }
        if (ready.manual != null) return
        val file = ready.file
        if (file.name.endsWith(".dmg")) {
            runCatching { ProcessBuilder("open", file.absolutePath).start() }
                .onSuccess { state = UpdateState.Ready(file, "Drag pixelGram into Applications to finish.") }
                .onFailure { state = UpdateState.Failed(it.message ?: "Could not open the disk image") }
            return
        }
        if (isArchive(file)) {
            if (installing) return
            installing = true
            Thread {
                val result = runCatching { applyArchive(file) }
                javax.swing.SwingUtilities.invokeLater {
                    result.onSuccess {
                        beforeExit()
                        shutdown()
                        exitProcess(0)
                    }.onFailure {
                        installing = false
                        AppLog.write("Update install failed", it)
                        state = UpdateState.Failed(it.message ?: "Install failed")
                    }
                }
            }.apply {
                isDaemon = true
                name = "pixelgram-update-install"
            }.start()
            return
        }
        runCatching {
            when {
                file.name.endsWith(".msi") || file.name.endsWith("-setup.exe") -> {
                    File(AppPaths.dataDir, "update-error.log").delete()
                    val exe = System.getProperty("jpackage.app-path").orEmpty()
                    val script = File(file.parentFile, "install-update.ps1").apply { writeText(MsiScript) }
                    ProcessBuilder(
                        "powershell", "-NoProfile", "-ExecutionPolicy", "Bypass", "-WindowStyle", "Hidden", "-File", script.absolutePath,
                        "-ProcessId", ProcessHandle.current().pid().toString(), "-Msi", file.absolutePath,
                        "-Exe", exe.ifEmpty { "-" }, "-Marker", marker.absolutePath,
                    ).redirectOutput(ProcessBuilder.Redirect.DISCARD).redirectError(ProcessBuilder.Redirect.DISCARD).start()
                }
                file.name.endsWith(".AppImage", ignoreCase = true) -> {
                    val current = File(System.getenv("APPIMAGE") ?: error("Not running from an AppImage"))
                    file.setExecutable(true)
                    marker.writeText("updated")
                    if (!file.renameTo(current)) file.copyTo(current, overwrite = true).setExecutable(true)
                    ProcessBuilder(current.absolutePath).start()
                }
                else -> {
                    openFolder(file.parentFile)
                    return
                }
            }
            beforeExit()
            shutdown()
            exitProcess(0)
        }.onFailure {
            AppLog.write("Update install failed", it)
            state = UpdateState.Failed(it.message ?: "Install failed")
        }
    }

    fun openFolder(dir: File) {
        runCatching { SystemOpen.file(dir) }.onFailure { AppLog.write("Open folder failed", it) }
    }
}

private val WindowsScript = """
param([int]${'$'}ProcessId, [string]${'$'}Archive, [string]${'$'}Target, [string]${'$'}Exe, [string]${'$'}Marker)
Wait-Process -Id ${'$'}ProcessId -Timeout 60 -ErrorAction SilentlyContinue
Start-Sleep -Milliseconds 500
${'$'}temp = Join-Path (Split-Path ${'$'}Archive) 'extract'
Remove-Item -LiteralPath ${'$'}temp -Recurse -Force -ErrorAction SilentlyContinue
try {
    Expand-Archive -LiteralPath ${'$'}Archive -DestinationPath ${'$'}temp -Force
    Remove-Item -LiteralPath ${'$'}Archive -Force -ErrorAction SilentlyContinue
    ${'$'}source = Join-Path ${'$'}temp 'pixelGram'
    if (-not (Test-Path ${'$'}source)) { ${'$'}source = ${'$'}temp }
    robocopy ${'$'}source ${'$'}Target /E /MOVE /R:5 /W:1 /NFL /NDL /NJH /NJS /NP | Out-Null
    if (${'$'}LASTEXITCODE -lt 8) {
        Set-Content -LiteralPath ${'$'}Marker -Value 'updated'
    }
    else { Add-Content -LiteralPath (Join-Path (Split-Path ${'$'}Marker) 'update-error.log') -Value "robocopy exit ${'$'}LASTEXITCODE" }
} catch {
    Add-Content -LiteralPath (Join-Path (Split-Path ${'$'}Marker) 'update-error.log') -Value ${'$'}_.Exception.Message
} finally {
    Remove-Item -LiteralPath ${'$'}temp -Recurse -Force -ErrorAction SilentlyContinue
}
Start-Process -FilePath ${'$'}Exe
""".trimStart()

private val MsiScript = """
param([int]${'$'}ProcessId, [string]${'$'}Msi, [string]${'$'}Exe, [string]${'$'}Marker)
Wait-Process -Id ${'$'}ProcessId -Timeout 60 -ErrorAction SilentlyContinue
Start-Sleep -Milliseconds 500
${'$'}package = ${'$'}Msi
${'$'}unpacked = Join-Path (Split-Path ${'$'}Msi) 'setup-extract'
try {
    if (${'$'}Msi.EndsWith('.exe')) {
        Remove-Item -LiteralPath ${'$'}unpacked -Recurse -Force -ErrorAction SilentlyContinue
        New-Item -ItemType Directory -Force ${'$'}unpacked | Out-Null
        Start-Process -FilePath ${'$'}Msi -ArgumentList @('/C', ('/T:"' + ${'$'}unpacked + '"'), '/Q') -Wait
        Add-Type -AssemblyName System.IO.Compression.FileSystem
        ${'$'}payload = Join-Path ${'$'}unpacked 'payload'
        [System.IO.Compression.ZipFile]::ExtractToDirectory((Join-Path ${'$'}unpacked 'payload.zip'), ${'$'}payload)
        ${'$'}Msi = (Get-ChildItem -LiteralPath ${'$'}payload -Recurse -Filter 'pixelGram.msi' | Select-Object -First 1).FullName
    }
    ${'$'}install = Start-Process -FilePath 'msiexec.exe' -ArgumentList @('/i', ('"' + ${'$'}Msi + '"'), '/passive', '/norestart') -Wait -PassThru
    if (${'$'}install.ExitCode -eq 0 -or ${'$'}install.ExitCode -eq 3010) {
        Set-Content -LiteralPath ${'$'}Marker -Value 'updated'
        Remove-Item -LiteralPath ${'$'}package -Force -ErrorAction SilentlyContinue
    }
    elseif (${'$'}install.ExitCode -ne 1602) { Add-Content -LiteralPath (Join-Path (Split-Path ${'$'}Marker) 'update-error.log') -Value "msiexec exit ${'$'}(${'$'}install.ExitCode)" }
} catch {
    Add-Content -LiteralPath (Join-Path (Split-Path ${'$'}Marker) 'update-error.log') -Value ${'$'}_.Exception.Message
} finally {
    Remove-Item -LiteralPath ${'$'}unpacked -Recurse -Force -ErrorAction SilentlyContinue
}
if (${'$'}Exe -ne '-' -and (Test-Path -LiteralPath ${'$'}Exe)) { Start-Process -FilePath ${'$'}Exe }
""".trimStart()

private val LinuxScript = """
pid="${'$'}1"; archive="${'$'}2"; target="${'$'}3"; exe="${'$'}4"; marker="${'$'}5"
while kill -0 "${'$'}pid" 2>/dev/null; do sleep 0.3; done
temp="${'$'}(dirname "${'$'}archive")/extract"
rm -rf "${'$'}temp"; mkdir -p "${'$'}temp"
if tar -xzf "${'$'}archive" -C "${'$'}temp" && rm -f "${'$'}archive" && cp -a "${'$'}temp/pixelGram/." "${'$'}target/"; then
    echo updated > "${'$'}marker"
else
    echo "update failed" >> "${'$'}(dirname "${'$'}marker")/update-error.log"
fi
rm -rf "${'$'}temp"
"${'$'}exe" > /dev/null 2>&1 &
""".trimStart()
