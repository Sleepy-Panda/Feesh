package com.github.sleepypanda.feesh.settings.models

import com.github.sleepypanda.feesh.constants.SeaCreatureNames

// IDs should be aligned with Sea Creatures names using the following logic:
// displayName = Lord Jawbus -> LORD_JAWBUS
// When adding a new entry, add it to existing user configs via Settings.kt addSelectOptions()
enum class TrackableSeaCreatureTypes(val displayName: String) {
    HUB_GUARDIAN(SeaCreatureNames.HUB_GUARDIAN),
    WATER_HYDRA(SeaCreatureNames.WATER_HYDRA),
    WIKI_TIKI(SeaCreatureNames.WIKI_TIKI),
    YETI(SeaCreatureNames.YETI),
    REINDRAKE(SeaCreatureNames.REINDRAKE),
    THUNDER(SeaCreatureNames.THUNDER),
    LORD_JAWBUS(SeaCreatureNames.LORD_JAWBUS),
    FIERY_SCUTTLER(SeaCreatureNames.FIERY_SCUTTLER),
    RAGNAROK(SeaCreatureNames.RAGNAROK),
    PLHLEGBLAST(SeaCreatureNames.PLHLEGBLAST),
    TITANOBOA(SeaCreatureNames.TITANOBOA),
    THE_LOCH_EMPEROR(SeaCreatureNames.THE_LOCH_EMPEROR),
    NESSIE(SeaCreatureNames.NESSIE),
    PUDDLE_JUMPER(SeaCreatureNames.PUDDLE_JUMPER),
    FROG_PRINCE(SeaCreatureNames.FROG_PRINCE),
    SILKBREEZE(SeaCreatureNames.SILKBREEZE),
    GIANT_ISOPOD(SeaCreatureNames.GIANT_ISOPOD);

    override fun toString(): String = displayName
}
