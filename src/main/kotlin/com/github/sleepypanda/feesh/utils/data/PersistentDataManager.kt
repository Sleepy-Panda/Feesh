package com.github.sleepypanda.feesh.utils.data

import com.github.sleepypanda.feesh.FeeshMod
import com.github.sleepypanda.feesh.events.EventBus
import com.github.sleepypanda.feesh.events.models.ClientTickEvent
import com.github.sleepypanda.feesh.events.models.GameClosedEvent
import com.github.sleepypanda.feesh.events.models.GameModeChangedEvent
import com.github.sleepypanda.feesh.features.overlays.ArchfiendDiceProfitTracker
import com.github.sleepypanda.feesh.features.overlays.BayouTracker
import com.github.sleepypanda.feesh.features.overlays.CrimsonIsleTracker
import com.github.sleepypanda.feesh.features.overlays.FishingProfitTracker
import com.github.sleepypanda.feesh.features.overlays.HubTracker
import com.github.sleepypanda.feesh.features.overlays.JerryWorkshopTracker
import com.github.sleepypanda.feesh.features.overlays.LotusAtollTracker
import com.github.sleepypanda.feesh.features.overlays.MagmaCoreFishingTracker
import com.github.sleepypanda.feesh.features.overlays.MoongladeMarshWaterTracker
import com.github.sleepypanda.feesh.features.overlays.SeaCreaturesTracker
import com.github.sleepypanda.feesh.features.overlays.TorrhusCanyonTracker
import com.github.sleepypanda.feesh.features.overlays.TreasureFishingTracker
import com.github.sleepypanda.feesh.features.overlays.WaterHotspotsTracker
import com.github.sleepypanda.feesh.features.shared.RareDropCounter
import com.github.sleepypanda.feesh.settings.categories.Overlays
import com.github.sleepypanda.feesh.utils.ChatUtils
import com.github.sleepypanda.feesh.utils.CommonUtils
import com.github.sleepypanda.feesh.utils.FileUtils
import com.github.sleepypanda.feesh.utils.gui.FeeshGui
import com.github.sleepypanda.feesh.utils.enums.Alignment
import com.github.sleepypanda.feesh.utils.enums.ColorCodes.*
import com.github.sleepypanda.feesh.utils.enums.GameMode
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.reflect.TypeToken
import net.fabricmc.loader.api.FabricLoader
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.ConcurrentModificationException
import java.util.concurrent.Callable
import java.util.concurrent.ExecutionException
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

object PersistentDataManager {
    private val configDir: File = FabricLoader.getInstance().configDir.toFile()
    private val feeshConfigDir: File = File(configDir, "feesh")

    private const val OVERLAY_COORDS_FILE_NAME = "overlayCoordsData.json"
    private const val CONFIG_FILE_NAME = "config.jsonc"
    private const val BACKUP_DIR_NAME = "backup"
    private const val MAX_BACKUPS = 20
    private const val SAVE_INTERVAL_TICKS = 20 * 5

    private val backupFileNames = GameMode.entries.map { it.fileName } + listOf(
        CONFIG_FILE_NAME,
        OVERLAY_COORDS_FILE_NAME
    )

    val backupDir: File = File(feeshConfigDir, BACKUP_DIR_NAME) // MC/config/feesh/backup

    var activeGameMode: GameMode = GameMode.MAIN
        private set

    private data class FeeshDataState(
        val data: FeeshData,
        var lastSavedJson: String? = null,
        var revision: Long = 0L,
        var isDirty: Boolean = false,
    )

    private val feeshDataStore = mutableMapOf<GameMode, FeeshDataState>()

    val feeshData: FeeshData
        get() = getData(activeGameMode)

    private var overlayCoordsData: MutableMap<String, OverlayCoordsData> = mutableMapOf()
    private val overlayCoordsFile: File = File(feeshConfigDir, OVERLAY_COORDS_FILE_NAME)

    private val saveLock = Any()
    private val saveStateLock = Any()
    private var tickCounter = 0

    private var isOverlayCoordsDataDirty = false
    private var overlayCoordsDataRevision = 0L
    private var lastSavedOverlayCoordsDataJson: String? = null

    private val gson: Gson = GsonBuilder()
        .setPrettyPrinting()
        .registerTypeAdapter(Date::class.java, UtcDateTypeAdapter)
        .create()

