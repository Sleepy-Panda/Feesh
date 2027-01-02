package com.github.sleepypanda.feesh.settings.categories

import com.github.sleepypanda.feesh.FeeshMod
import com.github.sleepypanda.feesh.settings.models.AlertableSeaCreatureTypes
import com.github.sleepypanda.feesh.settings.models.HideArchfiendHelmetMessagesItemRarity
import com.github.sleepypanda.feesh.settings.models.RareSeaCreatureTypesAllChat
import com.github.sleepypanda.feesh.settings.models.TrophyRarityTypes
import com.github.sleepypanda.feesh.constants.ModVersionConstants
import com.github.sleepypanda.feesh.constants.RareDropTypes
import com.github.sleepypanda.feesh.utils.enums.ColorCodes.*
import com.github.sleepypanda.feesh.utils.enums.FormattingCodes.*
import com.github.sleepypanda.feesh.features.chat.CompactCatchMessages
import com.github.sleepypanda.feesh.features.chat.PartyChatCommands
import com.github.sleepypanda.feesh.utils.openUriCompat
import com.github.sleepypanda.feesh.utils.getScreenCompat
import com.github.sleepypanda.feesh.utils.setScreenCompat
import com.teamresourceful.resourcefulconfigkt.api.CategoryKt
import com.teamresourceful.resourcefulconfig.api.types.options.TranslatableValue
import net.minecraft.client.gui.screens.options.controls.KeyBindsScreen

enum class HotspotChatSource(val displayName: String) {
    PARTY_CHAT("Party Chat"),
    ALL_CHAT("All Chat");

    override fun toString(): String = displayName
}

object Chat : CategoryKt("Chat") {
    override val description: TranslatableValue
        get() = Literal(
            "Features that share information via party/all chat, or modify the local player's chat."
        )

    init {
        separator {
            this.title = "${AQUA}${BOLD}Sea creatures"
        }
    }

    var shareRareSeaCreatures by boolean(true) {
        this.name = Translated("Share sea creatures to the PARTY chat")
        this.description = Translated("Sends a PARTY chat message when a sea creature is caught by you. Make sure to enable ${YELLOW}Skyblock Settings -> Personal -> Fishing Settings -> Sea Creature Chat")
    }

    var shareSeaCreaturesList by select(
        *AlertableSeaCreatureTypes.values().filter { it.isChatShareEnabledByDefault }.toTypedArray(), // Selected by default
    ) {
        this.name = Translated("Select sea creatures to share to the PARTY chat")
        this.searchTerms = AlertableSeaCreatureTypes.values().map { it.displayName }.toList()
    }

    var shareSeaCreaturesIncludeCocooned by boolean(true) {
        this.name = Translated("Share cocooned sea creature")
        this.description = Translated("Also sends a PARTY chat message when selected sea creatures are cocooned by you.")
    }

    var shareRareSeaCreaturesAllChat by boolean(false) {
        this.name = Translated("Share rare sea creatures location to the ALL chat")
        this.description = Translated("""
${GRAY}Sends an ALL chat message with coordinates when a rare sea creature is caught by you. Can be used if you need help to kill big bosses.
${RED}Please remember that people may not like spamming and may report you if it becomes annoying!
${YELLOW}Make sure to enable ${YELLOW}Skyblock Settings -> Personal -> Fishing Settings -> Sea Creature Chat
""")
    }

    var shareRareSeaCreaturesTypesAllChat by select(RareSeaCreatureTypesAllChat.THUNDER, *RareSeaCreatureTypesAllChat.values()) {
        this.name = Translated("Select sea creatures to share location to the ALL chat")
        this.searchTerms = RareSeaCreatureTypesAllChat.values().map { it.displayName }.toList()
    }

    var messageOnPlayerDeath by boolean(true) {
        this.name = Translated("Send a party chat message when killed by a fishing boss")
        this.description = Translated("Sends a message to the party chat when you are killed by a fishing boss. It enables the alerts for your party members so they can wait for you or laugh at you 😈")
    }

    init {
        separator {
            this.title = "${AQUA}${BOLD}Rare drops"
        }
    }

    var messageOnRareDrops by boolean(true) {
        this.name = Translated("Share rare drops to the PARTY chat")
        this.description = Translated("Sends a PARTY chat message when a rare item has dropped. ${YELLOW}Does not trigger if item got DELETED by the High Class Archfiend Helmet.")
    }

    var messageOnRareDropsDeleted by boolean(true) {
        this.name = Translated("Share deleted rare drops to the PARTY chat")
        this.description = Translated("Sends a PARTY chat message when your rare drop is DELETED by the High Class Archfiend Helmet.")
        this.searchTerms = listOf(ModVersionConstants.VERSION_1_21_0)
    }

