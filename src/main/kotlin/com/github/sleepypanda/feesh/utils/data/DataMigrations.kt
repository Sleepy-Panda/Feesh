package com.github.sleepypanda.feesh.utils.data

import com.github.sleepypanda.feesh.FeeshMod
import com.github.sleepypanda.feesh.features.overlays.FishingProfitTracker
import com.github.sleepypanda.feesh.utils.CommonUtils
import com.github.sleepypanda.feesh.utils.data.migrations.UnifiedTrackersMigration
import com.github.sleepypanda.feesh.utils.data.migrations.UserCatchSoundsJsonToConfigMigration
import com.github.sleepypanda.feesh.utils.data.migrations.UserDropSoundsJsonToConfigMigration

/*
 * One-time data migrations, applied in order of declaration.
 * IDs of successfully applied migrations are stored in FeeshData.appliedMigrations.
 */
object DataMigrations {
    private const val LEGACY_BAIT_ITEM_NAMES = "FISHING_PROFIT_TRACKER_COSTS_LEGACY_BAIT_ITEM_NAMES"

    private val migrations: List<Pair<String, () -> Unit>> = listOf(
        LEGACY_BAIT_ITEM_NAMES to { FishingProfitTracker.migrateLegacyBaitCostItemNames() },
        UserCatchSoundsJsonToConfigMigration.ID to { UserCatchSoundsJsonToConfigMigration.migrate() },
        UserDropSoundsJsonToConfigMigration.ID to { UserDropSoundsJsonToConfigMigration.migrate() },
        UnifiedTrackersMigration.ID to { UnifiedTrackersMigration.migrate() },
    )

    fun runMigrations() {
        CommonUtils.runWithCatching("Failed to run data migrations") {
            val applied = PersistentDataManager.feeshData.appliedMigrations
            var isAnyApplied = false
    
            migrations.forEach { (id, migrate) ->
                if (id in applied) return@forEach
                CommonUtils.runWithCatching("Failed to run data migration '$id'") {
                    migrate()
                    applied.add(id)
                    isAnyApplied = true
                    FeeshMod.LOGGER.info("[Feesh] Applied data migration: $id")
                }
            }
    
            if (isAnyApplied) {
                PersistentDataManager.saveFeeshDataToFileAsync()
            }    
        }
    }
}
