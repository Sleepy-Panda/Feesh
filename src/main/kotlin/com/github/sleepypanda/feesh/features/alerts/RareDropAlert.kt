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
import com.github.sleepypanda.feesh.utils.data.CustomSoundsManager
import com.github.sleepypanda.feesh.utils.enums.ColorCodes.*
import com.github.sleepypanda.feesh.utils.enums.FormattingCodes.*
import com.github.sleepypanda.feesh.utils.enums.PricingModeWithNpc
import com.github.sleepypanda.feesh.utils.ChatUtils.removeFormatting

object RareDropAlert {
    // {price} includes its sign and color: green + for NORMAL, green +x2 for DOUBLED, red - for DELETED.
    // {highClassHelmetProc} resolves to a leading-space-prefixed colored DOUBLED/DELETED text, or an empty string for NORMAL.
    val DEFAULT_TITLE_OWN = "{dropRarityColor}$BOLD{dropName}$RESET ${GRAY}#${WHITE}{dropNumber} ${GRAY}({price} ${GOLD}coins${GRAY})$RESET{highClassHelmetProc}"
    val DEFAULT_SUBTITLE_OWN = "{playerName}$RESET{highClassHelmetProc}"
    val DEFAULT_TITLE_PARTY = "{dropRarityColor}$BOLD{dropName}$RESET ${GRAY}#${WHITE}{dropNumber}$RESET{highClassHelmetProc}"
    val DEFAULT_SUBTITLE_PARTY = "{playerName}$RESET{highClassHelmetProc}"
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
                RareDropGamblingOutcome.values().firstOrNull { it != RareDropGamblingOutcome.NORMAL && meta.contains(it.name) }
            } ?: RareDropGamblingOutcome.NORMAL

            val me = PlayerUtils.getUnformattedName()
            if (me.isNullOrEmpty()) return@onPartyChatDrop
            val playerName = PlayerUtils.getFormattedPlayerNameFromPartyChat(event.rankAndPlayer) ?: return@onPartyChatDrop
            if (!playerName.isEmpty() && playerName.removeFormatting().contains(me)) return@onPartyChatDrop

            showAlert(itemName, isOwnDrop = false, magicFind = magicFind, dropNumber = dropNumber, gamblingOutcome = gamblingOutcome) { playerName }
        }
    }

    private fun showAlert(itemName: String, isOwnDrop: Boolean, magicFind: Int?, dropNumber: String? = null, gamblingOutcome: RareDropGamblingOutcome = RareDropGamblingOutcome.NORMAL, getPlayerNameFunc: () -> String?) {
        val dropInfo = RareDrops.rareDrops.find { it.itemName == itemName || it.alternateNames.contains(itemName) } ?: return
        val type = RareDropTypes.values().find { it.displayName == dropInfo.itemName } ?: return // Rare drop not supported by the mod

        if (!Alerts.alertOnRareDropTypes.contains(RareDropTypes.ALL) && !Alerts.alertOnRareDropTypes.contains(type)) return
        val playerName = getPlayerNameFunc() ?: return

        val settings = if (isOwnDrop) Alerts.ownRareDropAlertTemplates else Alerts.partyRareDropAlertTemplates

        val titleTemplate = settings.dropTitleTemplate.firstOrNull() ?: ""
        val subtitleTemplate = settings.dropSubtitleTemplate.firstOrNull() ?: ""

        val price = if ("{price}" in titleTemplate || "{price}" in subtitleTemplate) getPrice(dropInfo.id, dropInfo.npcPrice) else 0.0
        // Sign and color are embedded into the price string, templates should not hardcode them
        val priceStr = when (gamblingOutcome) {
            RareDropGamblingOutcome.DOUBLED -> "${GREEN}+${GOLD}${CommonUtils.toShortNumber(price * 2) ?: "0"}"
            RareDropGamblingOutcome.DELETED -> "${RED}-${GOLD}${CommonUtils.toShortNumber(price) ?: "0"}"
            RareDropGamblingOutcome.NORMAL -> "${GREEN}+${GOLD}${CommonUtils.toShortNumber(price) ?: "0"}"
        }
        val magicFindStr = magicFind?.toString() ?: "?"
        val dropNumberStr = dropNumber ?: "?"
        val highClassHelmetProcStr = when (gamblingOutcome) {
            RareDropGamblingOutcome.DELETED -> " ${RED}$BOLD${gamblingOutcome.name}$RESET"
            RareDropGamblingOutcome.DOUBLED -> " ${GREEN}$BOLD${gamblingOutcome.name}$RESET"
            RareDropGamblingOutcome.NORMAL -> ""
        }

        val soundFileName = CustomSoundsManager.getDropSoundData(dropInfo.id)?.source
        val sound = when {
            General.soundMode == SoundMode.MEME && gamblingOutcome == RareDropGamblingOutcome.DELETED -> AlertUtils.SoundConfig.CustomSound(Sounds.FEESH_SAD_TROMBONE)
            General.soundMode == SoundMode.MEME -> AlertUtils.SoundConfig.CustomSound(soundFileName)
            General.soundMode == SoundMode.NORMAL && !isOwnDrop -> AlertUtils.SoundConfig.McSound() // SkyBlock already plays the rare drop sound for own drops.
            else -> null
        }

        AlertUtils.alert(
            title = AlertUtils.TitleConfig(
                title = buildStringFromTemplate(titleTemplate, dropInfo, playerName, priceStr, magicFindStr, dropNumberStr, highClassHelmetProcStr),
                subtitle = buildStringFromTemplate(subtitleTemplate, dropInfo, playerName, priceStr, magicFindStr, dropNumberStr, highClassHelmetProcStr),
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
        highClassHelmetProc: String = ""
    ): String =
        template
            .replace("{playerName}", playerName)
            .replace("{dropName}", dropInfo.itemName.substringBefore(" (")) // Flying Fish (Legendary) -> Flying Fish
            .replace("{dropRarityColor}", dropInfo.rarityColorCode)
            .replace("{price}", price)
            .replace("{magicFind}", magicFind) // Can be not applicable (pets) or not reported by the party member in pchat message
            .replace("{dropNumber}", dropNumber) // Can be not reported by the party member in pchat message
            .replace("{highClassHelmetProc}", highClassHelmetProc) // DOUBLED/DELETED outcome from High Class Archfiend Helmet, empty for normal drops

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