    private val executor: ExecutorService = Executors.newSingleThreadExecutor { r ->
        Thread(r, "Feesh-Data-Saver").apply {
            isDaemon = true
        }
    }

    private val trackerGuiRefreshes: List<() -> Unit> = listOf(
        { SeaCreaturesTracker.refreshGui() },
        { FishingProfitTracker.refreshGui() },
        { TreasureFishingTracker.refreshGui() },
        { ArchfiendDiceProfitTracker.refreshGui() },
        { MagmaCoreFishingTracker.refreshGui() },
        { WaterHotspotsTracker.refreshGui() },
        { JerryWorkshopTracker.refreshGui() },
        { LotusAtollTracker.refreshGui() },
        { MoongladeMarshWaterTracker.refreshGui() },
        { BayouTracker.refreshGui() },
        { TorrhusCanyonTracker.refreshGui() },
        { CrimsonIsleTracker.refreshGui() },
        { HubTracker.refreshGui() },
    )

    private val gameClosedResets: List<() -> Unit> = listOf(
        { if (Overlays.resetSeaCreaturesTrackerSessionOnGameClosed) SeaCreaturesTracker.resetOnGameClosed() },
        { if (Overlays.resetFishingProfitTrackerOnGameClosed) FishingProfitTracker.resetOnGameClosed() },
        { if (Overlays.resetTreasureFishingTrackerSessionOnGameClosed) TreasureFishingTracker.resetOnGameClosed() },
        { if (Overlays.resetArchfiendDiceProfitTrackerSessionOnGameClosed) ArchfiendDiceProfitTracker.resetOnGameClosed() },
        { if (Overlays.resetMagmaCoreFishingTrackerSessionOnGameClosed) MagmaCoreFishingTracker.resetOnGameClosed() },
        { if (Overlays.resetWaterHotspotsTrackerOnGameClosed) WaterHotspotsTracker.resetOnGameClosed() },
        { if (Overlays.resetJerryWorkshopTrackerOnGameClosed) JerryWorkshopTracker.resetOnGameClosed() },
        { if (Overlays.resetLotusAtollTrackerOnGameClosed) LotusAtollTracker.resetOnGameClosed() },
        { if (Overlays.resetGalateaWaterTrackerOnGameClosed) MoongladeMarshWaterTracker.resetOnGameClosed() },
        { if (Overlays.resetBayouTrackerOnGameClosed) BayouTracker.resetOnGameClosed() },
        { if (Overlays.resetTorrhusCanyonTrackerOnGameClosed) TorrhusCanyonTracker.resetOnGameClosed() },
        { if (Overlays.resetCrimsonIsleTrackerOnGameClosed) CrimsonIsleTracker.resetOnGameClosed() },
        { if (Overlays.resetHubTrackerOnGameClosed) HubTracker.resetOnGameClosed() },
        { RareDropCounter.resetOnGameClosed() },
    )

    private data class JsonSnapshot(val json: String, val revision: Long)
    private data class FeeshDataSnapshot(
        val gameMode: GameMode,
        val state: FeeshDataState,
        val json: String,
        val revision: Long,
    )

    fun init() {
        getData(GameMode.MAIN)
        loadOverlayCoordsDataFromFile()
        EventBus.subscribe(ClientTickEvent::class, ::onClientTick)
        EventBus.subscribe(GameModeChangedEvent::class, ::onGameModeChanged)
    }

    private fun getData(gameMode: GameMode): FeeshData = getState(gameMode).data

    private fun getState(gameMode: GameMode): FeeshDataState {
        return feeshDataStore.getOrPut(gameMode) {
            val loaded = loadFeeshDataFromFile(gameMode)
            if (loaded != null) {
                FeeshMod.LOGGER.info("[Feesh] Successfully loaded Feesh data entries (${gameMode.fileName})")
            }
            FeeshDataState(
                data = loaded ?: FeeshData(),
                lastSavedJson = loaded?.let { serializeFeeshDataToJson(it) },
            )
        }
    }

    private fun gameModeFile(gameMode: GameMode): File = File(feeshConfigDir, gameMode.fileName)

