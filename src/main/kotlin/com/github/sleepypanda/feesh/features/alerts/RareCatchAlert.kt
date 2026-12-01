package com.github.sleepypanda.feesh.features.alerts

import com.github.sleepypanda.feesh.constants.SeaCreatureNames
import com.github.sleepypanda.feesh.constants.SeaCreatures
import com.github.sleepypanda.feesh.constants.SeaCreatures.SeaCreatureInfo
import com.github.sleepypanda.feesh.events.EventBus
import com.github.sleepypanda.feesh.events.models.OwnSeaCreatureCaughtEvent
import com.github.sleepypanda.feesh.events.models.SeaCreatureCocoonedByYouEvent
import com.github.sleepypanda.feesh.events.models.PartyChatEvent
import com.github.sleepypanda.feesh.utils.ChatUtils
import com.github.sleepypanda.feesh.utils.ChatUtils.removeFormatting
import com.github.sleepypanda.feesh.settings.categories.AlertSource
import com.github.sleepypanda.feesh.settings.categories.Alerts
import com.github.sleepypanda.feesh.settings.categories.General
import com.github.sleepypanda.feesh.settings.categories.SoundMode
import com.github.sleepypanda.feesh.utils.AlertUtils
import com.github.sleepypanda.feesh.utils.CommonUtils
import com.github.sleepypanda.feesh.utils.PlayerUtils
import com.github.sleepypanda.feesh.utils.WorldUtils
import com.github.sleepypanda.feesh.utils.data.CustomSoundsManager
import com.github.sleepypanda.feesh.utils.enums.ColorCodes.RED
import com.github.sleepypanda.feesh.utils.enums.FormattingCodes.BOLD
import com.github.sleepypanda.feesh.utils.enums.FormattingCodes.RESET

object RareCatchAlert {
    val DEFAULT_TITLE_OWN = "{scRarityColor}$BOLD{scName}$RESET"
    val DEFAULT_SUBTITLE_OWN = "{playerName}$RESET"
    val DEFAULT_TITLE_OWN_DOUBLE_HOOK = "{scRarityColor}$BOLD{scName}$RESET $RED${BOLD}X2$RESET"
    val DEFAULT_SUBTITLE_OWN_DOUBLE_HOOK = "{playerName}$RESET"
    val DEFAULT_TITLE_OWN_COCOON = "{scRarityColor}$BOLD{scName} ${RED}cocooned$RESET"
    val DEFAULT_SUBTITLE_OWN_COCOON = "{playerName}$RESET"
    val DEFAULT_TITLE_PARTY = "{scRarityColor}$BOLD{scName}$RESET"
    val DEFAULT_SUBTITLE_PARTY = "{playerName}$RESET"
    val DEFAULT_TITLE_PARTY_DOUBLE_HOOK = "{scRarityColor}$BOLD{scName}$RESET $RED${BOLD}X2$RESET"
    val DEFAULT_SUBTITLE_PARTY_DOUBLE_HOOK = "{playerName}$RESET"
    val DEFAULT_TITLE_PARTY_COCOON = "{scRarityColor}$BOLD{scName} ${RED}cocooned$RESET"
    val DEFAULT_SUBTITLE_PARTY_COCOON = "{playerName}$RESET"
    const val DEFAULT_DURATION_TICKS = 50 // 2.5 seconds

    // §9Party §8> §b[MVP§d+§b] DeadlyMetal§f: --> A YETI has spawned <--
    // §9Party §8> §b[MVP§d+§b] DeadlyMetal§f: --> A YETI was cocooned <--
    // §9Компания §8> §b[MVP] PivoTheSadFisher§f: --> A Deep Sea Orb has dropped <--
    // §9Party §8> §6[MVP§3++§6] vadim31§f: --> A THE LOCH EMPEROR has spawned <--
    val FEESH_PCHAT_PATTERN = Regex("^--> (A|An) (?<uppercaseScName>(.*)) has spawned (.*)<--$")
    val FEESH_PCHAT_DH_PATTERN = Regex("^--> DOUBLE HOOK! Two (?<uppercaseScName>(.*))s have spawned (.*)<--$")
    val FEESH_PCHAT_COCOON_PATTERN = Regex("^--> (A|An) (?<uppercaseScName>(.*)) was cocooned (.*)<--$")
    val SH_PCHAT_PATTERN = Regex("^(?<dh>(DOUBLE HOOK: )?)I caught (a|an) (?<scName>(.*))!$")
    val SH_COCOON_PCHAT_PATTERN = Regex("^My (?<scName>(.*)) has been cocooned!$")