    var messageOnRareDropTypes by select(RareDropTypes.ALL, *RareDropTypes.values()) {
        this.name = Translated("Select rare drops to share to the PARTY chat")
        this.description = Translated("ALL is equivalent of selecting all items in the list below - you can select it once, to enable all existing and future items in the list.")
        this.searchTerms = RareDropTypes.values().map { it.displayName }.toList()
    }

    var includeDropNumberIntoDropMessage by boolean(true) {
        this.name = Translated("Include drop number")
        this.description = Translated("Send the gained/deleted drop's number for the current session in the party chat message.")
    }

    var includeMagicFindIntoRareDropMessage by boolean(true) {
        this.name = Translated("Include Magic Find")
        this.description = Translated("Send the drop's ✯ Magic Find value as part of the party chat message.")
    }

    init {
        separator {
            this.title = "${AQUA}${BOLD}Compact catch messages"
        }
    }

    var compactSeaCreaturesMessages by boolean(false) {
        this.name = Translated("Compact sea creature catch messages")
        this.description = Translated("Shortens double hook message and catch message that says what sea creature you caught. So, instead of 'It's a Double Hook! Woot Woot! What is this creature!?' you will see 'DOUBLE HOOK! A Yeti has spawned!' in your chat.")
    }

    var compactSeaCreaturesMessagesUseGradientColors by boolean(false) {
        this.name = Translated("Gradient for sea creature rarity")
        this.description = Translated("Colors the sea creature name in your custom message with a gradient instead of the default solid color.")
        this.searchTerms = listOf(ModVersionConstants.VERSION_1_11_0)
    }

    var compactDoubleHookMessageTemplate by strings(CompactCatchMessages.DEFAULT_DOUBLE_HOOK_TEMPLATE) {
        this.name = Translated("Double hook message template")
        this.description = Translated("${GRAY}Custom text prefix shown before catch message when you get a double hook. Leave empty to use default.")
    }

    var compactCatchMessageTemplate by strings(CompactCatchMessages.DEFAULT_CATCH_TEMPLATE) {
        this.name = Translated("Sea creature catch message template")
        this.description = Translated("${GRAY}Custom text for the sea creature catch message. Leave empty to use default. Placeholders: ${WHITE}{article}${GRAY} - a/an (lowercase); ${WHITE}{Article}${GRAY} - A/An (capitalized); ${WHITE}{sc}${GRAY} - sea creature name (always has rarity color).")
    }

    init {
        button {
            title = "Colors & formatting guide"
            description = "For using custom text templates above, please explore the guide explaining color codes and formatting codes."
            text = "Click to open"
            onClick {
                openUriCompat("https://github.com/Sleepy-Panda/Feesh/blob/develop/docs/Colors%20and%20formatting%20guide.md")
            }
        }

        button {
            title = "Send test sea creature catch message"
            description = "Sends a sample compact catch message to your chat using your current settings, so you can preview it."
            text = "Click to send"
            onClick {
                CompactCatchMessages.sendTestChatMessage()
            }
        }
    }
  
    init {
        separator {
            this.title = "${AQUA}${BOLD}Party commands"
        }
    }

    var enablePartyCommands by boolean(true) {
        this.name = Translated("Enable party commands")
        this.description = Translated("Lets your party explore data from your enabled trackers. Commands guide: ${AQUA}/${PartyChatCommands.HELP_COMMAND_NAME}")
        this.searchTerms = listOf(ModVersionConstants.VERSION_1_16_0)
    }

    init {
        separator {
            this.title = "${AQUA}${BOLD}Hotspots"
        }
    }

    var messageOnHotspotFound by boolean(true) {
        this.name = Translated("Offer sharing nearby found hotspots on click")
        this.description = Translated("Shows clickable chat message that offers sharing Hotspot location and its perk to ALL chat or PARTY chat. You need to be close to the hotspot in order to trigger it.")
    }

    init {
        button {
            title = "Share hotspot button"
            description = "Set a keybind in Minecraft's Controls menu to share the nearest Hotspot to PARTY chat or ALL chat on button pressed. You need to be close to the hotspot when pressing the button."
            text = "Click to open"
            onClick {
                val mc = FeeshMod.mc
                mc.schedule {
                    val currentScreen = mc.getScreenCompat() ?: return@schedule
                    mc.setScreenCompat(KeyBindsScreen(currentScreen, mc.options))
                }
            }
        }
    }

    var autoMessageOnHotspotFound by boolean(false) {
        this.name = Translated("Autoshare the found hotspots")
        this.description = Translated("Sends a chat message with Hotspot location and its perk to the selected chat. You need to be close to the hotspot in order to trigger it.")
    }

