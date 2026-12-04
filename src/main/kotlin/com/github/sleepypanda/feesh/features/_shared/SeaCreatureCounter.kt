package com.github.sleepypanda.feesh.features.shared

import com.github.sleepypanda.feesh.FeeshMod
import com.github.sleepypanda.feesh.events.EventBus
import com.github.sleepypanda.feesh.events.models.OwnSeaCreatureCaughtEvent
import com.github.sleepypanda.feesh.events.models.SeaCreatureCountedEvent
import com.github.sleepypanda.feesh.events.models.GameClosedEvent
import com.github.sleepypanda.feesh.utils.CommonUtils
import com.github.sleepypanda.feesh.utils.WorldUtils
import com.github.sleepypanda.feesh.utils.data.PersistentDataManager

// Counts sea creatures caught for fishing session, and publishes SeaCreatureCountedEvent for features that need order number.
object SeaCreatureCounter {
    const val FEATURE_NAME = "Sea creature numbers"

    data class SeaCreatureNotificationItem(
        var count: Int = 0
    )

    data class SeaCreatureNotificationsData(
        val items: MutableMap<String, SeaCreatureNotificationItem> = mutableMapOf()
    )

    fun init() {
        EventBus.subscribe(OwnSeaCreatureCaughtEvent::class, ::onSeaCreatureCaught)
        EventBus.subscribe(GameClosedEvent::class, ::onGameClosed)
    }

    fun hasData(): Boolean =
        PersistentDataManager.feeshData.seaCreatureNotifications.items.isNotEmpty()

    fun reset(force: Boolean = false) {
        PersistentDataManager.feeshData.seaCreatureNotifications.items.clear()
        saveData(force)
    }

    private fun onSeaCreatureCaught(event: OwnSeaCreatureCaughtEvent) {
        CommonUtils.runWithCatching("Failed to count sea creature") {
            if (!WorldUtils.isInSkyblock()) return@runWithCatching

            val items = PersistentDataManager.feeshData.seaCreatureNotifications.items
            val increment = if (event.isDoubleHook) 2 else 1 // Double hook counts as 2 sea creatures
            val count = (items[event.seaCreatureName]?.count ?: 0) + increment
            items[event.seaCreatureName] = SeaCreatureNotificationItem(count)
            saveData()

            EventBus.publish(SeaCreatureCountedEvent(event.seaCreatureName, event.isDoubleHook, event.catchMessage, event.seaCreatureInfo, count))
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
