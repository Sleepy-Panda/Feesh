package com.github.sleepypanda.feesh.utils.data

import com.github.sleepypanda.feesh.features.overlays.CatchCounterData
import com.github.sleepypanda.feesh.features.overlays.DropCounterData

/*
 * Legacy per-world tracker data structures.
 * Kept only so old data.json files still deserialize; values are moved into the unified
 * SeaCreatureCatchesTracker / RareDropsTracker data by UnifiedTrackersMigration, then cleared.
 */
@Deprecated("Migrated to unified SeaCreatureCatchesTracker data")
data class LegacyHubTrackerData(
    val hubGuardian: CatchCounterData = CatchCounterData(),
    val waterHydra: CatchCounterData = CatchCounterData()
) {
    fun clear() {
        hubGuardian.reset()
        waterHydra.reset()
    }
}

@Deprecated("Migrated to unified SeaCreatureCatchesTracker data")
data class LegacyJerryWorkshopTrackerData(
    val yeti: CatchCounterData = CatchCounterData(),
    val reindrake: CatchCounterData = CatchCounterData()
) {
    fun clear() {
        yeti.reset()
        reindrake.reset()
    }
}

@Deprecated("Migrated to unified SeaCreatureCatchesTracker / RareDropsTracker data")
data class LegacyBayouTrackerData(
    val titanoboa: CatchCounterData = CatchCounterData(),
    val titanoboaSheds: DropCounterData = DropCounterData(),
    val snakeEyes: DropCounterData = DropCounterData(),
) {
    fun clear() {
        titanoboa.reset()
        titanoboaSheds.reset()
        snakeEyes.reset()
    }
}

@Deprecated("Migrated to unified SeaCreatureCatchesTracker / RareDropsTracker data")
data class LegacyWaterHotspotsTrackerData(
    val wikiTiki: CatchCounterData = CatchCounterData(),
    val tikiMasks: DropCounterData = DropCounterData()
) {
    fun clear() {
        wikiTiki.reset()
        tikiMasks.reset()
    }
}

@Deprecated("Migrated to unified SeaCreatureCatchesTracker / RareDropsTracker data")
data class LegacyCrimsonIsleTrackerData(
    val thunder: CatchCounterData = CatchCounterData(),
    val lordJawbus: CatchCounterData = CatchCounterData(),
    val fieryScuttler: CatchCounterData = CatchCounterData(),
    val ragnarok: CatchCounterData = CatchCounterData(),
    val plhlegblast: CatchCounterData = CatchCounterData(),
    val radioactiveVials: DropCounterData = DropCounterData()
) {
    fun clear() {
        thunder.reset()
        lordJawbus.reset()
        fieryScuttler.reset()
        ragnarok.reset()
        plhlegblast.reset()
        radioactiveVials.reset()
    }
}

@Deprecated("Migrated to unified SeaCreatureCatchesTracker data")
data class LegacyMoongladeMarshWaterTrackerData(
    val lochEmperor: CatchCounterData = CatchCounterData(),
    val nessie: CatchCounterData = CatchCounterData()
) {
    fun clear() {
        lochEmperor.reset()
        nessie.reset()
    }
}

@Deprecated("Migrated to unified SeaCreatureCatchesTracker data")
data class LegacyTorrhusCanyonTrackerData(
    val silkbreeze: CatchCounterData = CatchCounterData(),
    val giantIsopod: CatchCounterData = CatchCounterData()
) {
    fun clear() {
        silkbreeze.reset()
        giantIsopod.reset()
    }
}

@Deprecated("Migrated to unified SeaCreatureCatchesTracker / RareDropsTracker data")
data class LegacyLotusAtollTrackerData(
    val puddleJumper: CatchCounterData = CatchCounterData(),
    val frogPrince: CatchCounterData = CatchCounterData(),
    val princesCrownJewels: DropCounterData = DropCounterData(),
) {
    fun clear() {
        puddleJumper.reset()
        frogPrince.reset()
        princesCrownJewels.reset()
    }
}