    private fun onGameModeChanged(event: GameModeChangedEvent) {
        FeeshMod.mc.execute {
            CommonUtils.runWithCatching("Failed to switch Feesh data game mode") {
                val newGameMode = event.mode
                if (newGameMode == activeGameMode) return@runWithCatching
                if (!forceSaveFeeshDataToFileSync()) {
                    FeeshMod.LOGGER.error("[Feesh] Kept ${activeGameMode.fileName} active because it could not be saved.")
                    return@runWithCatching
                }

                activeGameMode = newGameMode
                getData(newGameMode)

                trackerGuiRefreshes.forEach { refresh ->
                    CommonUtils.runWithCatching("Failed to refresh tracker GUI after game mode switch") { refresh() }
                }
                sendGameModeSwitchMessage(newGameMode)
            }
        }
    }

    private fun sendGameModeSwitchMessage(gameMode: GameMode) {
        val message = when (gameMode) {
            GameMode.MAIN -> "${YELLOW}Switched back to your ${WHITE}main${YELLOW} trackers data."
            GameMode.ALPHA -> "${YELLOW}Alpha network: using ${WHITE}separate${YELLOW} trackers data, your main data stays untouched."
            GameMode.BINGO -> "${YELLOW}Bingo game mode: using ${WHITE}separate${YELLOW} trackers data, your main data stays untouched."
        }
        ChatUtils.sendLocalChat(message, true)
    }

    fun registerGameClosedHandler() {
        EventBus.subscribe(GameClosedEvent::class, ::onGameClosed) // After all other game close handlers in features
    }

    private fun onClientTick(@Suppress("UNUSED_PARAMETER") event: ClientTickEvent) {
        tickCounter++
        if (tickCounter < SAVE_INTERVAL_TICKS) return
        tickCounter = 0

        CommonUtils.runWithCatching("Failed to save Feesh data.") {
            saveDirtyFeeshDataToFileAsync()
            saveDirtyOverlayCoordsDataToFileAsync()
        }
    }

    private fun onGameClosed(@Suppress("UNUSED_PARAMETER") event: GameClosedEvent) {
        saveAndBackupDataSync()
    }

    private fun saveAndBackupDataSync() {
        CommonUtils.runWithCatching("Failed to save and backup data on game close") {
            val startNanos = System.nanoTime()

            resetSessionTrackersAndSaveAllGameModes()
            saveOverlayCoordsDataToFileSync()
            backupFiles()

            val elapsedMs = (System.nanoTime() - startNanos) / 1_000_000
            val elapsedSec = elapsedMs / 1000.0
            FeeshMod.LOGGER.info("[Feesh] Save and backup data finished in ${elapsedMs}ms (${elapsedSec}s).")
        }
    }

    private fun resetSessionTrackersAndSaveAllGameModes() {
        val previousGameMode = activeGameMode
        try {
            for (gameMode in GameMode.entries) {
                if (!feeshDataStore.containsKey(gameMode) && !gameModeFile(gameMode).exists()) continue

                activeGameMode = gameMode
                getData(gameMode)
                for (reset in gameClosedResets) {
                    CommonUtils.runWithCatching("Failed to reset tracker on game closed (${gameMode.fileName})") { reset() }
                }
                if (!forceSaveFeeshDataToFileSync()) {
                    FeeshMod.LOGGER.error("[Feesh] Failed to save ${gameMode.fileName} on game close.")
                }
            }
        } finally {
            activeGameMode = previousGameMode
        }
    }

    private fun backupFiles() {
        val filesToBackup = backupFileNames.map { File(feeshConfigDir, it) }
        val missing = filesToBackup.filter { !it.exists() }
        if (missing.isNotEmpty()) {
            FeeshMod.LOGGER.warn("[Feesh] Not all config files exist to backup. Missing: ${missing.joinToString(", ") { it.name }}")
        }

        val backupDir = File(feeshConfigDir, BACKUP_DIR_NAME)
        val dateFormat = SimpleDateFormat("yyyy-MM-dd-HHmmss")
        val zipName = "feesh-backup-${dateFormat.format(Date())}.zip"
        val zipFile = File(backupDir, zipName)

        CommonUtils.runWithCatching("Failed to backup config files") {
            backupDir.mkdirs()
            FileOutputStream(zipFile).use { fileOut ->
                ZipOutputStream(fileOut).use { zipOut ->
                    for (file in filesToBackup) {
                        if (!file.exists()) continue
                        CommonUtils.runWithCatching("Failed to backup config file ${file.name}") {
                            ZipEntry(file.name).let { zipOut.putNextEntry(it) }
                            FileInputStream(file).use { it.copyTo(zipOut) }
                            zipOut.closeEntry()
                        }
                    }
                }
            }

            FeeshMod.LOGGER.info("[Feesh] Config backup succeeded: ${zipFile.absolutePath}")
            pruneOldBackups(backupDir)
        }
    }

