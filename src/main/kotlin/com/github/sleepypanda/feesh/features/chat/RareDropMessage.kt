package com.github.sleepypanda.feesh.features.chat

import com.github.sleepypanda.feesh.events.EventBus
import com.github.sleepypanda.feesh.events.models.RareDropCountedEvent
import com.github.sleepypanda.feesh.events.models.RareDropGamblingOutcome
import com.github.sleepypanda.feesh.constants.RareDropTypes
import com.github.sleepypanda.feesh.constants.RareDrops
import com.github.sleepypanda.feesh.settings.categories.Chat
import com.github.sleepypanda.feesh.utils.CommonUtils
import com.github.sleepypanda.feesh.utils.ChatUtils
import com.github.sleepypanda.feesh.utils.WorldUtils

object RareDropMessage {
    fun init() {
        EventBus.subscribe(RareDropCountedEvent::class, ::onDrop)
    }

    private fun onDrop(event: RareDropCountedEvent) {
        CommonUtils.runWithCatching("Failed to send rare drop message") {
            if (!WorldUtils.isInSkyblock()) return

            val isDeleted = event.gamblingOutcome == RareDropGamblingOutcome.DELETED
            if (isDeleted && !Chat.messageOnRareDropsDeleted) return
            if (!isDeleted && !Chat.messageOnRareDrops) return

            val dropInfo = RareDrops.rareDrops.find { it.itemName == event.itemName || it.alternateNames.contains(event.itemName) } ?: return
            val type = RareDropTypes.values().find { it.displayName == dropInfo.itemName } ?: return // Rare drop not supported by the mod
    
            if (!Chat.messageOnRareDropTypes.contains(RareDropTypes.ALL) && !Chat.messageOnRareDropTypes.contains(type)) return

            var metadata = listOf<String>()

            event.gamblingOutcome?.let { metadata += it.name } // DOUBLED or DELETED by High Class Archfiend Helmet

            if (event.dropNumber > 0 && Chat.includeDropNumberIntoDropMessage) {
                metadata += "#${event.dropNumber}"
            }
            
            if (event.magicFind != null && Chat.includeMagicFindIntoRareDropMessage) {
                metadata += "+${event.magicFind}✯ Magic Find"
            }
    
            val message = getDropMessage(dropInfo.itemName, metadata)
            ChatUtils.sendPartyChat(message) 
        }
    }

    private fun getDropMessage(itemName: String, metadata: List<String>): String {
        val article = CommonUtils.getArticle(itemName)
        val metadataString = if (metadata.isNotEmpty()) " (${metadata.joinToString(", ")})" else ""

        return "--> ${article} ${itemName} has dropped${metadataString} <--"
    }
}
