package com.github.sleepypanda.feesh.constants

import com.github.sleepypanda.feesh.utils.enums.ColorCodes.*
import com.github.sleepypanda.feesh.utils.enums.Rarity.*
import com.github.sleepypanda.feesh.utils.enums.FormattingCodes.*

// Enum used to list selectable items in Alerts/Chat settings
// This should be aligned with rareDrops.itemName and with itemName published from RareDropsPublisher
enum class RareDropTypes(val displayName: String) {
    ALL("ALL"), // Equivalent of selecting all items in the list below

    LUCKY_CLOVER_CORE("Lucky Clover Core"),
    DEEP_SEA_ORB("Deep Sea Orb"),
    RADIOACTIVE_VIAL("Radioactive Vial"),
    MAGMA_CORE("Magma Core"),
    TIKI_MASK("Tiki Mask"),
    TITANOBOA_SHED("Titanoboa Shed"),
    SNAKE_EYES("Snake Eyes"),
    OCTOPUS_TENDRIL("Octopus Tendril"),
    TROUBLED_BUBBLE("Troubled Bubble"),
    SCUTTLER_SHELL("Scuttler Shell"),
    BURNT_TEXTS("Burnt Texts"),
    FLASH_1("Flash 1"),
    MAGMARIZER_6("Pyroclasm 6"),
    PISCARY_6("Piscary 6"),
    VIBRANT_CORAL("Vibrant Coral"),
    TRUE_ICE("True Ice"),
    PRINCES_CROWN_JEWEL("Prince's Crown Jewel"),
    DISTANT_ECHO("Distant Echo"),
    REINFORCED_NETTING("Reinforced Netting"),
    WATER_HYACINTH("Water Hyacinth"),
    SEVERED_PINCER("Severed Pincer"),
    CHAIN_OF_THE_END_TIMES("Chain of the End Times"),
    BRIMSTONE_HANDLE("Brimstone Handle"),
    MOUND_OF_SEAGRASS("Mound of Seagrass"),
    ISOPOD_HUSK("Isopod Husk"),

    BABY_YETI_COMMON("Baby Yeti (Common)"),
    MEGALODON_COMMON("Megalodon (Common)"),
    //MEGALODON_LEGENDARY("Megalodon (Legendary)"),
    //MEGALODON_EPIC("Megalodon (Epic)"),
    FLYING_FISH_COMMON("Flying Fish (Common)"),
    //FLYING_FISH_LEGENDARY("Flying Fish (Legendary)"),
    //SQUID_LEGENDARY("Squid (Legendary)"),
    //SQUID_EPIC("Squid (Epic)"),
    //SQUID_RARE("Squid (Rare)"),
    //SQUID_UNCOMMON("Squid (Uncommon)"),
    SQUID_COMMON("Squid (Common)"),

    PHOENIX("Phoenix"),
    CARMINE_DYE("Carmine Dye"),
    AQUAMARINE_DYE("Aquamarine Dye"),
    ICEBERG_DYE("Iceberg Dye"),
    MIDNIGHT_DYE("Midnight Dye"),
    TREASURE_DYE("Treasure Dye"),
    PERIWINKLE_DYE("Periwinkle Dye"),
    BONE_DYE("Bone Dye");

    override fun toString(): String = displayName // Show display name in UI, but internally it uses name
}