    private fun pruneOldBackups(backupDir: File) {
        val pattern = Regex("^feesh-backup-\\d{4}-\\d{2}-\\d{2}-\\d{6}\\.zip$")
        val backups = backupDir.listFiles()?.filter { it.isFile && pattern.matches(it.name) } ?: return
        if (backups.size <= MAX_BACKUPS) return
        val sorted = backups.sortedByDescending { it.lastModified() }
        for (oldBackup in sorted.drop(MAX_BACKUPS)) {
            CommonUtils.runWithCatching("Failed to delete old backup ${oldBackup.name}") {
                if (oldBackup.delete()) {
                    FeeshMod.LOGGER.info("[Feesh] Removed old backup: ${oldBackup.name}")
                } else {
                    FeeshMod.LOGGER.warn("[Feesh] Could not delete old backup: ${oldBackup.absolutePath}")
                }
            }
        }
    }
    
    fun getOverlayCoordsData(key: String): OverlayCoordsData {
        return overlayCoordsData[key] ?: OverlayCoordsData()
    }
    
    fun updateOverlayCoordsData(key: String, x: Int, y: Int, scale: Float, alignment: Alignment) {
        synchronized(saveLock) {
            overlayCoordsData[key] = OverlayCoordsData(x, y, scale, alignment)
        }
        synchronized(saveStateLock) {
            overlayCoordsDataRevision++
            isOverlayCoordsDataDirty = true
        }
    }
    
    private fun loadOverlayCoordsDataFromFile() {
        val type = object : TypeToken<Map<String, OverlayCoordsData>>() {}.type
        val loaded: Map<String, OverlayCoordsData>? = FileUtils.loadJsonFromFile(overlayCoordsFile, type, gson, "Overlay coords")
        overlayCoordsData = loaded?.toMutableMap() ?: mutableMapOf()
        lastSavedOverlayCoordsDataJson = if (loaded != null) serializeOverlayCoordsDataToJson() else null
        FeeshGui.applyOverlayCoordsToAllGuis()

        if (loaded != null) {
            FeeshMod.LOGGER.info("[Feesh] Loaded ${overlayCoordsData.size} overlay coordinate entries")
        }
    }
    
    private fun loadFeeshDataFromFile(gameMode: GameMode): FeeshData? {
        val type = object : TypeToken<FeeshData>() {}.type
        return FileUtils.loadJsonFromFile(gameModeFile(gameMode), type, gson, "Feesh data (${gameMode.fileName})")
    }

    private fun saveDirtyOverlayCoordsDataToFileAsync() {
        val snapshot = createOverlayCoordsDataSnapshot(requireDirty = true) ?: return
        executor.execute {
            writeOverlayCoordsDataSnapshot(snapshot)
        }
    }

    private fun saveOverlayCoordsDataToFileSync(): Boolean {
        val snapshot = createOverlayCoordsDataSnapshot(requireDirty = false)
        if (snapshot == null) {
            synchronized(saveStateLock) {
                isOverlayCoordsDataDirty = true
            }
            return false
        }

        return runWriteAndWait("Failed to save Overlay coords data on game close") {
            writeOverlayCoordsDataSnapshot(snapshot)
        }
    }

    private fun createOverlayCoordsDataSnapshot(requireDirty: Boolean): JsonSnapshot? {
        val revision = synchronized(saveStateLock) {
            if (requireDirty && !isOverlayCoordsDataDirty) return null
            overlayCoordsDataRevision
        }
        val json = serializeOverlayCoordsDataToJson() ?: return null
        return JsonSnapshot(json, revision)
    }

    private fun writeOverlayCoordsDataSnapshot(snapshot: JsonSnapshot): Boolean {
        if (snapshot.json == lastSavedOverlayCoordsDataJson) {
            markOverlayCoordsDataSaved(snapshot.revision)
            return true
        }

        val saved = FileUtils.saveJsonTextToFileSync(overlayCoordsFile, snapshot.json, saveLock, "Overlay coords")
        if (saved) {
            lastSavedOverlayCoordsDataJson = snapshot.json
            markOverlayCoordsDataSaved(snapshot.revision)
        } else {
            synchronized(saveStateLock) {
                isOverlayCoordsDataDirty = true
            }
        }
        return saved
    }