    fun init() {
        EventBus.subscribe(OwnSeaCreatureCaughtEvent::class, ::onOwnSeaCreature)
        EventBus.subscribe(PartyChatEvent::class, ::onPartyChatSeaCreature)
        EventBus.subscribe(SeaCreatureCocoonedByYouEvent::class, ::onSeaCreatureCocooned)
    }

    private fun onOwnSeaCreature(event: OwnSeaCreatureCaughtEvent) {
        if (!WorldUtils.isInSkyblock() || !Alerts.alertOnRareSeaCreatures) return

        CommonUtils.runWithCatching("Failed to show own sea creature caught alert") {
            showCaughtAlert(event.seaCreatureName, event.isDoubleHook, isOwn = true) {
                PlayerUtils.getFormattedNameWithoutPrefix()
            }
        }
    }

    private fun onSeaCreatureCocooned(event: SeaCreatureCocoonedByYouEvent) {
        if (!WorldUtils.isInSkyblock() || !Alerts.alertOnRareSeaCreatures || !Alerts.alertOnSeaCreaturesIncludeCocooned) return

        CommonUtils.runWithCatching("Failed to show own sea creature cocooned alert") {
            showCocoonAlert(event.seaCreatureName, isOwn = true) {
                PlayerUtils.getFormattedNameWithoutPrefix()
            }
        }
    }

    private fun onPartyChatSeaCreature(event: PartyChatEvent) {
        if (!WorldUtils.isInSkyblock() || !Alerts.alertOnRareSeaCreatures || Alerts.alertOnRareSeaCreaturesSource != AlertSource.OWN_AND_PARTY) return

        CommonUtils.runWithCatching("Failed to show party sea creature caught alert") {
            val me = PlayerUtils.getUnformattedName()
            if (me.isNullOrEmpty()) return
    
            val playerName = PlayerUtils.getFormattedPlayerNameFromPartyChat(event.rankAndPlayer) ?: return
            if (playerName.isNotEmpty() && playerName.removeFormatting().contains(me)) return
    
            val message = event.messagePayload.removeFormatting()
    
            FEESH_PCHAT_PATTERN.matchEntire(message)?.let { match ->
                val seaCreatureName = match.groups["uppercaseScName"]?.value ?: return
                showCaughtAlert(seaCreatureName, false, isOwn = false) { playerName }
                return
            }
            FEESH_PCHAT_DH_PATTERN.matchEntire(message)?.let { match ->
                val seaCreatureName = match.groups["uppercaseScName"]?.value ?: return
                showCaughtAlert(seaCreatureName, true, isOwn = false) { playerName }
                return
            }
            FEESH_PCHAT_COCOON_PATTERN.matchEntire(message)?.let { match ->
                if (!Alerts.alertOnSeaCreaturesIncludeCocooned) return
                val seaCreatureName = match.groups["uppercaseScName"]?.value ?: return
                showCocoonAlert(seaCreatureName, isOwn = false) { playerName }
                return
            }
            SH_PCHAT_PATTERN.matchEntire(message)?.let { match ->
                val dh = match.groups["dh"]?.value ?: return
                val scName = getSkyHanniScName(match) ?: return
                showCaughtAlert(scName, dh.isNotEmpty(), isOwn = false) { playerName }
                return
            }
            SH_COCOON_PCHAT_PATTERN.matchEntire(message)?.let { match ->
                if (!Alerts.alertOnSeaCreaturesIncludeCocooned) return
                val scName = getSkyHanniScName(match) ?: return
                showCocoonAlert(scName, isOwn = false) { playerName }
                return
            }
        }
    }

    private fun getSkyHanniScName(match: MatchResult): String? {
        val name = match.groups["scName"]?.value ?: return null
        return if (name == "The Sea Emperor") SeaCreatureNames.THE_LOCH_EMPEROR else name
    }

    fun getCatchTitle(seaCreatureInfo: SeaCreatureInfo, isDoubleHook: Boolean, playerName: String, isOwn: Boolean): String {
        val settings = if (isOwn) Alerts.ownSeaCreatureAlertTemplates else Alerts.partySeaCreatureAlertTemplates
        val titleTemplate = if (isDoubleHook) settings.doubleHookTitleTemplate else settings.catchTitleTemplate
        val defaultTitle = when {
            isOwn && isDoubleHook -> DEFAULT_TITLE_OWN_DOUBLE_HOOK
            isOwn -> DEFAULT_TITLE_OWN
            isDoubleHook -> DEFAULT_TITLE_PARTY_DOUBLE_HOOK
            else -> DEFAULT_TITLE_PARTY
        }
        return buildStringFromTemplate(titleTemplate, defaultTitle, seaCreatureInfo, playerName)
    }

