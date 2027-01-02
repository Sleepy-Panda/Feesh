package com.github.sleepypanda.feesh.events.publishers

import com.github.sleepypanda.feesh.events.EventBus
import com.github.sleepypanda.feesh.events.models.ActionBarEvent
import com.github.sleepypanda.feesh.events.models.IceEssenceStatusBarEvent
import com.github.sleepypanda.feesh.events.models.WorldChangedEvent
import com.github.sleepypanda.feesh.utils.ChatUtils.removeFormatting
import com.github.sleepypanda.feesh.utils.CommonUtils
import com.github.sleepypanda.feesh.utils.WorldUtils

object IceEssenceStatusBarPublisher {
    // Example: "+100 Ice Essence"
    private val ICE_ESSENCE_GAIN_PATTERN = Regex("\\+(?<amount>[\\d,]+)\\s+Ice Essence\\b")

    private var lastGainState = null as Int?

    fun init() {
        EventBus.subscribe(ActionBarEvent::class, ::onActionBarMessage)
        EventBus.subscribe(WorldChangedEvent::class, ::onWorldChanged)
    }

    private fun onWorldChanged(@Suppress("UNUSED_PARAMETER") event: WorldChangedEvent) {
        resetState()
    }

    private fun onActionBarMessage(event: ActionBarEvent) {
        if (!WorldUtils.isInSkyblock() || WorldUtils.getWorldName() != WorldUtils.JERRY_WORKSHOP) return

        CommonUtils.runWithCatching("Failed to handle Ice Essence gain from action bar.") {
            val actionBarText = event.unformattedText

            if (!actionBarText.contains("Ice Essence")) {
                resetState()
                return@onActionBarMessage
            }

            val match = ICE_ESSENCE_GAIN_PATTERN.find(actionBarText) ?: run {
                resetState()
                return@onActionBarMessage
            }

            val amount = match.groups["amount"]?.value?.replace(",", "")?.toIntOrNull() ?: run {
                resetState()
                return@onActionBarMessage
            }

            // Same action bar text is triggered a few times during a few seconds, per one essence gain
            if (amount == lastGainState) return@onActionBarMessage

            lastGainState = amount

            EventBus.publish(IceEssenceStatusBarEvent(amount))
        }
    }

    private fun resetState() {
        lastGainState = null
    }
}
