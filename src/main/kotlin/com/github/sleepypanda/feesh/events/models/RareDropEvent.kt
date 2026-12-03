package com.github.sleepypanda.feesh.events.models

/**
 * Result of a rare drop affected by the High Class Archfiend Helmet ability.
 */
enum class RareDropGamblingOutcome {
    NORMAL,
    DOUBLED,
    DELETED,
}

/**
 * Event for when a rare drop is found (based on chat messages).
 * @param itemName The name of the item that was dropped. Contains no formatting.
 * @param itemDisplayName The display name of the item that was dropped. Contains formatting.
 * @param magicFind The magic find percentage of the drop.
 * @param gamblingOutcome Whether the drop was doubled or deleted by the High Class Archfiend Helmet ability.
 */
data class RareDropEvent(
    val itemName: String,
    val itemDisplayName: String,
    val magicFind: Int? = null,
    val gamblingOutcome: RareDropGamblingOutcome = RareDropGamblingOutcome.NORMAL,
)
