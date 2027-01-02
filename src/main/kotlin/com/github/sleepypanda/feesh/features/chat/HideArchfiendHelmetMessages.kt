package com.github.sleepypanda.feesh.features.chat

import com.github.sleepypanda.feesh.events.EventBus
import com.github.sleepypanda.feesh.events.models.DoubledOrDeletedCancellableChatEvent
import com.github.sleepypanda.feesh.settings.categories.Chat
import com.github.sleepypanda.feesh.settings.models.HideArchfiendHelmetMessagesItemRarity
import com.github.sleepypanda.feesh.utils.CommonUtils
import com.github.sleepypanda.feesh.utils.WorldUtils

object HideArchfiendHelmetMessages {
    fun init() {
        EventBus.subscribe(DoubledOrDeletedCancellableChatEvent::class, ::onHighClassArchfiendHelmetMessage)
    }

    private fun onHighClassArchfiendHelmetMessage(event: DoubledOrDeletedCancellableChatEvent) {
        if (!Chat.hideArchfiendHelmetMessages || !WorldUtils.isInSkyblock()) return

        CommonUtils.runWithCatching("Failed to hide High Class Archfiend Helmet chat message.") {
            if (isMatchingByItemName(event.itemName, Chat.hideArchfiendHelmetMessagesExceptions)) return@runWithCatching
            
            if (Chat.hideAllArchfiendHelmetMessages) {
                event.chatEvent.isCancelled = true
                return@runWithCatching
            }

            val matchesItemName = isMatchingByItemName(event.itemName, Chat.hideArchfiendHelmetMessagesItems)
            val rarity = HideArchfiendHelmetMessagesItemRarity.fromColorCode(event.itemDisplayName.take(2))
            val matchesRarity = rarity != null && Chat.hideArchfiendHelmetMessagesRarities.contains(rarity)
            
            if (matchesItemName || matchesRarity) {
                event.chatEvent.isCancelled = true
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
