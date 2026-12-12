package com.github.sleepypanda.feesh.features.alerts

import com.github.sleepypanda.feesh.events.EventBus
import com.github.sleepypanda.feesh.events.models.RareDropCountedEvent
import com.github.sleepypanda.feesh.events.models.RareDropGamblingOutcome
import com.github.sleepypanda.feesh.constants.RareDropTypes
import com.github.sleepypanda.feesh.constants.RareDrops
import com.github.sleepypanda.feesh.constants.Sounds
import com.github.sleepypanda.feesh.constants.RareDrops.Companion.RareDropInfo
import com.github.sleepypanda.feesh.settings.categories.AlertSource
import com.github.sleepypanda.feesh.settings.categories.Alerts
import com.github.sleepypanda.feesh.settings.categories.General
import com.github.sleepypanda.feesh.settings.categories.SoundMode
import com.github.sleepypanda.feesh.events.models.PartyChatEvent
import com.github.sleepypanda.feesh.utils.AlertUtils
import com.github.sleepypanda.feesh.utils.CommonUtils
import com.github.sleepypanda.feesh.utils.PlayerUtils
import com.github.sleepypanda.feesh.utils.WorldUtils
import com.github.sleepypanda.feesh.utils.PriceUtils
import com.github.sleepypanda.feesh.utils.enums.ColorCodes.*
import com.github.sleepypanda.feesh.utils.enums.FormattingCodes.*
import com.github.sleepypanda.feesh.utils.enums.PricingModeWithNpc
import com.github.sleepypanda.feesh.utils.ChatUtils.removeFormatting

object RareDropAlert {
    val DEFAULT_TITLE_OWN = "{dropRarityColor}$BOLD{dropName}$RESET ${GRAY}#${WHITE}{dropNumber} ${GREEN}${BOLD}{multiplier}$RESET"
    val DEFAULT_SUBTITLE_OWN = "${GREEN}+ ${GOLD}{price} ${WHITE}coins$RESET"
    val DEFAULT_TITLE_OWN_DELETED = "{dropRarityColor}$BOLD{dropName}$RESET ${GRAY}#${WHITE}{dropNumber} ${RED}${BOLD}DELETED$RESET"
    val DEFAULT_SUBTITLE_OWN_DELETED = "${RED}- ${GOLD}{price} ${WHITE}coins$RESET"
    val DEFAULT_TITLE_PARTY = "{dropRarityColor}$BOLD{dropName}$RESET ${GRAY}#${WHITE}{dropNumber} ${GREEN}${BOLD}{multiplier}$RESET"
    val DEFAULT_SUBTITLE_PARTY = "{playerName}$RESET"
    val DEFAULT_TITLE_PARTY_DELETED = "{dropRarityColor}$BOLD{dropName}$RESET ${GRAY}#${WHITE}{dropNumber} ${RED}${BOLD}DELETED${RESET}"
    val DEFAULT_SUBTITLE_PARTY_DELETED = "{playerName}$RESET"

    const val DEFAULT_DURATION_TICKS = 80 // 4 seconds

    // §9Компания §8> §b[MVP] PivoTheSadFisher§f: --> A Deep Sea Orb has dropped <--
    // §9Party §8> §6[MVP§3++§6] vadim31§f: --> A Deep Sea Orb has dropped (#10, +365✯ Magic Find) <--
    val FEESH_PCHAT_PATTERN = Regex("^--> (?:A|An) (?<itemName>.+?) has dropped(?: \\((?<metadata>[^)]*)\\))? <--$")
    private val MAGIC_FIND_PATTERN = Regex("\\+(?<mf>\\d+)\\S* Magic Find") // +365✯ Magic Find
    private val DROP_NUMBER_PATTERN = Regex("#(?<num>\\d+)") // #10

    fun init() {
        EventBus.subscribe(RareDropCountedEvent::class, ::onOwnDrop)
        EventBus.subscribe(PartyChatEvent::class, ::onPartyChatDrop)
    }

    private fun onOwnDrop(event: RareDropCountedEvent) {
        if (!WorldUtils.isInSkyblock() || !Alerts.alertOnRareDrops) return

        CommonUtils.runWithCatching("Failed to show Own Rare Drop alert") {
            showAlert(event.itemName, isOwnDrop = true, magicFind = event.magicFind, dropNumber = event.dropNumber.toString(), gamblingOutcome = event.gamblingOutcome) {
                PlayerUtils.getFormattedNameWithoutPrefix()
            }
        }
    }

    private fun onPartyChatDrop(event: PartyChatEvent) {
        if (!WorldUtils.isInSkyblock() || !Alerts.alertOnRareDrops || Alerts.alertOnRareDropsSource != AlertSource.OWN_AND_PARTY) return

        CommonUtils.runWithCatching("Failed to show Party Rare Drop alert") {
            val message = event.messagePayload.removeFormatting()
            val match = FEESH_PCHAT_PATTERN.matchEntire(message) ?: return@onPartyChatDrop
            val itemName = match.groups.get("itemName")?.value ?: return@onPartyChatDrop
            val metadata = match.groups.get("metadata")?.value
            val magicFind = metadata?.let { MAGIC_FIND_PATTERN.find(it)?.groups?.get("mf")?.value?.toIntOrNull() }
            val dropNumber = metadata?.let { DROP_NUMBER_PATTERN.find(it)?.groups?.get("num")?.value }
            val gamblingOutcome = metadata?.let { meta ->
                RareDropGamblingOutcome.values().firstOrNull { meta.contains(it.name) }
            }

            val me = PlayerUtils.getUnformattedName()
            if (me.isNullOrEmpty()) return@onPartyChatDrop
            val playerName = PlayerUtils.getFormattedPlayerNameFromPartyChat(event.rankAndPlayer) ?: return@onPartyChatDrop
            if (!playerName.isEmpty() && playerName.removeFormatting().contains(me)) return@onPartyChatDrop

            showAlert(itemName, isOwnDrop = false, magicFind = magicFind, dropNumber = dropNumber, gamblingOutcome = gamblingOutcome) { playerName }
        }
    }

