package com.github.sleepypanda.feesh.utils.data

import com.github.sleepypanda.feesh.FeeshMod
import com.github.sleepypanda.feesh.events.EventBus
import com.github.sleepypanda.feesh.events.models.GameClosedEvent
import com.github.sleepypanda.feesh.events.models.GameProfileChangedEvent
import com.github.sleepypanda.feesh.features.overlays.ArchfiendDiceProfitTracker
import com.github.sleepypanda.feesh.features.overlays.BayouTracker
import com.github.sleepypanda.feesh.features.overlays.CrimsonIsleTracker
import com.github.sleepypanda.feesh.features.overlays.FishingProfitTracker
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
import com.github.sleepypanda.feesh.utils.enums.Alignment
import com.github.sleepypanda.feesh.utils.enums.ColorCodes.*
import com.github.sleepypanda.feesh.utils.enums.GameProfile
import com.github.sleepypanda.feesh.utils.gui.FeeshGui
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
import java.util.concurrent.Executors
import java.util.concurrent.ScheduledExecutorService
import java.util.concurrent.TimeUnit
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

object PersistentDataManager {
    private val configDir: File = FabricLoader.getInstance().configDir.toFile()
    private val feeshConfigDir: File = File(configDir, "feesh")

    private const val DATA_FILE_NAME = "data.json"
    private const val DATA_ALPHA_FILE_NAME = "data-alpha.json"
    private const val DATA_BINGO_FILE_NAME = "data-bingo.json"
    private const val OVERLAY_COORDS_FILE_NAME = "overlayCoordsData.json"
    private const val CONFIG_FILE_NAME = "config.jsonc"
    private const val BACKUP_DIR_NAME = "backup"
    private const val MAX_BACKUPS = 20

    /*
     * Skyblock game mode whose data is stored in a separate file.
     * MAIN uses data.json; ALPHA and BINGO get their own files so testing there never touches main data.
     */
    enum class DataProfile(val fileName: String) {
        MAIN(DATA_FILE_NAME),
        ALPHA(DATA_ALPHA_FILE_NAME),
        BINGO(DATA_BINGO_FILE_NAME),
    }

    private val backupFileNames = listOf(
        DATA_FILE_NAME,
        DATA_ALPHA_FILE_NAME,
        DATA_BINGO_FILE_NAME,
        CONFIG_FILE_NAME,
        OVERLAY_COORDS_FILE_NAME
    )

    val backupDir: File = File(feeshConfigDir, BACKUP_DIR_NAME) // MC/config/feesh/backup

    var activeProfile: DataProfile = DataProfile.MAIN
        private set

    private val feeshDataStore = mutableMapOf<DataProfile, FeeshData>()

    /*
     * Data of the currently active profile. All features read/write through this accessor,
     * so switching the active profile transparently switches their data source.
     */
    val feeshData: FeeshData
        get() = getData(activeProfile)

    /*
     * Global UI flags pinned to the main data file regardless of the active profile,
     * so they are not re-shown when playing on Bingo/Alpha.
     */
    var isWelcomeMessageShown: Boolean
        get() = getData(DataProfile.MAIN).isWelcomeMessageShown
        set(value) { getData(DataProfile.MAIN).isWelcomeMessageShown = value }

    var lastChangelogShown: String
        get() = getData(DataProfile.MAIN).lastChangelogShown
        set(value) { getData(DataProfile.MAIN).lastChangelogShown = value }

    private var overlayCoordsData: MutableMap<String, OverlayCoordsData> = mutableMapOf()
    private val overlayCoordsFile: File = File(feeshConfigDir, OVERLAY_COORDS_FILE_NAME)

    private val saveLock = Any()
    private val saveStateLock = Any() // For debouncing intensive file saves
    private val saveDebounceMs = 1000L
    private var isFeeshDataSaveScheduled = false
    private var lastFeeshDataSaveAtMs = 0L

    private val gson: Gson = GsonBuilder()
        .setPrettyPrinting()
        .registerTypeAdapter(Date::class.java, UtcDateTypeAdapter)
        .create()

