package com.github.sleepypanda.feesh.events.publishers

import com.github.sleepypanda.feesh.events.EventBus
import com.github.sleepypanda.feesh.events.models.ChatEvent
import com.github.sleepypanda.feesh.events.models.RareDropEvent
import com.github.sleepypanda.feesh.events.models.RareDropGamblingOutcome
import com.github.sleepypanda.feesh.events.models.WorldChangedEvent
import com.github.sleepypanda.feesh.utils.WorldUtils
import com.github.sleepypanda.feesh.utils.PlayerUtils
import com.github.sleepypanda.feesh.utils.enums.ColorCodes.*
import com.github.sleepypanda.feesh.utils.ChatUtils.removeFormatting
import com.github.sleepypanda.feesh.utils.CommonUtils

object RareDropsPublisher {
    // §6§lRARE DROP! §dRadioactive Vial §b(§b+178 Magic Find§b)
    val RARE_DROP_PATTERN = Regex("^§6§lRARE DROP! (?<item>.+?)( §b\\(§b\\+(?<mf>\\d+). Magic Find§b\\))?$")

    // §6§lRARE DROP! §fEnchanted Book (Caster VI§f) §b(§b+162 Magic Find§b)
    // §6§lRARE DROP! §fEnchanted Book (§d§lFlash 1§f) §b(§b+162 Magic Find§b)
    val RARE_DROP_BOOK_PATTERN = Regex("^§6§lRARE DROP! §fEnchanted Book \\((?<bookName>.+?)§f\\)( §b\\(§b\\+(?<mf>\\d+). Magic Find§b\\))?$")

    // §6§lPET DROP! §6§lLEGENDARY §6Baby Yeti (SH format)
    // §6§lPET DROP! §6Baby Yeti
    val PET_DROP_PATTERN = Regex("^§6§lPET DROP! (?<shRarity>(§6§lLEGENDARY |§5§lEPIC |§9§lRARE |§a§lUNCOMMON |§f§lCOMMON ))?+(?<pet>(.+))$")

    // WOW! [MVP+] MoonTheSadFisher found an Aquamarine Dye #95!
    // WOW! [MVP+] MoonTheSadFisher found a Treasure Dye!
    // §d§lWOW! §b[MVP§r§c+§r§b] §bMoonTheSadFisher§f §6found an §bAquamarine Dye §8#95§6!
    val DYE_DROP_PATTERN = Regex("^§d§lWOW! (?<playerAndRank>.+?) §6found (a|an) (?<dyeName>.+?)( §8#\\d+)?§6!.*$")

    // TODO: I don't have example of the formatted message yet, so matching against the unformatted one.
    // SUPER WOW! [MVP+] MoonTheSadFisher lootshared an Iceberg Dye!
    val DYE_LOOTSHARE_PATTERN = Regex("^SUPER WOW! (?<playerAndRank>.+?) lootshared( (a|an))? (?<dyeName>.+?)( #\\d+)?!$")

    // Magic Find for dyes is sent as a separate chat message after the dye message:
    // An unbelievable 1/100k (0.001%) chance! (+137✯ Magic Find) - text can vary
    val DYE_MAGIC_FIND_PATTERN = Regex("chance!.*\\+(?<mf>\\d+). Magic Find")

    // Get color codes between the article and the dye name in the formatted message.
    val DYE_LOOTSHARE_FORMATTING_PATTERN = Regex("lootshared( (a|an))? (?<formatting>(§.)+)")

    // Wow! [MVP+] MoonTheSadFisher found a Phoenix pet!
    // §eWow! §b[MVP§r§c+§r§b] §bMoonTheSadFisher§f §efound a §cPhoenix §epet!
    val PHOENIX_PET_DROP_PATTERN = Regex("^§eWow! (?<playerAndRank>.+?) §efound a §cPhoenix §epet!.*")

    // High Class Archfiend Helmet:
    // WOMP WOMP! You just DELETED a Isopod Husk!
    val DROP_DELETED_PATTERN = Regex("^WOMP WOMP! You just DELETED (a |an )?(?<item>.+)!$")

    // JACKPOT! You just DOUBLED a [Lvl 1] Flying Fish!
    // JACKPOT! You just DOUBLED a Enchanted Mangrove Log!
    val DROP_DOUBLED_PATTERN = Regex("^JACKPOT! You just DOUBLED (a |an )?(?<item>.+)!$")

