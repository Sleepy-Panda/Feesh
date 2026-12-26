package com.github.sleepypanda.feesh.features.chat

import com.github.sleepypanda.feesh.events.EventBus
import com.github.sleepypanda.feesh.events.models.ClientTickEvent
import com.github.sleepypanda.feesh.events.models.PartyChatEvent
import com.github.sleepypanda.feesh.events.models.WorldChangedEvent
import com.github.sleepypanda.feesh.features.overlays.EfficiencyTrackerPartyCommands
import com.github.sleepypanda.feesh.features.overlays.FishingProfitTrackerPartyCommands
import com.github.sleepypanda.feesh.features.overlays.SeaCreaturesTrackerPartyCommands
import com.github.sleepypanda.feesh.features.overlays.base.TrackerViewMode
import com.github.sleepypanda.feesh.settings.categories.Chat
import com.github.sleepypanda.feesh.utils.ChatUtils
import com.github.sleepypanda.feesh.utils.ChatUtils.removeFormatting
import com.github.sleepypanda.feesh.utils.CommonUtils
import com.github.sleepypanda.feesh.utils.PlayerUtils
import com.github.sleepypanda.feesh.utils.RegisterUtils
import com.github.sleepypanda.feesh.utils.WorldUtils
import com.github.sleepypanda.feesh.utils.enums.ColorCodes.*

object PartyChatCommands {
    const val HELP_COMMAND_NAME = "feeshPartyCommandsHelp"

    private const val COMMAND_PREFIX = "!feesh"
    private const val COMMAND_PREFIX_SHORT = "!f"
    private const val RESPONSE_COOLDOWN_MS = 4_000L
    private const val OWN_COMMAND_RESPONSE_DELAY_MS = 1_000L

    private val COMMAND_PATTERN = Regex("^!(?:feesh|f)\\s+(?<args>.+)$", RegexOption.IGNORE_CASE)

    private var cooldownUntil = 0L
    private var scheduledMessage: String? = null
    private var scheduledMessageSendAt = 0L

    private val COMMANDS_LINES = listOf(
        "${AQUA}!feesh profit ${GRAY}- profit for Fishing profit tracker [Session]",
        "${AQUA}!feesh profittotal ${GRAY}- profit for Fishing profit tracker [Total]",
        "${AQUA}!feesh profit top1 ${GRAY}- top profit item for Fishing profit tracker [Session]",
        "${AQUA}!feesh profittotal top1 ${GRAY}- top profit item for Fishing profit tracker [Total]",
        "${AQUA}!feesh profit <item name> ${GRAY}- first match by full/partial item name for Fishing profit tracker [Session]",
        "${AQUA}!feesh profittotal <item name> ${GRAY}- first match by full/partial item name for Fishing profit tracker [Total]",
        "${AQUA}!feesh c/h ${GRAY}or ${AQUA}!feesh catches/h ${GRAY}- catches/h from Efficiency tracker or Fishing profit tracker [Session]",
        "${AQUA}!feesh sc/h ${GRAY}- sea creatures/h from Efficiency tracker",
        "${AQUA}!feesh dhc ${GRAY}- double hook stat (DH) from Sea creatures tracker [Session]",
    )

    fun init() {
        EventBus.subscribe(PartyChatEvent::class, ::onPartyChat)
        EventBus.subscribe(ClientTickEvent::class, ::onClientTick)
        EventBus.subscribe(WorldChangedEvent::class, ::onWorldChanged)
        RegisterUtils.command(HELP_COMMAND_NAME) { showHelp() }
    }

    private fun showHelp() {
        val chatBreak = "${GRAY}${ChatUtils.getChatBreak("-")}"
        ChatUtils.sendLocalChat(chatBreak)
        ChatUtils.sendLocalChat("${WHITE}Possible ${AQUA}!feesh${WHITE}/${AQUA}!f ${WHITE}party chat commands:", true)
        COMMANDS_LINES.forEach { ChatUtils.sendLocalChat(it) }
        ChatUtils.sendLocalChat(chatBreak)
    }

