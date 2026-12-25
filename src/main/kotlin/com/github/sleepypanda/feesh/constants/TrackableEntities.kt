package com.github.sleepypanda.feesh.constants

import com.github.sleepypanda.feesh.utils.WorldUtils

/**
 * Declarative description of a sea creature tracked by SeaCreatureCatchesTracker.
 * Adding a new world / creature = adding one entry to [TrackableSeaCreatures.entries]
 * plus one enum entry in TrackableSeaCreatureTypes.
 */
data class TrackableSeaCreature(
    val seaCreatureName: String, // Matches SeaCreatureInfo.name
    val worlds: List<String>, // Worlds where the creature is counted and shown
    val onlyTypes: List<String> = emptyList(), // If not empty, only catches with any of these types are counted (e.g. Crimson Isle lava)
    val excludeTypes: List<String> = emptyList(), // Catches with any of these types are not counted (e.g. Moonglade Marsh lava)
    val requiresHotspot: Boolean = false, // Counted and shown only while fishing in a hotspot
    val requiresZone: String? = null, // Counted and shown only in this zone (e.g. Plhlegblast Pool)
)

/**
 * Declarative description of a rare drop tracked by RareDropsTracker.
 * Adding a new drop = adding one entry to [TrackableRareDrops.entries]
 * plus one enum entry in TrackableRareDropTypes.
 */
data class TrackableRareDrop(
    val itemName: String, // Matches RareDropEvent.itemName
    val sourceSeaCreatureName: String, // Sea creature whose catches increment catchesSinceLast ("X ago" line)
    val worlds: List<String> = emptyList(), // Worlds where the drop is counted and shown
    val requiresWaterHotspotWorld: Boolean = false, // Counted and shown in any water hotspot fishing world
)

object TrackableSeaCreatures {
    val entries = listOf(
        // HUB
        TrackableSeaCreature(SeaCreatureNames.HUB_GUARDIAN, worlds = listOf(WorldUtils.HUB)),
        TrackableSeaCreature(SeaCreatureNames.WATER_HYDRA, worlds = listOf(WorldUtils.HUB)),

        // WATER HOTSPOTS
        TrackableSeaCreature(SeaCreatureNames.WIKI_TIKI, worlds = WorldUtils.WATER_HOTSPOT_WORLDS, requiresHotspot = true),

        // JERRY'S WORKSHOP
        TrackableSeaCreature(SeaCreatureNames.YETI, worlds = listOf(WorldUtils.JERRY_WORKSHOP)),
        TrackableSeaCreature(SeaCreatureNames.REINDRAKE, worlds = listOf(WorldUtils.JERRY_WORKSHOP)),

        // CRIMSON ISLE
        TrackableSeaCreature(SeaCreatureNames.THUNDER, worlds = listOf(WorldUtils.CRIMSON_ISLE), onlyTypes = listOf(SeaCreatures.TYPE_CRIMSON_ISLE_LAVA)),
        TrackableSeaCreature(SeaCreatureNames.LORD_JAWBUS, worlds = listOf(WorldUtils.CRIMSON_ISLE), onlyTypes = listOf(SeaCreatures.TYPE_CRIMSON_ISLE_LAVA)),
        TrackableSeaCreature(SeaCreatureNames.FIERY_SCUTTLER, worlds = listOf(WorldUtils.CRIMSON_ISLE), onlyTypes = listOf(SeaCreatures.TYPE_CRIMSON_ISLE_LAVA), requiresHotspot = true),
        TrackableSeaCreature(SeaCreatureNames.RAGNAROK, worlds = listOf(WorldUtils.CRIMSON_ISLE), onlyTypes = listOf(SeaCreatures.TYPE_CRIMSON_ISLE_LAVA), requiresHotspot = true),
        TrackableSeaCreature(SeaCreatureNames.PLHLEGBLAST, worlds = listOf(WorldUtils.CRIMSON_ISLE), onlyTypes = listOf(SeaCreatures.TYPE_CRIMSON_ISLE_LAVA), requiresZone = WorldUtils.PLHLEGBLAST_POOL),

        // BACKWATER BAYOU
        TrackableSeaCreature(SeaCreatureNames.TITANOBOA, worlds = listOf(WorldUtils.BACKWATER_BAYOU)),

        // MOONGLADE MARSH (water fishing only, lava creatures are excluded)
        TrackableSeaCreature(SeaCreatureNames.THE_LOCH_EMPEROR, worlds = listOf(WorldUtils.MOONGLADE_MARSH), excludeTypes = listOf(SeaCreatures.TYPE_MOONGLADE_MARSH_LAVA)),
        TrackableSeaCreature(SeaCreatureNames.NESSIE, worlds = listOf(WorldUtils.MOONGLADE_MARSH), excludeTypes = listOf(SeaCreatures.TYPE_MOONGLADE_MARSH_LAVA)),

        // LOTUS ATOLL
        TrackableSeaCreature(SeaCreatureNames.PUDDLE_JUMPER, worlds = listOf(WorldUtils.LOTUS_ATOLL)),
        TrackableSeaCreature(SeaCreatureNames.FROG_PRINCE, worlds = listOf(WorldUtils.LOTUS_ATOLL)),

        // TORRHUS CANYON
        TrackableSeaCreature(SeaCreatureNames.SILKBREEZE, worlds = listOf(WorldUtils.TORRHUS_CANYON)),
        TrackableSeaCreature(SeaCreatureNames.GIANT_ISOPOD, worlds = listOf(WorldUtils.TORRHUS_CANYON)),
    )
}

object TrackableRareDrops {
    val entries = listOf(
        TrackableRareDrop(
            itemName = RareDropTypes.RADIOACTIVE_VIAL.displayName,
            sourceSeaCreatureName = SeaCreatureNames.LORD_JAWBUS,
            worlds = listOf(WorldUtils.CRIMSON_ISLE),
        ),
        TrackableRareDrop(
            itemName = RareDropTypes.TITANOBOA_SHED.displayName,
            sourceSeaCreatureName = SeaCreatureNames.TITANOBOA,
            worlds = listOf(WorldUtils.BACKWATER_BAYOU),
        ),
        TrackableRareDrop(
            itemName = RareDropTypes.SNAKE_EYES.displayName,
            sourceSeaCreatureName = SeaCreatureNames.TITANOBOA,
            worlds = listOf(WorldUtils.BACKWATER_BAYOU),
        ),
        TrackableRareDrop(
            itemName = RareDropTypes.TIKI_MASK.displayName,
            sourceSeaCreatureName = SeaCreatureNames.WIKI_TIKI,
            requiresWaterHotspotWorld = true,
        ),
        TrackableRareDrop(
            itemName = RareDropTypes.PRINCES_CROWN_JEWEL.displayName,
            sourceSeaCreatureName = SeaCreatureNames.FROG_PRINCE,
            worlds = listOf(WorldUtils.LOTUS_ATOLL),
        ),
    )
}
