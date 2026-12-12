package com.github.sleepypanda.feesh.utils.data

import com.github.sleepypanda.feesh.FeeshMod
import com.github.sleepypanda.feesh.utils.CommonUtils
import com.github.sleepypanda.feesh.utils.FileUtils
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.reflect.TypeToken
import net.fabricmc.loader.api.FabricLoader
import java.io.File

// Legacy data classes from userCatchSounds.json / userDropSounds.json (pre-1.21.0)
// Keeping for the one-time migration from json to the config
data class UserCatchSoundData(
    val source: String
)

data class UserDropSoundData(
    val source: String
)

object CustomSoundsManager {
    private val configDir: File = FabricLoader.getInstance().configDir.toFile() // MC/config
    private val feeshConfigDir: File = File(configDir, FeeshMod.MOD_ID) // MC/config/feesh

    val soundsDir: File = File(feeshConfigDir, "sounds")

    private val legacyCatchSoundsFile: File = File(feeshConfigDir, "userCatchSounds.json")
    private val legacyDropSoundsFile: File = File(feeshConfigDir, "userDropSounds.json")

    private val gson: Gson = GsonBuilder().setPrettyPrinting().create()

    fun init() {
        CommonUtils.runWithCatching("Failed to initialize custom user sounds.") {
            initSoundsFolder()
        }
    }

    private fun initSoundsFolder() {
        val created = !soundsDir.exists()
        soundsDir.mkdirs()
        if (created) {
            FeeshMod.LOGGER.info("[Feesh] Created custom sounds folder: ${soundsDir.absolutePath}")
        }
    }

    fun resolveUserSoundFile(fileName: String): File? {
        val name = fileName.trim()
        if (name.isEmpty() || name == "." || name == ".." || name.contains('/') || name.contains('\\') || name.contains(':')) {
            return null
        }
        val file = File(soundsDir, name)
        return if (file.isFile) file else null
    }

    // Returns null when the legacy file does not exist
    fun readLegacyCatchSounds(): Map<String, UserCatchSoundData>? {
        if (!legacyCatchSoundsFile.isFile) return null
        val type = object : TypeToken<Map<String, UserCatchSoundData>>() {}.type
        return FileUtils.loadJsonFromFile(legacyCatchSoundsFile, type, gson, "Catch sounds")
    }

    // Returns null when the legacy file does not exist
    fun readLegacyDropSounds(): Map<String, UserDropSoundData>? {
        if (!legacyDropSoundsFile.isFile) return null
        val type = object : TypeToken<Map<String, UserDropSoundData>>() {}.type
        return FileUtils.loadJsonFromFile(legacyDropSoundsFile, type, gson, "Drop sounds")
    }

    fun renameLegacyCatchSoundsToBackup() = renameToBackup(legacyCatchSoundsFile)

    fun renameLegacyDropSoundsToBackup() = renameToBackup(legacyDropSoundsFile)

    private fun renameToBackup(file: File) {
        if (!file.isFile) return
        val backup = File(file.parentFile, "${file.name}.backup")
        CommonUtils.runWithCatching("Failed to rename legacy sounds file ${file.name}") {
            if (file.renameTo(backup)) {
                FeeshMod.LOGGER.info("[Feesh] Renamed legacy sounds file to ${backup.name}")
            }
        }
    }
}
