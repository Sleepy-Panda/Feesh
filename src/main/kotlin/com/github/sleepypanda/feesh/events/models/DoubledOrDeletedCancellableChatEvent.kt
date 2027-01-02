package com.github.sleepypanda.feesh.events.models

/**
 * Published when the High Class Archfiend Helmet doubles or deletes an item.
 * @param gamblingOutcome Whether the item was doubled or deleted.
 * @param itemName The item name without formatting.
 * @param itemDisplayName The item name with formatting.
 * @param count The items count parsed from the optional count suffix, or 1 when absent.
 * @param chatEvent The original chat event, allowing consumers to hide the message.
 */
data class DoubledOrDeletedCancellableChatEvent(
    val gamblingOutcome: RareDropGamblingOutcome,
    val itemName: String,
    val itemDisplayName: String,
    val count: Int = 1,
    val chatEvent: ChatCancellableEvent,
)
