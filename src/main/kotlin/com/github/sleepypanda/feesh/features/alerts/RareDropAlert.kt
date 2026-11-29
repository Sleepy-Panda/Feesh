package com.github.sleepypanda.feesh.features.alerts

import com.github.sleepypanda.feesh.events.EventBus
import com.github.sleepypanda.feesh.events.models.RareDropEvent
import com.github.sleepypanda.feesh.constants.RareDropTypes
import com.github.sleepypanda.feesh.constants.RareDrops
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
import com.github.sleepypanda.feesh.utils.enums.ColorCodes.GRAY
import com.github.sleepypanda.feesh.utils.enums.ColorCodes.GREEN
import com.github.sleepypanda.feesh.utils.enums.ColorCodes.GOLD
import com.github.sleepypanda.feesh.utils.enums.FormattingCodes.BOLD
import com.github.sleepypanda.feesh.utils.enums.FormattingCodes.RESET
import com.github.sleepypanda.feesh.utils.enums.PricingModeWithNpc
import com.github.sleepypanda.feesh.utils.ChatUtils.removeFormatting

object RareDropAlert {
    val DEFAULT_TITLE_OWN = "{dropRarityColor}$BOLD{dropName}$RESET ${GRAY}(${GREEN}+${GOLD}{price}${GRAY})"
    val DEFAULT_SUBTITLE_OWN = "{playerName}"
    val DEFAULT_TITLE_PARTY = "{dropRarityColor}$BOLD{dropName}$RESET ${GRAY}(${GREEN}+${GOLD}{price}${GRAY})"
    val DEFAULT_SUBTITLE_PARTY = "{playerName}"
    const val DEFAULT_DURATION_TICKS = 50 // 2.5 seconds

    // §9Компания §8> §b[MVP] PivoTheSadFisher§f: --> A Deep Sea Orb has dropped <--
    // §9Party §8> §6[MVP§3++§6] vadim31§f: --> A Deep Sea Orb has dropped (#10, +365✯ Magic Find) <--
    val FEESH_PCHAT_PATTERN = Regex("^--> (?:A|An) (?<itemName>.+?) has dropped(?: \\((?<metadata>[^)]*)\\))? <--$")
    private val MAGIC_FIND_PATTERN = Regex("\\+(?<mf>\\d+)\\S* Magic Find") // +365✯ Magic Find

    fun init() {
        EventBus.subscribe(RareDropEvent::class, ::onOwnDrop)
        EventBus.subscribe(PartyChatEvent::class, ::onPartyChatDrop)
    }

    private fun onOwnDrop(event: RareDropEvent) {
        if (!WorldUtils.isInSkyblock() || !Alerts.alertOnRareDrops) return

        CommonUtils.runWithCatching("Failed to show Own Rare Drop alert") {
            val itemName = event.itemName
            val playerName = PlayerUtils.getFormattedNameWithoutPrefix() ?: return@onOwnDrop

            showAlert(itemName, playerName, isOwnDrop = true, magicFind = event.magicFind)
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

            val me = PlayerUtils.getUnformattedName()
            if (me.isNullOrEmpty()) return@onPartyChatDrop
            val playerName = PlayerUtils.getFormattedPlayerNameFromPartyChat(event.rankAndPlayer) ?: return@onPartyChatDrop
            if (!playerName.isEmpty() && playerName.removeFormatting().contains(me)) return@onPartyChatDrop

            showAlert(itemName, playerName, isOwnDrop = false, magicFind = magicFind)
        }
    }

    private fun showAlert(itemName: String, playerName: String, isOwnDrop: Boolean, magicFind: Int?) {
        val dropInfo = RareDrops.rareDrops.find { it.itemName == itemName || it.alternateNames.contains(itemName) } ?: return
        val type = RareDropTypes.values().find { it.displayName == dropInfo.itemName } ?: return // Rare drop not supported by the mod

        if (!Alerts.alertOnRareDropTypes.contains(RareDropTypes.ALL) && !Alerts.alertOnRareDropTypes.contains(type)) return

        val settings = if (isOwnDrop) Alerts.ownRareDropAlertTemplates else Alerts.partyRareDropAlertTemplates
        val defaultTitle = if (isOwnDrop) DEFAULT_TITLE_OWN else DEFAULT_TITLE_PARTY
        val defaultSubtitle = if (isOwnDrop) DEFAULT_SUBTITLE_OWN else DEFAULT_SUBTITLE_PARTY

        val titleTemplate = (settings.dropTitleTemplate.firstOrNull() ?: "").ifEmpty { defaultTitle }
        val subtitleTemplate = (settings.dropSubtitleTemplate.firstOrNull() ?: "").ifEmpty { defaultSubtitle }

        val price = if ("{price}" in titleTemplate || "{price}" in subtitleTemplate) getPrice(dropInfo.id, dropInfo.npcPrice) else 0.0
        val priceStr = CommonUtils.toShortNumber(price) ?: "0"

        val soundFileName = CustomSoundsManager.getDropSoundData(dropInfo.id)?.source
        val sound = when {
            General.soundMode == SoundMode.MEME -> AlertUtils.SoundConfig.CustomSound(soundFileName)
            General.soundMode == SoundMode.NORMAL && !isOwnDrop -> AlertUtils.SoundConfig.McSound() // SkyBlock already plays the rare drop sound for own drops.
            else -> null
        }

        AlertUtils.alert(
            title = AlertUtils.TitleConfig(
                title = buildStringFromTemplate(titleTemplate, dropInfo, playerName, priceStr, magicFind?.toString() ?: "0"),
                subtitle = buildStringFromTemplate(subtitleTemplate, dropInfo, playerName, priceStr, magicFind?.toString() ?: "0"),
                stay = Alerts.rareDropAlertDurationTicks,
            ),
            sound = sound,
            priority = AlertUtils.AlertPriority.HIGH,
        )
    }

    private fun buildStringFromTemplate(template: String, dropInfo: RareDropInfo, playerName: String, price: String, magicFind: String): String =
        template
            .replace("{playerName}", playerName)
            .replace("{dropName}", dropInfo.itemName.substringBefore(" (")) // Flying Fish (Legendary) -> Flying Fish
            .replace("{dropRarityColor}", dropInfo.rarityColorCode)
            .replace("{price}", price)
            .replace("{magicFind}", magicFind)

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
