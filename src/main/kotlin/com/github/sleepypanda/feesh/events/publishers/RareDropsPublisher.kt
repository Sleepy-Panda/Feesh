package com.github.sleepypanda.feesh.events.publishers

import com.github.sleepypanda.feesh.FeeshMod
import com.github.sleepypanda.feesh.events.EventBus
import com.github.sleepypanda.feesh.events.models.ChatEvent
import com.github.sleepypanda.feesh.events.models.RareDropEvent
import com.github.sleepypanda.feesh.events.models.RareDropGamblingOutcome
import com.github.sleepypanda.feesh.events.models.WorldChangedEvent
import com.github.sleepypanda.feesh.utils.WorldUtils
import com.github.sleepypanda.feesh.utils.PlayerUtils
import com.github.sleepypanda.feesh.utils.enums.Rarity.*
import com.github.sleepypanda.feesh.utils.ChatUtils.removeFormatting
import com.github.sleepypanda.feesh.utils.CommonUtils
import java.util.concurrent.Executors
import java.util.concurrent.ScheduledExecutorService
import java.util.concurrent.TimeUnit

object RareDropsPublisher {
    // §6§lRARE DROP! §dRadioactive Vial §b(§b+178 Magic Find§b)
    // §6§lRARE DROP! §fBaby Yeti Pet §b(§b+193 Magic Find§b)
    // §6§lRARE DROP! §fEnchanted Book (Caster VI§f) §b(§b+162 Magic Find§b)
    // §6§lRARE DROP! §fEnchanted Book (§d§lFlash 1§f) §b(§b+162 Magic Find§b)
    val RARE_DROP_PATTERN = Regex("^§6§lRARE DROP! (?<item>.+?)( §b\\(§b\\+(?<mf>\\d+). Magic Find§b\\))?$")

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
    // WOMP WOMP! You just DELETED a Prismarine Crystals x32!
    val DROP_DELETED_PATTERN = Regex("^WOMP WOMP! You just DELETED (?:a |an )?(?<item>.+?)(?: x(?<count>\\d+))?!$")

    // JACKPOT! You just DOUBLED a [Lvl 1] Flying Fish!
    // JACKPOT! You just DOUBLED a Enchanted Raw Cod x8!
    val DROP_DOUBLED_PATTERN = Regex("^JACKPOT! You just DOUBLED (?:a |an )?(?<item>.+?)(?: x(?<count>\\d+))?!$")

    private data class PendingDyeDrop(val itemName: String, val itemDisplayName: String, val timestamp: Long)

    private data class PendingRareDrop(val itemName: String, val itemDisplayName: String, val magicFind: Int?)

    // High Class Archfiend Helmet's DOUBLED/DELETED follow-up arrives after the drop message
    private const val GAMBLING_OUTCOME_TIMEOUT_MS = 150L

    private var pendingDyeDrop: PendingDyeDrop? = null
    private var pendingRareDrop: PendingRareDrop? = null

    private val scheduler: ScheduledExecutorService = Executors.newSingleThreadScheduledExecutor { r ->
        Thread(r, "Feesh-RareDropsPublisher").apply {
            isDaemon = true
        }
    }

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
            // So we wait for it to happen to enrich rare drop event with the gambling outcome
            val rareDrop = pendingRareDrop
            if (rareDrop != null) {
                pendingRareDrop = null
                val doubledMatch = if (event.unformattedText.startsWith("JACKPOT!"))
                    DROP_DOUBLED_PATTERN.matchEntire(event.unformattedText) else null
                val deletedMatch = if (doubledMatch == null && event.unformattedText.startsWith("WOMP WOMP!"))
                    DROP_DELETED_PATTERN.matchEntire(event.unformattedText) else null
                val gamblingMatch = doubledMatch ?: deletedMatch
                val gambledItemName = gamblingMatch?.groups?.get("item")?.value?.let { resolveItemNameFromGamblingMessage(it, rareDrop) }
                if (gamblingMatch != null && gambledItemName == rareDrop.itemName) {
                    val gamblingOutcome = if (doubledMatch != null) RareDropGamblingOutcome.DOUBLED else RareDropGamblingOutcome.DELETED
                    EventBus.publish(RareDropEvent(rareDrop.itemName, rareDrop.itemDisplayName, rareDrop.magicFind, gamblingOutcome))
                    return@onChat
                }
                EventBus.publish(RareDropEvent(rareDrop.itemName, rareDrop.itemDisplayName, rareDrop.magicFind))
                // Current message is not a helmet follow-up - continue processing it
            }