    private fun onPartyChat(event: PartyChatEvent) {
        CommonUtils.runWithCatching("Failed to process party chat command") {
            if (!WorldUtils.isInSkyblock()) return
            if (!Chat.enablePartyCommands) return

            val payload = event.messagePayload.removeFormatting().trim()
            if (!payload.startsWith(COMMAND_PREFIX, ignoreCase = true) && !payload.startsWith(COMMAND_PREFIX_SHORT, ignoreCase = true)) return

            val now = System.currentTimeMillis()
            if (now < cooldownUntil) {
                ChatUtils.sendLocalChat("${RED}Responding to the party chat command is on cooldown.")
                return
            }

            val args = COMMAND_PATTERN.matchEntire(payload)?.groups?.get("args")?.value?.trim() ?: return
            val commandWithArgs = args.lowercase()
    
            val message = when {
                commandWithArgs == "c/h" || commandWithArgs == "catches/h" -> EfficiencyTrackerPartyCommands.getCatchesPerHourChatMessage()
                    ?: FishingProfitTrackerPartyCommands.getCatchesPerHourChatMessage()
                commandWithArgs == "sc/h" -> EfficiencyTrackerPartyCommands.getSeaCreaturesPerHourChatMessage()
                commandWithArgs == "dhc" -> SeaCreaturesTrackerPartyCommands.getDoubleHookChanceChatMessage()
                commandWithArgs == "sc" -> SeaCreaturesTrackerPartyCommands.getSeaCreatureChatMessage(TrackerViewMode.SESSION, "")
                commandWithArgs == "sctotal" || commandWithArgs == "totalsc" -> SeaCreaturesTrackerPartyCommands.getSeaCreatureChatMessage(TrackerViewMode.TOTAL, "")
                commandWithArgs.startsWith("sc ") -> SeaCreaturesTrackerPartyCommands.getSeaCreatureChatMessage(
                    TrackerViewMode.SESSION,
                    args.substringAfter(' ').trim()
                )
                commandWithArgs.startsWith("sctotal ") || commandWithArgs.startsWith("totalsc ") -> SeaCreaturesTrackerPartyCommands.getSeaCreatureChatMessage(
                    TrackerViewMode.TOTAL,
                    args.substringAfter(' ').trim()
                )
                commandWithArgs == "profit" || commandWithArgs == "profits" -> FishingProfitTrackerPartyCommands.getProfitChatMessage(TrackerViewMode.SESSION)
                commandWithArgs == "profittotal" || commandWithArgs == "totalprofit" || commandWithArgs == "totalprofits" -> FishingProfitTrackerPartyCommands.getProfitChatMessage(TrackerViewMode.TOTAL)
                commandWithArgs == "profit top1" || commandWithArgs == "profits top1" -> FishingProfitTrackerPartyCommands.getTopProfitItemChatMessage(TrackerViewMode.SESSION)
                commandWithArgs == "profittotal top1" || commandWithArgs == "totalprofit top1" || commandWithArgs == "totalprofits top1" -> FishingProfitTrackerPartyCommands.getTopProfitItemChatMessage(TrackerViewMode.TOTAL)
                commandWithArgs.startsWith("profittotal ") || commandWithArgs.startsWith("totalprofit ") || commandWithArgs.startsWith("totalprofits ") -> FishingProfitTrackerPartyCommands.getProfitItemChatMessage(
                    TrackerViewMode.TOTAL,
                    args.substringAfter(' ').trim()
                )
                commandWithArgs.startsWith("profit ") || commandWithArgs.startsWith("profits ") -> FishingProfitTrackerPartyCommands.getProfitItemChatMessage(
                    TrackerViewMode.SESSION,
                    args.substringAfter(' ').trim()
                )
                else -> null
            } ?: return
    
            cooldownUntil = now + RESPONSE_COOLDOWN_MS // Prevent spamming back to the pchat if someone sends a lot of commands
            if (isOwnPartyMessage(event.rankAndPlayer)) { // command message is just sent and player can't send another message right away
            scheduledMessage = message
            scheduledMessageSendAt = now + OWN_COMMAND_RESPONSE_DELAY_MS
                return
            }
    
            ChatUtils.sendPartyChat(message)    
        }
    }

    private fun onClientTick(@Suppress("UNUSED_PARAMETER") event: ClientTickEvent) {
        val message = scheduledMessage ?: return
        if (System.currentTimeMillis() < scheduledMessageSendAt) return

        scheduledMessage = null
        if (!WorldUtils.isInSkyblock()) return
        ChatUtils.sendPartyChat(message)
    }

    private fun onWorldChanged(@Suppress("UNUSED_PARAMETER") event: WorldChangedEvent) {
        cooldownUntil = 0L
        scheduledMessage = null
        scheduledMessageSendAt = 0L
    }

    private fun isOwnPartyMessage(rankAndPlayer: String): Boolean {
        val me = PlayerUtils.getUnformattedName()
        if (me.isNullOrEmpty()) return false
        return rankAndPlayer.removeFormatting().contains(me)
    }
}
