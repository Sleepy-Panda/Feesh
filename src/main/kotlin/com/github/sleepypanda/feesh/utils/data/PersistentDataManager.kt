package com.github.sleepypanda.feesh.utils.data

import com.github.sleepypanda.feesh.FeeshMod
import com.github.sleepypanda.feesh.events.EventBus
import com.github.sleepypanda.feesh.events.models.ClientTickEvent
import com.github.sleepypanda.feesh.events.models.GameClosedEvent
import com.github.sleepypanda.feesh.utils.CommonUtils
import com.github.sleepypanda.feesh.utils.FileUtils
import com.github.sleepypanda.feesh.utils.gui.FeeshGui
import com.github.sleepypanda.feesh.utils.enums.Alignment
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

    private const val DATA_FILE_NAME = "data.json"
    private const val OVERLAY_COORDS_FILE_NAME = "overlayCoordsData.json"
    private const val CONFIG_FILE_NAME = "config.jsonc"
    private const val BACKUP_DIR_NAME = "backup"
    private const val MAX_BACKUPS = 20
    private const val SAVE_INTERVAL_TICKS = 20 * 5

    private val backupFileNames = listOf(
        DATA_FILE_NAME,
        CONFIG_FILE_NAME,
        OVERLAY_COORDS_FILE_NAME
    )

    val backupDir: File = File(feeshConfigDir, BACKUP_DIR_NAME) // MC/config/feesh/backup

    var feeshData: FeeshData = FeeshData()
    private val feeshDataFile: File = File(feeshConfigDir, DATA_FILE_NAME)

    private var overlayCoordsData: MutableMap<String, OverlayCoordsData> = mutableMapOf()
    private val overlayCoordsFile: File = File(feeshConfigDir, OVERLAY_COORDS_FILE_NAME)

    private val saveLock = Any()
    private val saveStateLock = Any()
    private var tickCounter = 0

    private var isFeeshDataDirty = false
    private var feeshDataRevision = 0L
    private var lastSavedFeeshDataJson: String? = null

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

    private data class JsonSnapshot(val json: String, val revision: Long)
    
    fun init() {
        loadFeeshDataFromFile()
        loadOverlayCoordsDataFromFile()
        EventBus.subscribe(ClientTickEvent::class, ::onClientTick)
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

            saveOverlayCoordsDataToFileSync()
            forceSaveFeeshDataToFileSync()
            backupFiles()

            val elapsedMs = (System.nanoTime() - startNanos) / 1_000_000
            val elapsedSec = elapsedMs / 1000.0
            FeeshMod.LOGGER.info("[Feesh] Save and backup data finished in ${elapsedMs}ms (${elapsedSec}s).")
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
    
    private fun loadFeeshDataFromFile() {
        val type = object : TypeToken<FeeshData>() {}.type
        val loaded: FeeshData? = FileUtils.loadJsonFromFile(feeshDataFile, type, gson, "Feesh data")
        feeshData = loaded ?: FeeshData()
        lastSavedFeeshDataJson = if (loaded != null) serializeFeeshDataToJson() else null
        if (loaded != null) {
            FeeshMod.LOGGER.info("[Feesh] Successfully loaded Feesh data entries")
        }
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
        synchronized(saveStateLock) {
            feeshDataRevision++
            isFeeshDataDirty = true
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
    fun forceSaveFeeshDataToFileSync() {
        val snapshot = createFeeshDataSnapshot(requireDirty = false)
        if (snapshot == null) {
            synchronized(saveStateLock) {
                isFeeshDataDirty = true
            }
            FeeshMod.LOGGER.error("[Feesh] Failed to serialize Feesh data, skipped force saving.")
            return
        }

        runWriteAndWait("Failed to force save Feesh data") {
            writeFeeshDataSnapshot(snapshot)
        }
    }

    private fun createFeeshDataSnapshot(requireDirty: Boolean): JsonSnapshot? {
        val revision = synchronized(saveStateLock) {
            if (requireDirty && !isFeeshDataDirty) return null
            feeshDataRevision
        }
        val json = serializeFeeshDataToJson() ?: return null
        return JsonSnapshot(json, revision)
    }

    private fun writeFeeshDataSnapshot(snapshot: JsonSnapshot): Boolean {
        if (snapshot.json == lastSavedFeeshDataJson) {
            markFeeshDataSaved(snapshot.revision)
            return true
        }

        val saved = FileUtils.saveJsonTextToFileSync(feeshDataFile, snapshot.json, saveLock, "Feesh data")
        if (saved) {
            lastSavedFeeshDataJson = snapshot.json
            markFeeshDataSaved(snapshot.revision)
        } else {
            synchronized(saveStateLock) {
                isFeeshDataDirty = true
            }
        }
        return saved
    }

    private fun markFeeshDataSaved(revision: Long) {
        synchronized(saveStateLock) {
            if (feeshDataRevision == revision) {
                isFeeshDataDirty = false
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

    private fun serializeFeeshDataToJson(): String? {
        return try {
            gson.toJson(feeshData)
        } catch (ex: ConcurrentModificationException) {
            FeeshMod.LOGGER.error("[Feesh] ConcurrentModificationException occurred while serializing Feesh data.", ex)
            null
        } catch (ex: Exception) {
            FeeshMod.LOGGER.error("[Feesh] Failed to serialize Feesh data.", ex)
            null
        }
    }
}
