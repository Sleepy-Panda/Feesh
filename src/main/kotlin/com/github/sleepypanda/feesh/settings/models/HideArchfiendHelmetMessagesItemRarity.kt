package com.github.sleepypanda.feesh.settings.models

import com.github.sleepypanda.feesh.utils.enums.Rarity

enum class HideArchfiendHelmetMessagesItemRarity(val displayName: String, val colorCode: String) {
    COMMON("Common", Rarity.COMMON.rarityColorCode),
    UNCOMMON("Uncommon", Rarity.UNCOMMON.rarityColorCode),
    RARE("Rare", Rarity.RARE.rarityColorCode),
    EPIC("Epic", Rarity.EPIC.rarityColorCode);

    override fun toString(): String = displayName

    companion object {
        fun fromColorCode(colorCode: String): HideArchfiendHelmetMessagesItemRarity? =
            entries.firstOrNull { it.colorCode == colorCode }
    }
}
