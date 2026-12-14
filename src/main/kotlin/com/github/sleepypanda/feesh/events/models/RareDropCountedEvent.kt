package com.github.sleepypanda.feesh.events.models

/**
 * Event for when a rare drop is found, enriched with the drop number counted by the mod.
 * @param itemName The name of the item that was dropped. Contains no formatting.
 * @param itemDisplayName The display name of the item that was dropped. Contains formatting.
 * @param magicFind The magic find percentage of the drop.
 * @param dropNumber The number of gained items / deleted items for the DELETED gamblingOutcome, for this fishing session.
 * @param gamblingOutcome Whether the drop was doubled or deleted by the High Class Archfiend Helmet ability, null if not affected.
 */
data class RareDropCountedEvent(
    val itemName: String,
    val itemDisplayName: String,
    val magicFind: Int? = null,
    val dropNumber: Int,
    val gamblingOutcome: RareDropGamblingOutcome? = null,
)
