package com.github.sleepypanda.feesh.utils.data.migrations

import com.github.sleepypanda.feesh.constants.RareDropTypes
import com.github.sleepypanda.feesh.constants.SeaCreatureNames
import com.github.sleepypanda.feesh.features.overlays.CatchCounterData
import com.github.sleepypanda.feesh.features.overlays.DropCounterData
import com.github.sleepypanda.feesh.utils.data.PersistentDataManager

/*
 * Moves data from the removed per-world trackers (Hub, Jerry's Workshop, Bayou, Water Hotspots,
 * Crimson Isle, Moonglade Marsh, Torrhus Canyon, Lotus Atoll) into the unified
 * SeaCreatureCatchesTracker / RareDropsTracker data, then clears the legacy objects.
 */
@Suppress("DEPRECATION")
object UnifiedTrackersMigration {
    const val ID = "UNIFIED_CATCHES_AND_DROPS_TRACKERS"

    fun migrate() {
        val feeshData = PersistentDataManager.feeshData
        val catches = feeshData.seaCreatureCatchesTracker.catches
        val drops = feeshData.rareDropsTracker.drops

        fun migrateCatch(source: CatchCounterData, seaCreatureName: String) {
            if (source.hasData() && !catches.containsKey(seaCreatureName)) catches[seaCreatureName] = source
        }

        fun migrateDrop(source: DropCounterData, itemName: String) {
            if (source.hasData() && !drops.containsKey(itemName)) drops[itemName] = source
        }

        migrateCatch(feeshData.hubTracker.hubGuardian, SeaCreatureNames.HUB_GUARDIAN)
        migrateCatch(feeshData.hubTracker.waterHydra, SeaCreatureNames.WATER_HYDRA)

        migrateCatch(feeshData.jerryWorkshop.yeti, SeaCreatureNames.YETI)
        migrateCatch(feeshData.jerryWorkshop.reindrake, SeaCreatureNames.REINDRAKE)

        migrateCatch(feeshData.bayouTracker.titanoboa, SeaCreatureNames.TITANOBOA)
        migrateDrop(feeshData.bayouTracker.titanoboaSheds, RareDropTypes.TITANOBOA_SHED.displayName)
        migrateDrop(feeshData.bayouTracker.snakeEyes, RareDropTypes.SNAKE_EYES.displayName)

        migrateCatch(feeshData.waterHotspotsTracker.wikiTiki, SeaCreatureNames.WIKI_TIKI)
        migrateDrop(feeshData.waterHotspotsTracker.tikiMasks, RareDropTypes.TIKI_MASK.displayName)

        migrateCatch(feeshData.crimsonIsle.thunder, SeaCreatureNames.THUNDER)
        migrateCatch(feeshData.crimsonIsle.lordJawbus, SeaCreatureNames.LORD_JAWBUS)
        migrateCatch(feeshData.crimsonIsle.fieryScuttler, SeaCreatureNames.FIERY_SCUTTLER)
        migrateCatch(feeshData.crimsonIsle.ragnarok, SeaCreatureNames.RAGNAROK)
        migrateCatch(feeshData.crimsonIsle.plhlegblast, SeaCreatureNames.PLHLEGBLAST)
        migrateDrop(feeshData.crimsonIsle.radioactiveVials, RareDropTypes.RADIOACTIVE_VIAL.displayName)

        migrateCatch(feeshData.galateaWater.lochEmperor, SeaCreatureNames.THE_LOCH_EMPEROR)
        migrateCatch(feeshData.galateaWater.nessie, SeaCreatureNames.NESSIE)

        migrateCatch(feeshData.torrhusCanyon.silkbreeze, SeaCreatureNames.SILKBREEZE)
        migrateCatch(feeshData.torrhusCanyon.giantIsopod, SeaCreatureNames.GIANT_ISOPOD)

        migrateCatch(feeshData.lotusAtollTracker.puddleJumper, SeaCreatureNames.PUDDLE_JUMPER)
        migrateCatch(feeshData.lotusAtollTracker.frogPrince, SeaCreatureNames.FROG_PRINCE)
        migrateDrop(feeshData.lotusAtollTracker.princesCrownJewels, RareDropTypes.PRINCES_CROWN_JEWEL.displayName)

        feeshData.hubTracker.clear()
        feeshData.jerryWorkshop.clear()
        feeshData.bayouTracker.clear()
        feeshData.waterHotspotsTracker.clear()
        feeshData.crimsonIsle.clear()
        feeshData.galateaWater.clear()
        feeshData.torrhusCanyon.clear()
        feeshData.lotusAtollTracker.clear()
    }
}
