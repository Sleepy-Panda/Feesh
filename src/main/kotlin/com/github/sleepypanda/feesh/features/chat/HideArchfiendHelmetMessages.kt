package com.github.sleepypanda.feesh.features.chat

import com.github.sleepypanda.feesh.events.EventBus
import com.github.sleepypanda.feesh.events.models.ChatCancellableEvent
import com.github.sleepypanda.feesh.settings.categories.Chat
import com.github.sleepypanda.feesh.settings.models.HideArchfiendHelmetMessagesItemRarity
import com.github.sleepypanda.feesh.utils.ChatUtils.removeFormatting
import com.github.sleepypanda.feesh.utils.CommonUtils
import com.github.sleepypanda.feesh.utils.WorldUtils
import com.github.sleepypanda.feesh.utils.enums.COLOR_CODE_REGEX

object HideArchfiendHelmetMessages {
    private val ARCHFIEND_HELMET_MESSAGE_PATTERN = Regex(
        "^(?:§.)*(?:WOMP WOMP!|JACKPOT!)(?:§.)* (?:§.)*You just (?:§.)*(?:DELETED|DOUBLED)(?:§.)* (?:§.)*(?:a |an )?(?<item>.+?)(?:(?:§.)* x(?:§.)*\\d+)?(?:§.)*!$"
    )

    fun init() {
        EventBus.subscribe(ChatCancellableEvent::class, ::onChat)
    }

    private fun onChat(event: ChatCancellableEvent) {
        if (!Chat.hideArchfiendHelmetMessages || !WorldUtils.isInSkyblock()) return
        if (!event.unformattedText.startsWith("WOMP WOMP!") && !event.unformattedText.startsWith("JACKPOT!")) return

        CommonUtils.runWithCatching("Failed to hide High Class Archfiend Helmet chat message.") {
            val match = ARCHFIEND_HELMET_MESSAGE_PATTERN.matchEntire(event.formattedText) ?: return@runWithCatching
            val itemDisplayName = match.groups["item"]?.value ?: return@runWithCatching
            val itemName = itemDisplayName.removeFormatting()
            if (itemName.isBlank()) return@runWithCatching

            if (isMatchingByItemName(itemName, Chat.hideArchfiendHelmetMessagesExceptions)) return@runWithCatching
            
            if (Chat.hideAllArchfiendHelmetMessages) {
                event.isCancelled = true
                return@runWithCatching
            }

            val matchesItemName = isMatchingByItemName(itemName, Chat.hideArchfiendHelmetMessagesItems)
            val rarity = COLOR_CODE_REGEX.find(itemDisplayName)?.value?.let(HideArchfiendHelmetMessagesItemRarity::fromColorCode)
            val matchesRarity = rarity != null && Chat.hideArchfiendHelmetMessagesRarities.contains(rarity)
            
            if (matchesItemName || matchesRarity) {
                event.isCancelled = true
            }
        }
    }

    private fun isMatchingByItemName(itemName: String, configuredNames: Array<out String>): Boolean {
        return configuredNames.any { entry ->
            entry.split(",").any {
                val configuredName = it.trim()
                configuredName.isNotEmpty() && itemName.contains(configuredName, ignoreCase = true)
            }
        }
    }
}
