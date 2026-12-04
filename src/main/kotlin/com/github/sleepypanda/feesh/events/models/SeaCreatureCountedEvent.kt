package com.github.sleepypanda.feesh.events.models

import com.github.sleepypanda.feesh.constants.SeaCreatures.SeaCreatureInfo

/**
 * Event for when a sea creature is caught by you, enriched with the sea creature count tracked by the mod.
 * @param seaCreatureName The name of the sea creature. Contains no formatting.
 * @param isDoubleHook Whether the catch was a double hook (counts as 2 sea creatures).
 * @param catchMessage The original catch chat message.
 * @param seaCreatureInfo The sea creature info.
 * @param count The total number of this sea creature caught during the current fishing session.
 */
data class SeaCreatureCountedEvent(
    val seaCreatureName: String,
    val isDoubleHook: Boolean,
    val catchMessage: String,
    val seaCreatureInfo: SeaCreatureInfo,
    val count: Int
)
