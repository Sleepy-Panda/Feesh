package com.github.sleepypanda.feesh.utils.data.migrations

import com.github.sleepypanda.feesh.FeeshMod
import com.github.sleepypanda.feesh.settings.Settings
import com.github.sleepypanda.feesh.settings.categories.Alerts
import com.github.sleepypanda.feesh.utils.data.CustomSoundsManager

/*
 * Migrates custom drop sounds from legacy userDropSounds.json into the RC config.
 */
object UserDropSoundsJsonToConfigMigration {
    const val ID = "USER_DROP_SOUNDS_JSON_TO_CONFIG"

    fun migrate() {
        val legacySounds = CustomSoundsManager.readLegacyDropSounds() ?: return

        var migratedCount = 0
        legacySounds.forEach { (dropId, data) ->
            if (data.source.isBlank()) return@forEach
            if (Alerts.customRareDropAlertSounds.setRareDropSound(dropId, data.source)) migratedCount++
        }

        CustomSoundsManager.renameLegacyDropSoundsToBackup()
        
        if (migratedCount > 0) {
            Settings.save()
            FeeshMod.LOGGER.info("[Feesh] Migrated $migratedCount custom drop sounds from userDropSounds.json to the settings config.")
        }
    }
}
