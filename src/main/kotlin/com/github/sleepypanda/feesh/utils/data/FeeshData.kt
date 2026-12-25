package com.github.sleepypanda.feesh.utils.data

import com.github.sleepypanda.feesh.features.overlays.TreasureFishingTracker
import com.github.sleepypanda.feesh.features.overlays.SeaCreaturesTracker
import com.github.sleepypanda.feesh.features.overlays.SeaCreatureCatchesTracker
import com.github.sleepypanda.feesh.features.overlays.RareDropsTracker
import com.github.sleepypanda.feesh.features.overlays.ArchfiendDiceProfitTracker
import com.github.sleepypanda.feesh.features.overlays.FishingProfitTracker
import com.github.sleepypanda.feesh.features.overlays.MagmaCoreFishingTracker
import com.github.sleepypanda.feesh.features.shared.RareDropCounter

@Suppress("DEPRECATION")
data class FeeshData(
    var isWelcomeMessageShown: Boolean = false,
    var lastChangelogShown: String = "0.0.0",
    val appliedMigrations: MutableList<String> = mutableListOf(),
    var isFishingBagEnabled: Boolean? = null, // Null for unknown state,
    // Legacy per-world tracker data, kept only for UnifiedTrackersMigration to read old data.json files. Cleared after migration.
    val hubTracker: LegacyHubTrackerData = LegacyHubTrackerData(),
    val jerryWorkshop: LegacyJerryWorkshopTrackerData = LegacyJerryWorkshopTrackerData(),
    val bayouTracker: LegacyBayouTrackerData = LegacyBayouTrackerData(),
    val waterHotspotsTracker: LegacyWaterHotspotsTrackerData = LegacyWaterHotspotsTrackerData(),
    val crimsonIsle: LegacyCrimsonIsleTrackerData = LegacyCrimsonIsleTrackerData(),
    val galateaWater: LegacyMoongladeMarshWaterTrackerData = LegacyMoongladeMarshWaterTrackerData(),
    val torrhusCanyon: LegacyTorrhusCanyonTrackerData = LegacyTorrhusCanyonTrackerData(),
    val lotusAtollTracker: LegacyLotusAtollTrackerData = LegacyLotusAtollTrackerData(),
    // End of legacy section
    val treasureFishing: TreasureFishingTracker.TreasureFishingData = TreasureFishingTracker.TreasureFishingData(),
    val seaCreatures: SeaCreaturesTracker.SeaCreaturesTrackerData = SeaCreaturesTracker.SeaCreaturesTrackerData(),
    val archfiendDiceProfit: ArchfiendDiceProfitTracker.ArchfiendDiceProfitData = ArchfiendDiceProfitTracker.ArchfiendDiceProfitData(),
    val fishingProfit: FishingProfitTracker.FishingProfitData = FishingProfitTracker.FishingProfitData(),
    val magmaCoreFishing: MagmaCoreFishingTracker.MagmaCoreFishingData = MagmaCoreFishingTracker.MagmaCoreFishingData(),
    val rareDropNotifications: RareDropCounter.RareDropNotificationsData = RareDropCounter.RareDropNotificationsData(),
    val personalBest: PersonalBestData = PersonalBestData(),
    val seaCreatureCatchesTracker: SeaCreatureCatchesTracker.SeaCreatureCatchesData = SeaCreatureCatchesTracker.SeaCreatureCatchesData(),
    val rareDropsTracker: RareDropsTracker.RareDropsData = RareDropsTracker.RareDropsData(),
)