    private fun markOverlayCoordsDataSaved(revision: Long) {
        synchronized(saveStateLock) {
            if (overlayCoordsDataRevision == revision) {
                isOverlayCoordsDataDirty = false
            }
        }
    }

    private fun serializeOverlayCoordsDataToJson(): String? {
        return try {
            synchronized(saveLock) {
                gson.toJson(overlayCoordsData)
            }
        } catch (ex: Exception) {
            FeeshMod.LOGGER.error("[Feesh] Failed to serialize Overlay coords data.", ex)
            null
        }
    }

    /**
     * Marks Feesh data for the next 5-second save check. Does not serialize or write immediately.
     */
    fun saveFeeshDataToFileAsync() {
        val state = getState(activeGameMode)
        synchronized(saveStateLock) {
            state.revision++
            state.isDirty = true
        }
    }

    private fun saveDirtyFeeshDataToFileAsync() {
        val snapshot = createFeeshDataSnapshot(requireDirty = true) ?: return
        executor.execute {
            writeFeeshDataSnapshot(snapshot)
        }
    }

    /**
     * Serializes current Feesh data and waits until all earlier writes and this write finish.
     */
    fun forceSaveFeeshDataToFileSync(): Boolean {
        val snapshot = createFeeshDataSnapshot(requireDirty = false)
        if (snapshot == null) {
            val state = getState(activeGameMode)
            synchronized(saveStateLock) {
                state.isDirty = true
            }
            FeeshMod.LOGGER.error("[Feesh] Failed to serialize Feesh data, skipped force saving.")
            return false
        }

        return runWriteAndWait("Failed to force save Feesh data") {
            writeFeeshDataSnapshot(snapshot)
        }
    }

    private fun createFeeshDataSnapshot(requireDirty: Boolean): FeeshDataSnapshot? {
        val gameMode = activeGameMode
        val state = getState(gameMode)
        val revision = synchronized(saveStateLock) {
            if (requireDirty && !state.isDirty) return null
            state.revision
        }
        val json = serializeFeeshDataToJson(state.data) ?: return null
        return FeeshDataSnapshot(gameMode, state, json, revision)
    }

    private fun writeFeeshDataSnapshot(snapshot: FeeshDataSnapshot): Boolean {
        if (snapshot.json == snapshot.state.lastSavedJson) {
            markFeeshDataSaved(snapshot)
            return true
        }

        val logPrefix = "Feesh data (${snapshot.gameMode.fileName})"
        val saved = FileUtils.saveJsonTextToFileSync(gameModeFile(snapshot.gameMode), snapshot.json, saveLock, logPrefix)
        if (saved) {
            snapshot.state.lastSavedJson = snapshot.json
            markFeeshDataSaved(snapshot)
        } else {
            synchronized(saveStateLock) {
                snapshot.state.isDirty = true
            }
        }
        return saved
    }

    private fun markFeeshDataSaved(snapshot: FeeshDataSnapshot) {
        synchronized(saveStateLock) {
            if (snapshot.state.revision == snapshot.revision) {
                snapshot.state.isDirty = false
            }
        }
    }

    private fun runWriteAndWait(errorMessage: String, write: () -> Boolean): Boolean {
        return try {
            executor.submit(Callable { write() }).get()
        } catch (e: InterruptedException) {
            Thread.currentThread().interrupt()
            FeeshMod.LOGGER.error("[Feesh] $errorMessage", e)
            false
        } catch (e: ExecutionException) {
            FeeshMod.LOGGER.error("[Feesh] $errorMessage", e.cause ?: e)
            false
        }
    }

    private fun serializeFeeshDataToJson(data: FeeshData): String? {
        return try {
            gson.toJson(data)
        } catch (ex: ConcurrentModificationException) {
            FeeshMod.LOGGER.error("[Feesh] ConcurrentModificationException occurred while serializing Feesh data.", ex)
            null
        } catch (ex: Exception) {
            FeeshMod.LOGGER.error("[Feesh] Failed to serialize Feesh data.", ex)
            null
        }
    }
}
