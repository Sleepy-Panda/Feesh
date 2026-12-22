package com.github.sleepypanda.feesh.utils

import com.github.sleepypanda.feesh.FeeshMod
import com.google.gson.Gson
import java.io.File
import java.io.IOException
import java.lang.reflect.Type
import java.nio.ByteBuffer
import java.nio.channels.FileChannel
import java.nio.file.AtomicMoveNotSupportedException
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import java.nio.file.StandardOpenOption

object FileUtils {
    @Volatile
    private var isPlainRenameLogged = false

    @Volatile
    private var isDirectoryFlushFailureLogged = false

    /**
     * Loads JSON data from a file and deserializes it to the specified type.
     * @param file The file to read from
     * @param type The Gson type for deserialization
     * @param gson The Gson instance to use
     * @param logPrefix Prefix for log messages (e.g., "Catch sounds", "Drop sounds")
     * @return The deserialized data, or null if file doesn't exist/is empty/has errors
     */
    fun <T> loadJsonFromFile(
        file: File,
        type: Type,
        gson: Gson,
        logPrefix: String
    ): T? {
        try {
            if (!file.exists() || !file.canRead()) {
                FeeshMod.LOGGER.info("[Feesh] $logPrefix file does not exist, will create with defaults")
                return null
            }
            
            val content = file.readText()
            if (content.isBlank()) {
                FeeshMod.LOGGER.info("[Feesh] $logPrefix file is empty, will create with defaults")
                return null
            }
            
            return gson.fromJson<T>(content, type)
        } catch (e: Exception) {
            FeeshMod.LOGGER.error("[Feesh] Failed to load $logPrefix data", e)
            return null
        }
    }
    
    /**
     * Saves serialized JSON text to a file synchronously using a flushed draft (data.json.tmp) and rename into data.json.
     * This approach is chosen to avoid file being corrupted on power-off when saving the file.
     * @param file The file to write to
     * @param jsonText The JSON text to save
     * @param saveLock Lock object for synchronization
     * @param logPrefix Prefix for log messages
     * @return true if the draft was written and renamed successfully
     */
    fun saveJsonTextToFileSync(
        file: File,
        jsonText: String,
        saveLock: Any,
        logPrefix: String
    ): Boolean {
        return try {
            synchronized(saveLock) {
                saveByRename(file, jsonText)
            }
            true
        } catch (e: Exception) {
            FeeshMod.LOGGER.error("[Feesh] Failed to save $logPrefix data", e)
            false
        }
    }

    /**
     * 1 - write data.json.abc.tmp.
     * 2 - flush the temp file with draft (reach the storage).
     * 3 - rename it to data.json. This changes the directory's files list.
     * 4 - flush the directory to request persistence of that rename.
     */
    private fun saveByRename(file: File, text: String) {
        val target = file.toPath().toAbsolutePath()
        val parent = target.parent ?: throw IOException("JSON file has no parent directory: $target")
        Files.createDirectories(parent)

        val draft = Files.createTempFile(parent, "${target.fileName}.", ".tmp")
        try {
            FileChannel.open(draft, StandardOpenOption.WRITE).use { channel ->
                val bytes = ByteBuffer.wrap(text.toByteArray(Charsets.UTF_8))
                while (bytes.hasRemaining()) {
                    channel.write(bytes)
                }
                channel.force(true)
            }
            renameTempFile(draft, target)
            flushDirectory(parent)
        } catch (e: Exception) {
            try {
                Files.deleteIfExists(draft)
            } catch (deleteError: IOException) {
                e.addSuppressed(deleteError)
            }
            throw e
        }
    }

    private fun renameTempFile(source: Path, target: Path) {
        try {
            Files.move(
                source,
                target,
                StandardCopyOption.REPLACE_EXISTING,
                StandardCopyOption.ATOMIC_MOVE
            )
        } catch (_: AtomicMoveNotSupportedException) {
            if (!isPlainRenameLogged) {
                isPlainRenameLogged = true
                FeeshMod.LOGGER.warn(
                    "[Feesh] This drive cannot rename ${target.fileName} in one step. Using a plain replace instead."
                )
            }
            Files.move(source, target, StandardCopyOption.REPLACE_EXISTING)
        }
    }

    private fun flushDirectory(directory: Path) {
        try {
            FileChannel.open(directory, StandardOpenOption.READ).use { it.force(true) }
        } catch (e: Exception) {
            if (!isDirectoryFlushFailureLogged) {
                isDirectoryFlushFailureLogged = true
                FeeshMod.LOGGER.warn("[Feesh] This system cannot flush a directory after renaming a file.", e)
            }
        }
    }
}
