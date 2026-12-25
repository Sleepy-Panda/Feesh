package com.github.sleepypanda.feesh.settings.models

import com.github.sleepypanda.feesh.constants.RareDropTypes

// IDs should be aligned with RareDropTypes entry names.
// When adding a new entry, add it to existing user configs via Settings.kt addSelectOptions()
enum class TrackableRareDropTypes(val displayName: String) {
    RADIOACTIVE_VIAL(RareDropTypes.RADIOACTIVE_VIAL.displayName),
    TITANOBOA_SHED(RareDropTypes.TITANOBOA_SHED.displayName),
    SNAKE_EYES(RareDropTypes.SNAKE_EYES.displayName),
    TIKI_MASK(RareDropTypes.TIKI_MASK.displayName),
    PRINCES_CROWN_JEWEL(RareDropTypes.PRINCES_CROWN_JEWEL.displayName);

    override fun toString(): String = displayName
}