    private fun showCaughtAlert(seaCreatureName: String, isDoubleHook: Boolean, isOwn: Boolean, getPlayerNameFunc: () -> String?) {
        val seaCreatureInfo = findEnabledSeaCreature(seaCreatureName) ?: return
        val playerName = getPlayerNameFunc() ?: return
        val settings = if (isOwn) Alerts.ownSeaCreatureAlertTemplates else Alerts.partySeaCreatureAlertTemplates

        val subtitleTemplate = if (isDoubleHook) settings.doubleHookSubtitleTemplate else settings.catchSubtitleTemplate
        val defaultSubtitle = when {
            isOwn && isDoubleHook -> DEFAULT_SUBTITLE_OWN_DOUBLE_HOOK
            isOwn -> DEFAULT_SUBTITLE_OWN
            isDoubleHook -> DEFAULT_SUBTITLE_PARTY_DOUBLE_HOOK
            else -> DEFAULT_SUBTITLE_PARTY
        }

        val soundFileName = CustomSoundsManager.getCatchSoundData(seaCreatureInfo.name)?.source
        val sound = when (General.soundMode) {
            SoundMode.MEME -> AlertUtils.SoundConfig.CustomSound(soundFileName)
            SoundMode.NORMAL -> AlertUtils.SoundConfig.McSound()
            else -> null
        }
        when (seaCreatureInfo.name) {
            SeaCreatureNames.NESSIE -> ChatUtils.sendLocalChatWithCommand("Click to warp to Murkwater Loch!", "warp murk", true)
            SeaCreatureNames.GIANT_ISOPOD -> ChatUtils.sendLocalChatWithCommand("Click to warp to Torrhus Springs!", "warp springs", true)
        }

        AlertUtils.alert(
            title = AlertUtils.TitleConfig(
                title = getCatchTitle(seaCreatureInfo, isDoubleHook, playerName, isOwn),
                subtitle = buildStringFromTemplate(subtitleTemplate, defaultSubtitle, seaCreatureInfo, playerName),
                stay = Alerts.seaCreatureAlertDurationTicks,
            ),
            sound = sound,
            priority = AlertUtils.AlertPriority.HIGH,
        )
    }

    private fun showCocoonAlert(seaCreatureName: String, isOwn: Boolean, getPlayerNameFunc: () -> String?) {
        val seaCreatureInfo = findEnabledSeaCreature(seaCreatureName) ?: return
        val playerName = getPlayerNameFunc() ?: return
        val settings = if (isOwn) Alerts.ownSeaCreatureAlertTemplates else Alerts.partySeaCreatureAlertTemplates

        showAlertFromTemplates(
            settings.cocoonTitleTemplate,
            if (isOwn) DEFAULT_TITLE_OWN_COCOON else DEFAULT_TITLE_PARTY_COCOON,
            settings.cocoonSubtitleTemplate,
            if (isOwn) DEFAULT_SUBTITLE_OWN_COCOON else DEFAULT_SUBTITLE_PARTY_COCOON,
            seaCreatureInfo,
            playerName,
            AlertUtils.SoundConfig.McSound(),
        )
    }

    private fun findEnabledSeaCreature(seaCreatureName: String): SeaCreatureInfo? {
        val enabledScNames = Alerts.alertOnSeaCreaturesList.map { it.displayName }
        if (!enabledScNames.any { it.equals(seaCreatureName, ignoreCase = true) }) return null
        return SeaCreatures.allSeaCreatures.find { it.name.equals(seaCreatureName, ignoreCase = true) }
    }

    private fun showAlertFromTemplates(
        titleTemplate: Array<out String>,
        defaultTitle: String,
        subtitleTemplate: Array<out String>,
        defaultSubtitle: String,
        seaCreatureInfo: SeaCreatureInfo,
        playerName: String,
        sound: AlertUtils.SoundConfig?,
    ) {
        AlertUtils.alert(
            title = AlertUtils.TitleConfig(
                title = buildStringFromTemplate(titleTemplate, defaultTitle, seaCreatureInfo, playerName),
                subtitle = buildStringFromTemplate(subtitleTemplate, defaultSubtitle, seaCreatureInfo, playerName),
                stay = Alerts.seaCreatureAlertDurationTicks,
            ),
            sound = sound,
            priority = AlertUtils.AlertPriority.HIGH,
        )
    }

    private fun buildStringFromTemplate(
        templateLines: Array<out String>,
        defaultTemplate: String,
        seaCreatureInfo: SeaCreatureInfo,
        playerName: String,
    ): String {
        val template = (templateLines.firstOrNull() ?: "").ifEmpty { defaultTemplate }
        return template
            .replace("{playerName}", playerName)
            .replace("{scName}", seaCreatureInfo.name)
            .replace("{scRarityColor}", seaCreatureInfo.rarityColorCode)
    }
}
