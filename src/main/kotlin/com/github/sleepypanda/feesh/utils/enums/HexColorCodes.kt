package com.github.sleepypanda.feesh.utils.enums

// For gradients creation
// https://icolorpalette.com/color/

enum class HexColorCodes(val code: String, val rgbColorCode: Int, val argbColorCode: Long, val gradientColorCodes: IntArray) {
    COMMON(Rarity.COMMON.rarityColorCode, 0xFFFFFF, 0xFFFFFFFF, intArrayOf(0xFFFFFF, 0xFFF8C8, 0xFFD4E6, 0xD0EBFF)),
    UNCOMMON(Rarity.UNCOMMON.rarityColorCode, 0x54FC54, 0xFF54FC54, intArrayOf(0x54FC54, 0xa8fc54, 0x3ab03a)),
    RARE(Rarity.RARE.rarityColorCode, 0x449AFC, 0xFF449AFC, intArrayOf(0x449AFC, 0x3FE4B9, 0x6DBBEA)),
    EPIC(Rarity.EPIC.rarityColorCode, 0xA234EB, 0xFFA234EB, intArrayOf(0xA234EB, 0xE68CAF, 0x873285)),
    LEGENDARY(Rarity.LEGENDARY.rarityColorCode, 0xFC8F00, 0xFFFC8F00, intArrayOf(0xFC8F00, 0xFFB137, 0xFCCD18)),
    MYTHIC(Rarity.MYTHIC.rarityColorCode, 0xFC54FC, 0xFFFC54FC, intArrayOf(0xFC54FC, 0xFBAE52, 0xEB7195)),
    DIVINE(Rarity.DIVINE.rarityColorCode, 0x54FCFC, 0xFF54FCFC, intArrayOf(0x54FCFC, 0x46C0FC, 0x54FCFC)), // Not used so no good gradient
    SPECIAL(Rarity.SPECIAL.rarityColorCode, 0xFC5454, 0xFFFC5454, intArrayOf(0xFC5454, 0xB20303, 0xFC5454)),
    VERY_SPECIAL(Rarity.VERY_SPECIAL.rarityColorCode, 0xD13228, 0xFFD13228, intArrayOf(0xD13228, 0xD13228, 0xD13228));

    companion object {
        fun getHexColorForRarity(rarityColorCode: String): HexColorCodes? =
            values().firstOrNull { it.code == rarityColorCode }

        fun getHexColorCodeForFormattingCode(formattingColorCode: String): Long? = when (formattingColorCode) {
            ColorCodes.BLACK.code -> 0xFF000000
            ColorCodes.DARK_BLUE.code -> 0xFF0000AA
            ColorCodes.DARK_GREEN.code -> 0xFF00AA00
            ColorCodes.DARK_AQUA.code -> 0xFF00AAAA
            ColorCodes.DARK_RED.code -> VERY_SPECIAL.argbColorCode
            ColorCodes.DARK_PURPLE.code -> EPIC.argbColorCode
            ColorCodes.GOLD.code -> LEGENDARY.argbColorCode
            ColorCodes.GRAY.code -> 0xFFAAAAAA
            ColorCodes.DARK_GRAY.code -> 0xFF555555
            ColorCodes.BLUE.code -> RARE.argbColorCode
            ColorCodes.GREEN.code -> UNCOMMON.argbColorCode
            ColorCodes.AQUA.code -> DIVINE.argbColorCode
            ColorCodes.RED.code -> SPECIAL.argbColorCode
            ColorCodes.LIGHT_PURPLE.code -> MYTHIC.argbColorCode
            ColorCodes.YELLOW.code -> 0xFFFFFF55
            ColorCodes.WHITE.code -> COMMON.argbColorCode
            else -> null
        }
    }
}