    // §6⛃ §6§lGREAT CATCH! §fYou caught a §7[Lvl 1] §9Squid§f!
    // §d⛃ §d§lOUTSTANDING CATCH! §fYou caught a §7[Lvl 1] §6Squid§f!
    // SH format with pet rarity:
    // §6⛃ §r§6§lGREAT CATCH! §r§fYou caught a §r§7[Lvl 1] §f§lCOMMON §fSquid§r§f!
    // §6⛃ §r§6§lGREAT CATCH! §r§fYou caught a §r§7[Lvl 1] §a§lUNCOMMON §aSquid§r§f!
    // §d⛃ §r§d§lOUTSTANDING CATCH! §r§fYou caught a §r§7[Lvl 1] §6§lLEGENDARY §6Squid§r§f!
    val PET_CATCH_PATTERN = Regex("^(§6. (§r)?§6§lGREAT CATCH!|§d. (§r)?§d§lOUTSTANDING CATCH!) (§r)?§fYou caught a (§r)?(§r)?§7\\[Lvl 1] (?<shRarity>(§6§lLEGENDARY |§5§lEPIC |§9§lRARE |§a§lUNCOMMON |§f§lCOMMON ))?+(?<pet>.+?)§f!$")

    private data class PendingDyeDrop(val itemName: String, val itemDisplayName: String, val timestamp: Long)

    private data class PendingRareDrop(val itemName: String, val itemDisplayName: String, val magicFind: Int?)

    private var pendingDyeDrop: PendingDyeDrop? = null
    private var pendingRareDrop: PendingRareDrop? = null

    fun init() {
        EventBus.subscribe(ChatEvent::class, ::onChat)
        EventBus.subscribe(WorldChangedEvent::class, ::onWorldChanged)
    }

    private fun onWorldChanged(event: WorldChangedEvent) {
        pendingDyeDrop = null
        pendingRareDrop = null
    }