            if (event.unformattedText.startsWith("RARE DROP!")) {
                val rareDropMatch = RARE_DROP_PATTERN.matchEntire(event.formattedText)
                if (rareDropMatch != null) {
                    val itemNameFormatted = rareDropMatch.groups["item"]?.value ?: return@onChat
                    val itemNameUnformatted = itemNameFormatted.removeFormatting()
                    val magicFind = rareDropMatch.groups["mf"]?.value?.removeFormatting()?.toIntOrNull()

                    if (itemNameUnformatted.startsWith("Enchanted Book")) {
                        val bookDisplayName = itemNameFormatted.substringAfter("(").substringBeforeLast(")")
                        publishOrDeferRareDrop(bookDisplayName.removeFormatting(), bookDisplayName, magicFind)
                        return@onChat
                    }

                    // New Pet Drop format: §6§lRARE DROP! §dFlying Fish Pet §b(§b+183✯ Magic Find§b)
                    if (itemNameUnformatted.endsWith(" Pet")) {
                        val petDisplayName = itemNameFormatted.removeSuffix(" Pet")
                        val rarityStr = CommonUtils.getRarityDescription(petDisplayName.substring(0, 2))
                        val petName = "${petDisplayName.removeFormatting()} ($rarityStr)"
                        publishOrDeferRareDrop(petName, petDisplayName, magicFind)
                        return@onChat
                    }
                    publishOrDeferRareDrop(itemNameUnformatted, itemNameFormatted, magicFind)
                }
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
     * Helmet follow-up messages name pets as "[Lvl 1] Flying Fish" while the RARE DROP! message names them "Flying Fish (Legendary)".
     * Rebuilds the pet name using the rarity color from the pending drop's display name, returns the item name unchanged for non-pets.
     */
    private fun resolveItemNameFromGamblingMessage(itemName: String, rareDrop: PendingRareDrop): String {
        if (!itemName.startsWith("[Lvl 1] ")) return itemName
        val petName = itemName.removePrefix("[Lvl 1] ")
        val rarityStr = CommonUtils.getRarityDescription(rareDrop.itemDisplayName.take(2))
        return "$petName ($rarityStr)"
    }

    /*
     * Publishes a RareDropEvent, or defers it to the next chat message when the player is wearing a High Class Archfiend Helmet -
     * Its DOUBLED/DELETED follow-up message arrives right after the drop message.
     * If no follow-up arrives within [GAMBLING_OUTCOME_TIMEOUT_MS], the drop is published with a null gambling outcome.
     */
    private fun publishOrDeferRareDrop(itemName: String, itemDisplayName: String, magicFind: Int?) {
        if (!PlayerUtils.isInHighClassArchfiendHelmet()) {
            EventBus.publish(RareDropEvent(itemName, itemDisplayName, magicFind))
            return
        }

        // If next DELETED/DOUBLED message did not arrive by timeout after RARE DROP
        // Can be the case if some drop has no follow-up message,
        // Or "Is in High Class Archfiend Helmet" detection was stale
        val pending = PendingRareDrop(itemName, itemDisplayName, magicFind)
        pendingRareDrop = pending
        scheduler.schedule({
            FeeshMod.mc.schedule {
                CommonUtils.runWithCatching("Failed to publish deferred Rare Drop event") {
                    if (pendingRareDrop !== pending) return@runWithCatching
                    pendingRareDrop = null
                    EventBus.publish(RareDropEvent(pending.itemName, pending.itemDisplayName, pending.magicFind)) 
                }
            }
        }, GAMBLING_OUTCOME_TIMEOUT_MS, TimeUnit.MILLISECONDS)
    }
}
