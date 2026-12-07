package com.github.sleepypanda.feesh.utils.enums

/**
 * Represents the rarity of an item.
 * 
 * @property rarityColorCode The color code of the rarity (e.g., "§6")
 * @property displayName The display name of the rarity (e.g., "Legendary")
 * @property numericCode The numeric code of the rarity, used for sorting or IDs construction (e.g., 4 for LEGENDARY)
 */
enum class Rarity(val rarityColorCode: String, val displayName: String, val numericCode: Int) {
    COMMON(ColorCodes.WHITE.code, "Common", 0),
    UNCOMMON(ColorCodes.GREEN.code, "Uncommon", 1),
    RARE(ColorCodes.BLUE.code, "Rare", 2),
    EPIC(ColorCodes.DARK_PURPLE.code, "Epic", 3),
    LEGENDARY(ColorCodes.GOLD.code, "Legendary", 4),
    MYTHIC(ColorCodes.LIGHT_PURPLE.code, "Mythic", 5),
    DIVINE(ColorCodes.AQUA.code, "Divine", 6),
    SPECIAL(ColorCodes.RED.code, "Special", 7),
    VERY_SPECIAL(ColorCodes.DARK_RED.code, "Very Special", 8);

    override fun toString(): String = rarityColorCode

    companion object {
        /*
         * Converts a rarity color code (e.g., "§6") to a rarity enum value.
         */
        fun fromRarityColorCode(rarityColorCode: String): Rarity? = values().firstOrNull { it.rarityColorCode == rarityColorCode }

        /*
         * Converts a rarity code number (e.g., 0 for COMMON) to a rarity enum value.
         */
        fun fromNumericCode(numericCode: Int): Rarity? = values().firstOrNull { it.numericCode == numericCode }
    }
}
