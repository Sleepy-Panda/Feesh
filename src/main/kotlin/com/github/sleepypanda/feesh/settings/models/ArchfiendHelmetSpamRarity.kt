package com.github.sleepypanda.feesh.settings.models

import com.github.sleepypanda.feesh.utils.enums.Rarity

enum class ArchfiendHelmetSpamRarity(val displayName: String, val colorCode: String) {
    COMMON("Common", Rarity.COMMON.rarityColorCode),
    UNCOMMON("Uncommon", Rarity.UNCOMMON.rarityColorCode),
    RARE("Rare", Rarity.RARE.rarityColorCode),
    EPIC("Epic", Rarity.EPIC.rarityColorCode),
    LEGENDARY("Legendary", Rarity.LEGENDARY.rarityColorCode);

    override fun toString(): String = displayName

    companion object {
        fun fromColorCode(colorCode: String): ArchfiendHelmetSpamRarity? =
            entries.firstOrNull { it.colorCode == colorCode }
    }
}