class RareDrops {
    companion object {
        data class RareDropInfo(
            val id: String, 
            val itemName: String, 
            val rarityColorCode: String, 
            val npcPrice: Int?, 
            val isExtremelyRare: Boolean, 
            val defaultSoundFileName: String,
            val alternateNames: List<String> = listOf()
        ) {
            val displayName: String get() = rarityColorCode + itemName
            val boldDisplayName: String get() = rarityColorCode + BOLD + itemName
        }

        val rareDrops = listOf(
            RareDropInfo(
                id = "PET_ITEM_LUCKY_CLOVER_DROP",
                itemName = RareDropTypes.LUCKY_CLOVER_CORE.displayName,
                rarityColorCode = EPIC.rarityColorCode,
                npcPrice = 50_000,
                isExtremelyRare = false,
                defaultSoundFileName = Sounds.FEESH_OH_MY_GOD
            ),
            RareDropInfo(
                id = "DEEP_SEA_ORB",
                itemName = RareDropTypes.DEEP_SEA_ORB.displayName,
                rarityColorCode = EPIC.rarityColorCode,
                npcPrice = 1,
                isExtremelyRare = false,
                defaultSoundFileName = Sounds.FEESH_OH_MY_GOD
            ),
            RareDropInfo(
                id = "RADIOACTIVE_VIAL",
                itemName = RareDropTypes.RADIOACTIVE_VIAL.displayName,
                rarityColorCode = MYTHIC.rarityColorCode,
                npcPrice = 5_000_000,
                isExtremelyRare = true,
                defaultSoundFileName = Sounds.FEESH_MINECRAFT_CHALLENGE_COMPLETED
            ),
            RareDropInfo(
                id = "MAGMA_CORE",
                itemName = RareDropTypes.MAGMA_CORE.displayName,
                rarityColorCode = RARE.rarityColorCode,
                npcPrice = 200_000,
                isExtremelyRare = false,
                defaultSoundFileName = Sounds.FEESH_OH_MY_GOD
            ),
            RareDropInfo(
                id = "TIKI_MASK",
                itemName = RareDropTypes.TIKI_MASK.displayName,
                rarityColorCode = LEGENDARY.rarityColorCode,
                npcPrice = 1_000_000,
                isExtremelyRare = true,
                defaultSoundFileName = Sounds.FEESH_MINECRAFT_CHALLENGE_COMPLETED
            ),
            RareDropInfo(
                id = "TITANOBOA_SHED",
                itemName = RareDropTypes.TITANOBOA_SHED.displayName,
                rarityColorCode = LEGENDARY.rarityColorCode,
                npcPrice = 500_000,
                isExtremelyRare = true,
                defaultSoundFileName = Sounds.FEESH_MINECRAFT_CHALLENGE_COMPLETED
            ),
            RareDropInfo(
                id = "SNAKE_EYES",
                itemName = RareDropTypes.SNAKE_EYES.displayName,
                rarityColorCode = LEGENDARY.rarityColorCode,
                npcPrice = 1_000_000,
                isExtremelyRare = true,
                defaultSoundFileName = Sounds.FEESH_MINECRAFT_CHALLENGE_COMPLETED
            ),
            RareDropInfo(
                id = "OCTOPUS_TENDRIL",
                itemName = RareDropTypes.OCTOPUS_TENDRIL.displayName,
                rarityColorCode = LEGENDARY.rarityColorCode,
                npcPrice = 1_000_000,
                isExtremelyRare = false,
                defaultSoundFileName = Sounds.FEESH_OH_MY_GOD
            ),
            RareDropInfo(
                id = "TROUBLED_BUBBLE",
                itemName = RareDropTypes.TROUBLED_BUBBLE.displayName,
                rarityColorCode = LEGENDARY.rarityColorCode,
                npcPrice = 1_000_000,
                isExtremelyRare = false,
                defaultSoundFileName = Sounds.FEESH_OH_MY_GOD
            ),
            RareDropInfo(
                id = "SCUTTLER_SHELL",
                itemName = RareDropTypes.SCUTTLER_SHELL.displayName,
                rarityColorCode = MYTHIC.rarityColorCode,
                npcPrice = 1_000_000,
                isExtremelyRare = false,
                defaultSoundFileName = Sounds.FEESH_OH_MY_GOD
            ),
            RareDropInfo(
                id = "BURNT_TEXTS",
                itemName = RareDropTypes.BURNT_TEXTS.displayName,
                rarityColorCode = LEGENDARY.rarityColorCode,
                npcPrice = 1_000_000,
                isExtremelyRare = true,
                defaultSoundFileName = Sounds.FEESH_OH_MY_GOD
            ),
            RareDropInfo(
                id = "ENCHANTMENT_ULTIMATE_FLASH_1",
                itemName = RareDropTypes.FLASH_1.displayName,
                rarityColorCode = MYTHIC.rarityColorCode,
                npcPrice = 0,
                isExtremelyRare = false,
                defaultSoundFileName = Sounds.FEESH_OH_MY_GOD,
                alternateNames = listOf("Flash I")
            ),
            RareDropInfo(
                id = "ENCHANTMENT_MAGMARIZER_6",
                itemName = RareDropTypes.MAGMARIZER_6.displayName,
                rarityColorCode = RARE.rarityColorCode,
                npcPrice = 0,
                isExtremelyRare = false,
                defaultSoundFileName = Sounds.FEESH_OH_MY_GOD,
                alternateNames = listOf("Pyroclasm VI")
            ),
            RareDropInfo(
                id = "ENCHANTMENT_PISCARY_6",
                itemName = RareDropTypes.PISCARY_6.displayName,
                rarityColorCode = RARE.rarityColorCode,
                npcPrice = 0,
                isExtremelyRare = false,
                defaultSoundFileName = Sounds.FEESH_OH_MY_GOD,
                alternateNames = listOf("Piscary VI")
            ),
            RareDropInfo(
                id = "VIBRANT_CORAL",
                itemName = RareDropTypes.VIBRANT_CORAL.displayName,
                rarityColorCode = LEGENDARY.rarityColorCode,
                npcPrice = 1_000_000,
                isExtremelyRare = false,
                defaultSoundFileName = Sounds.FEESH_OH_MY_GOD
            ),
            RareDropInfo(
                id = "HILT_OF_TRUE_ICE",
                itemName = RareDropTypes.TRUE_ICE.displayName,
                rarityColorCode = LEGENDARY.rarityColorCode,
                npcPrice = null,
                isExtremelyRare = false,
                defaultSoundFileName = Sounds.FEESH_OH_MY_GOD
            ),
            RareDropInfo(
                id = "WATER_HYACINTH",
                itemName = RareDropTypes.WATER_HYACINTH.displayName,
                rarityColorCode = LEGENDARY.rarityColorCode,
                npcPrice = 1_000_000,
                isExtremelyRare = false,
                defaultSoundFileName = Sounds.FEESH_OH_MY_GOD
            ),
            RareDropInfo(
                id = "DISTANT_ECHO",
                itemName = RareDropTypes.DISTANT_ECHO.displayName,
                rarityColorCode = LEGENDARY.rarityColorCode,
                npcPrice = 1_000_000,
                isExtremelyRare = false,
                defaultSoundFileName = Sounds.FEESH_OH_MY_GOD
            ),
            RareDropInfo(
                id = "REINFORCED_NETTING",
                itemName = RareDropTypes.REINFORCED_NETTING.displayName,
                rarityColorCode = LEGENDARY.rarityColorCode,
                npcPrice = 1_000_000, // ?
                isExtremelyRare = false,
                defaultSoundFileName = Sounds.FEESH_OH_MY_GOD
            ),
            RareDropInfo(
                id = "SEVERED_PINCER",
                itemName = RareDropTypes.SEVERED_PINCER.displayName,
                rarityColorCode = LEGENDARY.rarityColorCode,
                npcPrice = 1_000_000,
                isExtremelyRare = false,
                defaultSoundFileName = Sounds.FEESH_OH_MY_GOD
            ),
            RareDropInfo(
                id = "CHAIN_END_TIMES",
                itemName = RareDropTypes.CHAIN_OF_THE_END_TIMES.displayName,
                rarityColorCode = LEGENDARY.rarityColorCode,
                npcPrice = 1_000_000,
                isExtremelyRare = false,
                defaultSoundFileName = Sounds.FEESH_OH_MY_GOD
            ),
            RareDropInfo(
                id = "BRIMSTONE_HANDLE",
                itemName = RareDropTypes.BRIMSTONE_HANDLE.displayName,
                rarityColorCode = EPIC.rarityColorCode,
                npcPrice = 25_000,
                isExtremelyRare = false,
                defaultSoundFileName = Sounds.FEESH_OH_MY_GOD
            ),
            RareDropInfo(
                id = "MOUND_OF_SEAGRASS",
                itemName = RareDropTypes.MOUND_OF_SEAGRASS.displayName,
                rarityColorCode = EPIC.rarityColorCode,
                npcPrice = null,
                isExtremelyRare = false,
                defaultSoundFileName = Sounds.FEESH_OH_MY_GOD
            ),
            RareDropInfo(
                id = "ISOPOD_HUSK",
                itemName = RareDropTypes.ISOPOD_HUSK.displayName,
                rarityColorCode = EPIC.rarityColorCode,
                npcPrice = 250_000,
                isExtremelyRare = false,
                defaultSoundFileName = Sounds.FEESH_OH_MY_GOD
            ),
            RareDropInfo(
                id = "PRINCE_CROWN_JEWEL",
                itemName = RareDropTypes.PRINCES_CROWN_JEWEL.displayName,
                rarityColorCode = LEGENDARY.rarityColorCode,
                npcPrice = 1_000_000,
                isExtremelyRare = true,
                defaultSoundFileName = Sounds.FEESH_MINECRAFT_CHALLENGE_COMPLETED
            ),
            RareDropInfo(
                id = "BABY_YETI;0",
                itemName = RareDropTypes.BABY_YETI_COMMON.displayName,
                rarityColorCode = COMMON.rarityColorCode,
                npcPrice = 1_000_000,
                isExtremelyRare = false,
                defaultSoundFileName = Sounds.FEESH_GOOFY_LAUGH
            ),
            //RareDropInfo(
            //    id = "FLYING_FISH;4",
            //    itemName = RareDropTypes.FLYING_FISH_LEGENDARY.displayName,
            //    rarityColorCode = LEGENDARY.rarityColorCode,
            //    npcPrice = 250_000,
            //    isExtremelyRare = false,
            //    defaultSoundFileName = Sounds.FEESH_WOW
            //),
            //RareDropInfo(
            //    id = "MEGALODON;4",
            //    itemName = RareDropTypes.MEGALODON_LEGENDARY.displayName,
            //    rarityColorCode = LEGENDARY.rarityColorCode,
            //    npcPrice = 2_500_000,
            //    isExtremelyRare = false,
            //    defaultSoundFileName = Sounds.FEESH_WOW
            //),
            RareDropInfo(
                id = "FLYING_FISH;0",
                itemName = RareDropTypes.FLYING_FISH_COMMON.displayName,
                rarityColorCode = COMMON.rarityColorCode,
                npcPrice = 1_000, // ???
                isExtremelyRare = false,
                defaultSoundFileName = Sounds.FEESH_WOW
            ),
            RareDropInfo(
                id = "MEGALODON;0",
                itemName = RareDropTypes.MEGALODON_COMMON.displayName,
                rarityColorCode = COMMON.rarityColorCode,
                npcPrice = 500_000, // ???
                isExtremelyRare = false,
                defaultSoundFileName = Sounds.FEESH_WOW
            ),
            //RareDropInfo(
            //    id = "MEGALODON;3",
            //    itemName = RareDropTypes.MEGALODON_EPIC.displayName,
            //    rarityColorCode = EPIC.rarityColorCode,
            //    npcPrice = 500_000,
            //    isExtremelyRare = false,
            //    defaultSoundFileName = Sounds.FEESH_AUGH
            //),
            //RareDropInfo(
            //    id = "SQUID;4",
            //    itemName = RareDropTypes.SQUID_LEGENDARY.displayName,
            //    rarityColorCode = LEGENDARY.rarityColorCode,
            //    npcPrice = 500_000,
            //    isExtremelyRare = false,
            //    defaultSoundFileName = Sounds.FEESH_WOW
            //),
            //RareDropInfo(
            //    id = "SQUID;3",
            //    itemName = RareDropTypes.SQUID_EPIC.displayName,
            //    rarityColorCode = EPIC.rarityColorCode,
            //    npcPrice = 200_000,
            //    isExtremelyRare = false,
            //    defaultSoundFileName = Sounds.FEESH_AUGH
            //),
            //RareDropInfo(
            //    id = "SQUID;2",
            //    itemName = RareDropTypes.SQUID_RARE.displayName,
            //    rarityColorCode = RARE.rarityColorCode,
            //    npcPrice = 100_000,
            //    isExtremelyRare = false,
            //    defaultSoundFileName = Sounds.FEESH_GOOFY_LAUGH
            //),
            //RareDropInfo(
            //    id = "SQUID;1",
            //    itemName = RareDropTypes.SQUID_UNCOMMON.displayName,
            //    rarityColorCode = UNCOMMON.rarityColorCode,
            //    npcPrice = 500,
            //    isExtremelyRare = false,
            //    defaultSoundFileName = Sounds.FEESH_GOOFY_LAUGH
            //),
            RareDropInfo(
                id = "SQUID;0",
                itemName = RareDropTypes.SQUID_COMMON.displayName,
                rarityColorCode = COMMON.rarityColorCode,
                npcPrice = 100,
                isExtremelyRare = false,
                defaultSoundFileName = Sounds.FEESH_WOW
            ),
            RareDropInfo(
                id = "PHOENIX;?",
                itemName = RareDropTypes.PHOENIX.displayName,
                rarityColorCode = SPECIAL.rarityColorCode,
                npcPrice = null,
                isExtremelyRare = true,
                defaultSoundFileName = Sounds.FEESH_MINECRAFT_CHALLENGE_COMPLETED
            ),
            RareDropInfo(
                id = "DYE_CARMINE",
                itemName = RareDropTypes.CARMINE_DYE.displayName,
                rarityColorCode = DARK_RED.code,
                npcPrice = null,
                isExtremelyRare = true,
                defaultSoundFileName = Sounds.FEESH_GIGA_CHAD
            ),
            RareDropInfo(
                id = "DYE_MIDNIGHT",
                itemName = RareDropTypes.MIDNIGHT_DYE.displayName,
                rarityColorCode = DARK_PURPLE.code,
                npcPrice = null,
                isExtremelyRare = true,
                defaultSoundFileName = Sounds.FEESH_GIGA_CHAD
            ),
            RareDropInfo(
                id = "DYE_AQUAMARINE",
                itemName = RareDropTypes.AQUAMARINE_DYE.displayName,
                rarityColorCode = AQUA.code,
                npcPrice = null,
                isExtremelyRare = true,
                defaultSoundFileName = Sounds.FEESH_GIGA_CHAD
            ),
            RareDropInfo(
                id = "DYE_ICEBERG",
                itemName = RareDropTypes.ICEBERG_DYE.displayName,
                rarityColorCode = DARK_AQUA.code,
                npcPrice = null,
                isExtremelyRare = true,
                defaultSoundFileName = Sounds.FEESH_GIGA_CHAD
            ),
            RareDropInfo(
                id = "DYE_TREASURE",
                itemName = RareDropTypes.TREASURE_DYE.displayName,
                rarityColorCode = GOLD.code,
                npcPrice = null,
                isExtremelyRare = true,
                defaultSoundFileName = Sounds.FEESH_GIGA_CHAD
            ),
            RareDropInfo(
                id = "DYE_PERIWINKLE",
                itemName = RareDropTypes.PERIWINKLE_DYE.displayName,
                rarityColorCode = DARK_AQUA.code,
                npcPrice = null,
                isExtremelyRare = true,
                defaultSoundFileName = Sounds.FEESH_GIGA_CHAD
            ),
            RareDropInfo(
                id = "DYE_BONE",
                itemName = RareDropTypes.BONE_DYE.displayName,
                rarityColorCode = WHITE.code,
                npcPrice = null,
                isExtremelyRare = true,
                defaultSoundFileName = Sounds.FEESH_GIGA_CHAD
            ),
        )
    }
}