    private val executor: ScheduledExecutorService = Executors.newSingleThreadScheduledExecutor { r ->
        Thread(r, "Feesh-Data-Saver").apply {
            isDaemon = true
        }
    }

    /*
     * Trackers whose data lives in feeshData and can be refreshed / reset centrally.
     * Lambdas are evaluated lazily (on profile switch / game close), so init order does not matter.
     */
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
        { RareDropCounter.resetOnGameClosed() },
    )

    fun init() {
        getData(DataProfile.MAIN) // Preload main data; alpha/bingo load lazily on first join
        loadOverlayCoordsDataFromFile()
        EventBus.subscribe(GameProfileChangedEvent::class, ::onGameProfileChanged)
        EventBus.subscribe(GameClosedEvent::class, ::onGameClosed)
    }

    private fun getData(profile: DataProfile): FeeshData {
        return feeshDataStore.getOrPut(profile) {
            val loaded = loadFeeshDataFromFile(profileFile(profile))
            if (loaded != null) {
                FeeshMod.LOGGER.info("[Feesh] Successfully loaded Feesh data entries (${profile.fileName})")
            }
            loaded ?: FeeshData()
        }
    }

    private fun profileFile(profile: DataProfile): File = File(feeshConfigDir, profile.fileName)

    private fun mapGameProfile(gameProfile: GameProfile): DataProfile {
        if (!Overlays.separateDataForBingoAndAlpha) return DataProfile.MAIN
        return when (gameProfile) {
            GameProfile.ALPHA -> DataProfile.ALPHA
            GameProfile.BINGO -> DataProfile.BINGO
            GameProfile.MAIN -> DataProfile.MAIN
        }
    }

    private fun onGameProfileChanged(event: GameProfileChangedEvent) {
        // Run on the client thread: tracker writes happen there, so saving/swapping there avoids
        // serializing data while trackers mutate it.
        FeeshMod.mc.execute {
            CommonUtils.runWithCatching("Failed to switch Feesh data profile") {
                val newProfile = mapGameProfile(event.profile)
                if (newProfile == activeProfile) return@runWithCatching

                forceSaveFeeshDataToFileSync() // Save previous profile before switching
                activeProfile = newProfile
                getData(newProfile) // Load the new profile's file now

                trackerGuiRefreshes.forEach { refresh ->
                    CommonUtils.runWithCatching("Failed to refresh tracker GUI after profile switch") { refresh() }
                }
                FeeshGui.applyOverlayCoordsToAllGuis()

                sendProfileSwitchMessage(newProfile)
            }
        }
    }

    private fun sendProfileSwitchMessage(profile: DataProfile) {
        val message = when (profile) {
            DataProfile.MAIN -> "${YELLOW}Switched back to your ${WHITE}main${YELLOW} trackers data."
            DataProfile.ALPHA -> "${YELLOW}Alpha network: using ${WHITE}separate${YELLOW} trackers data, your main data stays untouched."
            DataProfile.BINGO -> "${YELLOW}Bingo profile: using ${WHITE}separate${YELLOW} trackers data, your main data stays untouched."
        }
        ChatUtils.sendLocalChat(message, true)
    }

    private fun onGameClosed(@Suppress("UNUSED_PARAMETER") event: GameClosedEvent) {
        saveAndBackupDataSync()
    }

    private fun saveAndBackupDataSync() {
        CommonUtils.runWithCatching("Failed to save and backup data on game close") {
            val startNanos = System.nanoTime()

            resetSessionTrackersAndSaveAllProfiles()
            FileUtils.saveJsonToFileSync(overlayCoordsFile, overlayCoordsData, gson, saveLock, "Overlay coords")
            backupFiles()

            val elapsedMs = (System.nanoTime() - startNanos) / 1_000_000
            val elapsedSec = elapsedMs / 1000.0
            FeeshMod.LOGGER.info("[Feesh] Save and backup data finished in ${elapsedMs}ms (${elapsedSec}s).")
        }
    }

    /*
     * On game close, session trackers are reset in every data file (main/alpha/bingo),
     * then each file is saved. Files that do not exist yet and were never loaded are skipped.
     */
    private fun resetSessionTrackersAndSaveAllProfiles() {
        val previousProfile = activeProfile
        try {
            for (profile in DataProfile.values()) {
                if (!feeshDataStore.containsKey(profile) && !profileFile(profile).exists()) continue

                activeProfile = profile
                for (reset in gameClosedResets) {
                    CommonUtils.runWithCatching("Failed to reset tracker on game closed (${profile.fileName})") { reset() }
                }
                forceSaveFeeshDataToFileSync()
            }
        } finally {
            activeProfile = previousProfile
        }
    }

    private fun backupFiles() {
        val filesToBackup = backupFileNames.map { File(feeshConfigDir, it) }
        val missing = filesToBackup.filter { !it.exists() }
        if (missing.isNotEmpty()) {
            FeeshMod.LOGGER.warn("[Feesh] Not all config files exist to backup. Missing: ${missing.map { it.name }.joinToString(", ")}")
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
            saveOverlayCoordsDataToFileAsync()
        }
    }

    private fun loadOverlayCoordsDataFromFile() {
        val type = object : TypeToken<Map<String, OverlayCoordsData>>() {}.type
        val loaded: Map<String, OverlayCoordsData>? = FileUtils.loadJsonFromFile(overlayCoordsFile, type, gson, "Overlay coords")
        overlayCoordsData = loaded?.toMutableMap() ?: mutableMapOf()
        FeeshGui.applyOverlayCoordsToAllGuis()

        if (loaded != null) {
            FeeshMod.LOGGER.info("[Feesh] Loaded ${overlayCoordsData.size} overlay coordinate entries")
        }
    }

    private fun loadFeeshDataFromFile(file: File): FeeshData? {
        val type = object : TypeToken<FeeshData>() {}.type
        return FileUtils.loadJsonFromFile(file, type, gson, "Feesh data")
    }

    private fun saveOverlayCoordsDataToFileAsync() {
        FileUtils.saveJsonToFileAsync(overlayCoordsFile, overlayCoordsData, gson, executor, saveLock, "Overlay coords")
    }

    /*
     * Schedules save of feeshData to JSON file asynchronously.
     * Debounces saves to prevent too often file writes.
     */
    fun saveFeeshDataToFileAsync() {
        // Capture the target file and data instance now: if the active profile switches before the
        // debounced save executes, the data must still be written to the file it belongs to.
        val targetFile = profileFile(activeProfile)
        val dataSnapshot = feeshData

        synchronized(saveStateLock) {
            if (isFeeshDataSaveScheduled) return

            val now = System.currentTimeMillis()
            val delayMs = (saveDebounceMs - (now - lastFeeshDataSaveAtMs)).coerceAtLeast(0L)
            isFeeshDataSaveScheduled = true

            executor.schedule({
                val json = serializeFeeshDataToJson(dataSnapshot)
                if (json != null) {
                    FileUtils.saveJsonTextToFileAsync(targetFile, json, executor, saveLock, "Feesh data")
                    synchronized(saveStateLock) {
                        isFeeshDataSaveScheduled = false
                        lastFeeshDataSaveAtMs = System.currentTimeMillis()
                    }
                } else {
                    FeeshMod.LOGGER.error("[Feesh] Failed to serialize Feesh data, skipped saving.")
                    synchronized(saveStateLock) {
                        isFeeshDataSaveScheduled = false
                    }
                }
            }, delayMs, TimeUnit.MILLISECONDS)
        }
    }

    /*
     * Forces immediate save of feeshData to JSON file synchronously. Applicable for cases when we need to save data immediately, e.g. on game closed.
     * No debouncing is applied.
     */
    fun forceSaveFeeshDataToFileSync() {
        val json = serializeFeeshDataToJson(feeshData)
        if (json != null) {
            FileUtils.saveJsonTextToFileSync(profileFile(activeProfile), json, saveLock, "Feesh data")
        } else {
            FeeshMod.LOGGER.error("[Feesh] Failed to serialize Feesh data, skipped force saving.")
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