    private fun onChat(event: ChatEvent) {
        if (!WorldUtils.isInSkyblock()) return
        
        CommonUtils.runWithCatching("Failed to handle Rare Drop chat event in publisher.") {
            val playerName = PlayerUtils.getUnformattedName()
            if (playerName.isNullOrEmpty()) return@onChat

            // Dye's Magic Find optionally arrives as the next chat message
            // Later maybe will need to add checking for DELETED/DOUBLED because of Archfiend Dice Helmet ability
            val dyeDrop = pendingDyeDrop
            if (dyeDrop != null) {
                pendingDyeDrop = null
                val magicFind = DYE_MAGIC_FIND_PATTERN.find(event.unformattedText)?.groups?.get("mf")?.value?.toIntOrNull()
                EventBus.publish(RareDropEvent(dyeDrop.itemName, dyeDrop.itemDisplayName, magicFind))
                return@onChat
            }
            
            // High Class Archfiend Helmet optionally sends a DOUBLED/DELETED follow-up message right after the drop message
            val rareDrop = pendingRareDrop
            if (rareDrop != null) {
                pendingRareDrop = null
                val gamblingOutcome = when {
                    matchesDropFollowUp(DROP_DOUBLED_PATTERN, event.unformattedText, rareDrop.itemName) -> RareDropGamblingOutcome.DOUBLED
                    matchesDropFollowUp(DROP_DELETED_PATTERN, event.unformattedText, rareDrop.itemName) -> RareDropGamblingOutcome.DELETED
                    else -> RareDropGamblingOutcome.NORMAL
                }
                if (gamblingOutcome != RareDropGamblingOutcome.NORMAL) {
                    EventBus.publish(RareDropEvent(rareDrop.itemName, rareDrop.itemDisplayName, rareDrop.magicFind, gamblingOutcome))
                    return@onChat
                }
                EventBus.publish(RareDropEvent(rareDrop.itemName, rareDrop.itemDisplayName, rareDrop.magicFind, RareDropGamblingOutcome.NORMAL))
                // Current message is not a helmet follow-up - continue processing it
            }

            val rareDropBookMatch = RARE_DROP_BOOK_PATTERN.matchEntire(event.formattedText)
            if (rareDropBookMatch != null) {
                val item = rareDropBookMatch.groups["bookName"]?.value ?: return@onChat
                val magicFind = rareDropBookMatch.groups["mf"]?.value?.removeFormatting()?.toIntOrNull()
                publishOrDeferRareDrop(item.removeFormatting(), item, magicFind)
                return@onChat
            }

            val rareDropMatch = RARE_DROP_PATTERN.matchEntire(event.formattedText)
            if (rareDropMatch != null) {
                val item = rareDropMatch.groups["item"]?.value ?: return@onChat
                val magicFind = rareDropMatch.groups["mf"]?.value?.removeFormatting()?.toIntOrNull()
                publishOrDeferRareDrop(item.removeFormatting(), item, magicFind)
                return@onChat
            }

            val petDropMatch = PET_DROP_PATTERN.matchEntire(event.formattedText)
            if (petDropMatch != null) {
                val petDisplayName = petDropMatch.groups["pet"]?.value ?: return@onChat
                val rarityStr = CommonUtils.getRarityDescription(petDisplayName.substring(0, 2))
                val petName = "${petDisplayName.removeFormatting()} ($rarityStr)"
                publishOrDeferRareDrop(petName, petDisplayName, null)
                return@onChat
            }
            
            val petCatchMatch = PET_CATCH_PATTERN.matchEntire(event.formattedText)
            if (petCatchMatch != null) {
                val petDisplayName = petCatchMatch.groups.get("pet")?.value ?: return@onChat
                val rarityStr = CommonUtils.getRarityDescription(petDisplayName.substring(0, 2))
                val petName = "${petDisplayName.removeFormatting()} ($rarityStr)"
                EventBus.publish(RareDropEvent(petName, petDisplayName, null))
                return@onChat
            }
    
            val phoenixMatch = PHOENIX_PET_DROP_PATTERN.matchEntire(event.formattedText)
            if (phoenixMatch != null) {
                val playerAndRank = phoenixMatch.groups.get("playerAndRank")?.value ?: return@onChat
                if (playerAndRank.removeFormatting().contains(playerName, ignoreCase = false)) {
                    publishOrDeferRareDrop("Phoenix", "${SPECIAL}Phoenix", null)
                }
                return@onChat
            }

            if (event.unformattedText.contains("WOW!") && event.unformattedText.contains("Dye")) {
                val dyeMatch = DYE_DROP_PATTERN.matchEntire(event.formattedText)
                if (dyeMatch != null) {
                    val playerAndRank = dyeMatch.groups["playerAndRank"]?.value ?: return@onChat
                    val playerAndRankUnformatted = playerAndRank.removeFormatting()
                    if (playerAndRankUnformatted.contains(playerName, ignoreCase = false)) {
                        val dyeName = dyeMatch.groups["dyeName"]?.value ?: return@onChat
                        pendingDyeDrop = PendingDyeDrop(dyeName.removeFormatting(), dyeName, System.currentTimeMillis())
                    }
                    return@onChat
                }
    
                val dyeLootshareMatch = DYE_LOOTSHARE_PATTERN.matchEntire(event.unformattedText)
                if (dyeLootshareMatch != null) {
                    val playerAndRankUnformatted = dyeLootshareMatch.groups["playerAndRank"]?.value ?: return@onChat
                    if (playerAndRankUnformatted.contains(playerName, ignoreCase = false)) {
                        val dyeName = dyeLootshareMatch.groups["dyeName"]?.value ?: return@onChat
                        val formatting = DYE_LOOTSHARE_FORMATTING_PATTERN.find(event.formattedText)?.groups?.get("formatting")?.value ?: ""
                        pendingDyeDrop = PendingDyeDrop(dyeName, formatting + dyeName, System.currentTimeMillis())
                    }
                    return@onChat
                }    
            }
        }
    }

    /*
     * Publishes a RareDropEvent, or defers it to the next chat message when the player is wearing a High Class Archfiend Helmet -
     * Its DOUBLED/DELETED follow-up message arrives right after the drop message.
     */
    private fun publishOrDeferRareDrop(itemName: String, itemDisplayName: String, magicFind: Int?) {
        if (PlayerUtils.isInHighClassArchfiendHelmet()) {
            pendingRareDrop = PendingRareDrop(itemName, itemDisplayName, magicFind)
        } else {
            EventBus.publish(RareDropEvent(itemName, itemDisplayName, magicFind, RareDropGamblingOutcome.NORMAL))
        }
    }

    /*
     * Checks that the message matches the helmet follow-up pattern AND names the same item as the pending drop.
     * TODO will not work for Pets/Books etc?
     */
    private fun matchesDropFollowUp(pattern: Regex, unformattedText: String, itemName: String): Boolean {
        val followUpItem = pattern.matchEntire(unformattedText)?.groups?.get("item")?.value ?: return false
        return followUpItem == itemName
    }
}