    var autoMessageOnHotspotFoundSource by enum(HotspotChatSource.PARTY_CHAT) {
        this.name = Translated("Autoshare to")
        this.description = Translated("Source chat type to autoshare the found hotspots (if autosharing enabled).")
    }

    init {
        separator {
            this.title = "${AQUA}${BOLD}Trophy"
        }
    }

    var shareTrophyFrogDiscovered by boolean(true) {
        this.name = Translated("Share Trophy Frog discovery to the PARTY chat")
        this.description = Translated("Sends a PARTY chat message when you discovered a new Trophy Frog.")
    }

    var shareTrophyFishDiscovered by boolean(true) {
        this.name = Translated("Share Trophy Fish discovery to the PARTY chat")
        this.description = Translated("Sends a PARTY chat message when you discovered a new Trophy Fish.")
    }

    var hideTrophyFrogCatches by boolean(false) {
        this.name = Translated("Hide Trophy Frog catch messages")
        this.description = Translated("Hides Trophy Frog catch messages from chat for the selected rarities. You will still see chat messages for newly discovered frogs!")
        this.searchTerms = listOf(ModVersionConstants.VERSION_1_13_0)
    }

    var hideTrophyFishCatches by boolean(false) {
        this.name = Translated("Hide Trophy Fish catch messages")
        this.description = Translated("Hides Trophy Fish catch messages from chat for the selected rarities. You will still see chat messages for newly discovered fish!")
        this.searchTerms = listOf(ModVersionConstants.VERSION_1_13_0)
    }

    var hideTrophyCatchRarities by select(TrophyRarityTypes.BRONZE, TrophyRarityTypes.SILVER) {
        this.name = Translated("Trophy rarities to hide")
        this.description = Translated("Catch messages for these rarities are hidden when hide option(s) above is enabled.")
        this.searchTerms = TrophyRarityTypes.values().map { it.displayName }.toList() + ModVersionConstants.VERSION_1_13_0
    }

    init {
        separator {
            this.title = "${AQUA}${BOLD}Chat cleanup"
        }
    }

    var hideLootshareMessages by boolean(false) {
        this.name = Translated("Hide lootshare messages")
        this.description = Translated("Hides LOOT SHARE chat messages (always).")
        this.searchTerms = listOf(ModVersionConstants.VERSION_1_22_0)
    }

    var hideLootshareMessagesInFrozenBlaze by boolean(false) {
        this.name = Translated("Hide lootshare messages when in Frozen Blaze armor")
        this.description = Translated("Hides LOOT SHARE chat messages while wearing Frozen Blaze armor.")
        this.searchTerms = listOf(ModVersionConstants.VERSION_1_13_0)
    }

    var hideArchfiendHelmetMessages by boolean(false) {
        this.name = Translated("Hide High Class Archfiend Helmet messages")
        this.description = Translated("Hides DOUBLED/DELETED chat messages for items matching the conditions below.")
        this.searchTerms = listOf(ModVersionConstants.VERSION_1_22_0)
    }

    var hideAllArchfiendHelmetMessages by boolean(false) {
        this.name = Translated("Hide all messages")
        this.description = Translated("Hides every DOUBLED/DELETED chat message. Exceptions still apply.")
        this.searchTerms = listOf("High Class Archfiend Helmet", ModVersionConstants.VERSION_1_22_0)
    }

    var hideArchfiendHelmetMessagesRarities by select(
        HideArchfiendHelmetMessagesItemRarity.COMMON,
        HideArchfiendHelmetMessagesItemRarity.UNCOMMON,
    ) {
        this.name = Translated("Hide messages for item rarities")
        this.description = Translated("Hides DOUBLED/DELETED messages for items with the selected rarities.")
        this.searchTerms = HideArchfiendHelmetMessagesItemRarity.entries.map { it.displayName } + "High Class Archfiend Helmet" + ModVersionConstants.VERSION_1_22_0
    }

    var hideArchfiendHelmetMessagesItems by strings("") {
        this.name = Translated("Hide messages for item names")
        this.description = Translated("Comma-separated partial item names to hide regardless of rarity. Case-insensitive. Example: Enchanted Ice,White Gift.")
        this.searchTerms = listOf("High Class Archfiend Helmet", ModVersionConstants.VERSION_1_22_0)
    }

    var hideArchfiendHelmetMessagesExceptions by strings("Dye,Enchanted Book") {
        this.name = Translated("Hide messages exceptions")
        this.description = Translated("Comma-separated partial item names to keep their DOUBLED/DELETED messages visible even when their rarity or name matches the rules above. Case-insensitive. Example: Dye,Enchanted Book")
        this.searchTerms = listOf("High Class Archfiend Helmet", ModVersionConstants.VERSION_1_22_0)
    }
}