    private fun showAlert(itemName: String, isOwnDrop: Boolean, magicFind: Int?, dropNumber: String? = null, gamblingOutcome: RareDropGamblingOutcome? = null, getPlayerNameFunc: () -> String?) {
        val dropInfo = RareDrops.rareDrops.find { it.itemName == itemName || it.alternateNames.contains(itemName) } ?: return
        val type = RareDropTypes.values().find { it.displayName == dropInfo.itemName } ?: return // Rare drop not supported by the mod

        if (!Alerts.alertOnRareDropTypes.contains(RareDropTypes.ALL) && !Alerts.alertOnRareDropTypes.contains(type)) return
        val playerName = getPlayerNameFunc() ?: return

        val settings = if (isOwnDrop) Alerts.ownRareDropAlertTemplates else Alerts.partyRareDropAlertTemplates

        val isDeleted = gamblingOutcome == RareDropGamblingOutcome.DELETED
        if (isDeleted && !Alerts.alertOnRareDropsDeleted) return
        val titleTemplate = (if (isDeleted) settings.deletedDropTitleTemplate else settings.dropTitleTemplate).firstOrNull() ?: ""
        val subtitleTemplate = (if (isDeleted) settings.deletedDropSubtitleTemplate else settings.dropSubtitleTemplate).firstOrNull() ?: ""

        val price = if ("{price}" in titleTemplate || "{price}" in subtitleTemplate) getPrice(dropInfo.id, dropInfo.npcPrice) else 0.0
        // Sign and color are hardcoded in the templates, so the price is always a bare formatted number
        val priceStr = CommonUtils.toShortNumber(if (gamblingOutcome == RareDropGamblingOutcome.DOUBLED) price * 2 else price) ?: "0"
        val magicFindStr = magicFind?.toString() ?: "?"
        val dropNumberStr = dropNumber ?: "?"
        val multiplierStr = when (gamblingOutcome) {
            RareDropGamblingOutcome.DOUBLED -> " ${GREEN}${BOLD}x2$RESET"
            else -> ""
        }

        val sound = when {
            General.soundMode == SoundMode.MEME && gamblingOutcome == RareDropGamblingOutcome.DELETED -> AlertUtils.SoundConfig.CustomSound(Sounds.FEESH_SAD_TROMBONE)
            General.soundMode == SoundMode.MEME -> AlertUtils.SoundConfig.CustomSound(Alerts.customRareDropAlertSounds.getRareDropSound(dropInfo.id))
            General.soundMode == SoundMode.NORMAL -> AlertUtils.SoundConfig.McSound()
            else -> null
        }

        AlertUtils.alert(
            title = AlertUtils.TitleConfig(
                title = buildStringFromTemplate(titleTemplate, dropInfo, playerName, priceStr, magicFindStr, dropNumberStr, multiplierStr),
                subtitle = buildStringFromTemplate(subtitleTemplate, dropInfo, playerName, priceStr, magicFindStr, dropNumberStr, multiplierStr),
                stay = Alerts.rareDropAlertDurationTicks,
            ),
            sound = sound,
            priority = AlertUtils.AlertPriority.HIGH,
        )
    }

    private fun buildStringFromTemplate(
        template: String,
        dropInfo: RareDropInfo,
        playerName: String,
        price: String,
        magicFind: String,
        dropNumber: String,
        multiplier: String = ""
    ): String =
        template
            .replace("{playerName}", playerName)
            .replace("{dropName}", dropInfo.itemName.substringBefore(" (")) // Flying Fish (Legendary) -> Flying Fish
            .replace("{dropRarityColor}", dropInfo.rarityColorCode)
            .replace("{price}", price)
            .replace("{magicFind}", magicFind) // Can be not applicable or not reported by the party member in pchat message
            .replace("{dropNumber}", dropNumber) // Can be not reported by the party member in pchat message
            .replace("{multiplier}", multiplier) // Drop multiplier, e.g. x2 for DOUBLED outcome from High Class Archfiend Helmet, empty for a single drop

    // TODO: Move this into PriceUtils and reuse
    private fun getPrice(itemId: String, npcPrice: Int?): Double {
        if (Alerts.alertOnRareDropsPriceMode == PricingModeWithNpc.NPC_SELL) return npcPrice?.toDouble() ?: 0.0

        val bazaarPrices = PriceUtils.getBazaarItemPrices(itemId)
        var itemPrice = if (Alerts.alertOnRareDropsPriceMode == PricingModeWithNpc.SELL_OFFER) bazaarPrices?.sellOffer else bazaarPrices?.instaSell
        
        if (bazaarPrices == null) {
            val auctionPrices = PriceUtils.getAuctionItemPrice(itemId)
            itemPrice = auctionPrices?.lbin
        }
        
        return itemPrice ?: 0.0
    }
}
