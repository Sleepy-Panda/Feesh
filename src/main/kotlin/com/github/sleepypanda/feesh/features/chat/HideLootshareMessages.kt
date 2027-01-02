package com.github.sleepypanda.feesh.features.chat

import com.github.sleepypanda.feesh.events.EventBus
import com.github.sleepypanda.feesh.events.models.ChatCancellableEvent
import com.github.sleepypanda.feesh.settings.categories.Chat
import com.github.sleepypanda.feesh.utils.CommonUtils
import com.github.sleepypanda.feesh.utils.PlayerUtils
import com.github.sleepypanda.feesh.utils.WorldUtils

object HideLootshareMessages {
    // LOOT SHARE You received loot for assisting Schnabbelschnutz!
    // LOOT SHARE! You received 3 Torrid Shards for assisting oorryyyxx!
    private val LOOTSHARE_ASSIST_PATTERN = Regex("^LOOT SHARE!? You received (?<loot>[\\w\\d ]+) for assisting (?<playerName>\\w+)!$")

    fun init() {
        EventBus.subscribe(ChatCancellableEvent::class, ::onChat)
    }

    private fun onChat(event: ChatCancellableEvent) {
        if (!Chat.hideLootshareMessages && !Chat.hideLootshareMessagesInFrozenBlaze) return
        if (!WorldUtils.isInSkyblock()) return
        if (!Chat.hideLootshareMessages && !PlayerUtils.isInFrozenBlaze()) return
        if (!event.unformattedText.startsWith("LOOT SHARE")) return

        CommonUtils.runWithCatching("Failed to hide lootshare chat message.") {
            if (LOOTSHARE_ASSIST_PATTERN.matches(event.unformattedText)) {
                event.isCancelled = true
            }
        }
    }
}
