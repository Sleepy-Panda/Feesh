package com.github.sleepypanda.feesh.features.shared

import com.github.sleepypanda.feesh.FeeshMod
import com.github.sleepypanda.feesh.events.EventBus
import com.github.sleepypanda.feesh.events.models.RareDropEvent
import com.github.sleepypanda.feesh.events.models.RareDropCountedEvent
import com.github.sleepypanda.feesh.events.models.GameClosedEvent
import com.github.sleepypanda.feesh.constants.RareDrops
import com.github.sleepypanda.feesh.utils.CommonUtils
import com.github.sleepypanda.feesh.utils.WorldUtils
import com.github.sleepypanda.feesh.utils.data.PersistentDataManager

// Counts rare drops for fishing session, and publishes RareDropCountedEvent for features that need order number.
object RareDropCounter {
    const val FEATURE_NAME = "Rare drop numbers"

    data class RareDropNotificationItem(
        var count: Int = 0
    )

    data class RareDropNotificationsData(
        val items: MutableMap<String, RareDropNotificationItem> = mutableMapOf()
    )

    fun init() {
        EventBus.subscribe(RareDropEvent::class, ::onDrop)
        EventBus.subscribe(GameClosedEvent::class, ::onGameClosed)
    }

    fun hasData(): Boolean =
        PersistentDataManager.feeshData.rareDropNotifications.items.isNotEmpty()

    fun reset(force: Boolean = false) {
        PersistentDataManager.feeshData.rareDropNotifications.items.clear()
        saveData(force)
    }

    private fun onDrop(event: RareDropEvent) {
        CommonUtils.runWithCatching("Failed to count rare drop") {
            if (!WorldUtils.isInSkyblock()) return@runWithCatching

            val dropInfo = RareDrops.rareDrops.find { it.itemName == event.itemName || it.alternateNames.contains(event.itemName) } ?: return@runWithCatching
            val items = PersistentDataManager.feeshData.rareDropNotifications.items
            val currentCount = items[dropInfo.id]?.count ?: 0
            val dropNumber = currentCount + 1
            items[dropInfo.id] = RareDropNotificationItem(dropNumber)
            saveData()

            EventBus.publish(RareDropCountedEvent(event.itemName, event.itemDisplayName, event.magicFind, dropNumber, event.gamblingOutcome))
        }
    }

    private fun onGameClosed(@Suppress("UNUSED_PARAMETER") event: GameClosedEvent) {
        if (!hasData()) return
        reset(force = true)
        FeeshMod.LOGGER.info("[Feesh] Automatically reset $FEATURE_NAME on game closed.")
    }

    private fun saveData(force: Boolean = false) {
        if (force) {
            PersistentDataManager.forceSaveFeeshDataToFileSync()
        } else {
            PersistentDataManager.saveFeeshDataToFileAsync()
        }
    }
}
