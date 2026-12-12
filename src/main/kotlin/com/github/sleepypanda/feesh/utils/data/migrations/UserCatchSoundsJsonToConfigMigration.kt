package com.github.sleepypanda.feesh.utils.data.migrations

import com.github.sleepypanda.feesh.FeeshMod
import com.github.sleepypanda.feesh.settings.Settings
import com.github.sleepypanda.feesh.settings.categories.Alerts
import com.github.sleepypanda.feesh.utils.data.CustomSoundsManager

/*
 * Migrates custom catch sounds from legacy userCatchSounds.json into the config.
 * The file is absent for fresh installs, then the migration is a no-op but still recorded as applied.
 */
object UserCatchSoundsJsonToConfigMigration {
    const val ID = "USER_CATCH_SOUNDS_JSON_TO_CONFIG"

    fun migrate() {
        val legacySounds = CustomSoundsManager.readLegacyCatchSounds() ?: return

        var migratedCount = 0
        legacySounds.forEach { (seaCreatureName, data) ->
            if (data.source.isBlank()) return@forEach
            if (Alerts.customSeaCreatureAlertSounds.setSeaCreatureSound(seaCreatureName, data.source)) migratedCount++
        }

        CustomSoundsManager.renameLegacyCatchSoundsToBackup()
        if (migratedCount > 0) {
            Settings.save()
            FeeshMod.LOGGER.info("[Feesh] Migrated $migratedCount custom catch sounds from userCatchSounds.json to the settings config.")
        }
    }
}
