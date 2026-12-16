package com.github.sleepypanda.feesh.utils.data

import com.github.sleepypanda.feesh.features.overlays.JerryWorkshopTracker
import com.github.sleepypanda.feesh.features.overlays.TreasureFishingTracker
import com.github.sleepypanda.feesh.features.overlays.SeaCreaturesTracker
import com.github.sleepypanda.feesh.features.overlays.BayouTracker
import com.github.sleepypanda.feesh.features.overlays.WaterHotspotsTracker
import com.github.sleepypanda.feesh.features.overlays.CrimsonIsleTracker
import com.github.sleepypanda.feesh.features.overlays.MoongladeMarshWaterTracker
import com.github.sleepypanda.feesh.features.overlays.HubTracker
import com.github.sleepypanda.feesh.features.overlays.LotusAtollTracker
import com.github.sleepypanda.feesh.features.overlays.TorrhusCanyonTracker
import com.github.sleepypanda.feesh.features.overlays.ArchfiendDiceProfitTracker
import com.github.sleepypanda.feesh.features.overlays.FishingProfitTracker
import com.github.sleepypanda.feesh.features.overlays.MagmaCoreFishingTracker
import com.github.sleepypanda.feesh.features.shared.RareDropCounter

data class FeeshData(
    var isWelcomeMessageShown: Boolean = false,
    var lastChangelogShown: String = "0.0.0",
    val appliedMigrations: MutableList<String> = mutableListOf(),
    var isFishingBagEnabled: Boolean? = null, // Null for unknown state,
    val jerryWorkshop: JerryWorkshopTracker.JerryWorkshopTrackerData = JerryWorkshopTracker.JerryWorkshopTrackerData(),
    val treasureFishing: TreasureFishingTracker.TreasureFishingData = TreasureFishingTracker.TreasureFishingData(),
    val seaCreatures: SeaCreaturesTracker.SeaCreaturesTrackerData = SeaCreaturesTracker.SeaCreaturesTrackerData(),
    val bayouTracker: BayouTracker.BayouTrackerData = BayouTracker.BayouTrackerData(),
    val waterHotspotsTracker: WaterHotspotsTracker.WaterHotspotsTrackerData = WaterHotspotsTracker.WaterHotspotsTrackerData(),
    val crimsonIsle: CrimsonIsleTracker.CrimsonIsleTrackerData = CrimsonIsleTracker.CrimsonIsleTrackerData(),
    val galateaWater: MoongladeMarshWaterTracker.MoongladeMarshWaterTrackerData = MoongladeMarshWaterTracker.MoongladeMarshWaterTrackerData(),
    val torrhusCanyon: TorrhusCanyonTracker.TorrhusCanyonTrackerData = TorrhusCanyonTracker.TorrhusCanyonTrackerData(),
    val lotusAtollTracker: LotusAtollTracker.LotusAtollTrackerData = LotusAtollTracker.LotusAtollTrackerData(),
    val hubTracker: HubTracker.HubTrackerData = HubTracker.HubTrackerData(),   
    val archfiendDiceProfit: ArchfiendDiceProfitTracker.ArchfiendDiceProfitData = ArchfiendDiceProfitTracker.ArchfiendDiceProfitData(),
    val fishingProfit: FishingProfitTracker.FishingProfitData = FishingProfitTracker.FishingProfitData(),
    val magmaCoreFishing: MagmaCoreFishingTracker.MagmaCoreFishingData = MagmaCoreFishingTracker.MagmaCoreFishingData(),
    val rareDropNotifications: RareDropCounter.RareDropNotificationsData = RareDropCounter.RareDropNotificationsData(),
    val personalBest: PersonalBestData = PersonalBestData(),
)
