package com.github.sleepypanda.feesh.utils

import com.github.sleepypanda.feesh.FeeshMod
import com.github.sleepypanda.feesh.events.EventBus
import com.github.sleepypanda.feesh.events.models.BaitChangedEvent
import com.github.sleepypanda.feesh.events.models.BaitConsumedEvent
import com.github.sleepypanda.feesh.events.models.BaitRunningOutEvent
import com.github.sleepypanda.feesh.events.models.ClientTickEvent
import com.github.sleepypanda.feesh.events.models.WorldChangedEvent
import com.github.sleepypanda.feesh.utils.ChatUtils.getFormattedString
import com.github.sleepypanda.feesh.utils.ChatUtils.getUnformattedString
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen

object BaitUtils {
    private const val BAIT_RUNNING_OUT_THRESHOLD = 16
    private const val BAIT_RUNNING_OUT_CACHE_MS = 120_000L
    private const val BAIT_CHANGED_CACHE_MS = 60_000L

    private const val TICKS_PER_UPDATE = 20
    private var tickCounter = 0

    private val baitChangedPublishCache = mutableMapOf<String, Long>()
    private val baitRunningOutPublishCache = mutableMapOf<String, Long>()

    private var lastBaitName = ""
    private var lastBaitDisplayName = ""
    private var lastBaitRemaining = null as Int?

    val LEGACY_BAIT_TO_MODERN_NAMES = mapOf(
        "MINNOW_BAIT" to "Basic Bait",
        "DARK_BAIT" to "Epic Bait",
        "LIGHT_BAIT" to "Legendary Bait",
    )
    private val MODERN_BAIT_NAME_TO_LEGACY_ID = LEGACY_BAIT_TO_MODERN_NAMES.entries.associate { (id, name) -> name to id }

    fun init() {
        EventBus.subscribe(ClientTickEvent::class, ::onClientTick)
        EventBus.subscribe(WorldChangedEvent::class, ::onWorldChanged)
    }

    fun resolveModernBaitName(itemId: String, itemName: String): String =
        LEGACY_BAIT_TO_MODERN_NAMES[itemId] ?: itemName

    fun getBaitDisplayName(): String = lastBaitDisplayName

    fun getBaitRemaining(): Int? = lastBaitRemaining

    /**
     * Get the item ID by the bait item name.
     * Example: Dark Bait -> DARK_BAIT (legacy name)
     * Example: Epic Bait -> DARK_BAIT (modern name)
     * Example: Spooky Bait -> SPOOKY_BAIT
     * Example: Obfuscated-1 SILVER -> OBFUSCATED_FISH_1_SILVER
     */
    fun getBaitItemId(baitName: String): String {
        MODERN_BAIT_NAME_TO_LEGACY_ID[baitName]?.let { return it }

        if (baitName.startsWith("Obfuscated-")) {
            return baitName.replace("Obfuscated-", "OBFUSCATED_FISH_").replace(" ", "_").uppercase()
        }
        return baitName.trim().split(Regex("\\s+")).filter { it.isNotBlank() }.joinToString("_").uppercase()
    }

    private fun onClientTick(@Suppress("UNUSED_PARAMETER") event: ClientTickEvent) {
        tickCounter++
        if (tickCounter < TICKS_PER_UPDATE) return
        tickCounter = 0

        CommonUtils.runWithCatching("Failed to update bait info") {
            updateBaitInfo()
        }
    }

    private fun onWorldChanged(@Suppress("UNUSED_PARAMETER") event: WorldChangedEvent) {
        reset()
    }

    private fun updateBaitInfo() {
        if (!WorldUtils.isInSkyblock() || !WorldUtils.isInFishingWorld()) {
            reset()
            return
        }

        // Fishing bag has preview in slot #9 in hotbar
        // It appears with some delay when holding a fishing rod
        val lastSlotItem = FeeshMod.mc.player?.inventory?.getItem(8) ?: return
        val currentBaitName = lastSlotItem.hoverName?.getUnformattedString()?.takeIf { it.isNotBlank() } ?: return
        if (!currentBaitName.contains("Bait") && !currentBaitName.contains("Obfuscated")) return

        val currentBaitDisplayName = lastSlotItem.hoverName.getFormattedString()
        val lore = ItemUtils.getUnformattedLoreLines(lastSlotItem)
        val baitRemainingLine = lore.find { it.contains("Bait Remaining:") } ?: return
        val currentBaitRemaining = baitRemainingLine.substringAfter(":").trim().replace(",", "").toIntOrNull() ?: return
        if (currentBaitRemaining <= 0) return

        if (currentBaitName == lastBaitName && lastBaitRemaining != null && currentBaitRemaining == lastBaitRemaining!! + 1) return // SB does some kind of "+1 bait refund" when not spending a bait
        if (currentBaitName == lastBaitName && lastBaitRemaining != null && currentBaitRemaining > lastBaitRemaining!! + 1) { // User added more bait
            baitRunningOutPublishCache.remove(currentBaitName)
        }

        if (lastBaitName.isNotEmpty() && lastBaitName != currentBaitName && shouldPublishBaitChanged(lastBaitName, currentBaitName)) {
            EventBus.publish(BaitChangedEvent(lastBaitName, lastBaitDisplayName, currentBaitName, currentBaitDisplayName))
        }

        if (lastBaitName.isNotEmpty() && lastBaitName == currentBaitName && lastBaitRemaining != null &&
            currentBaitRemaining == lastBaitRemaining!! - 1 && !isInFishingBag()
        ) {
            EventBus.publish(BaitConsumedEvent(currentBaitName, currentBaitDisplayName, getBaitItemId(currentBaitName)))
        }

        if (currentBaitRemaining <= BAIT_RUNNING_OUT_THRESHOLD && shouldPublishBaitRunningOut(currentBaitName)) {
            EventBus.publish(BaitRunningOutEvent(currentBaitName, currentBaitDisplayName))
        }

        lastBaitName = currentBaitName
        lastBaitDisplayName = currentBaitDisplayName
        lastBaitRemaining = currentBaitRemaining
    }

    private fun shouldPublishBaitChanged(oldBaitName: String, newBaitName: String): Boolean {
        /** Order-independent key - SB can repeat bait change A<->B a few times due to "bait refund". */
        fun baitPairCacheKey(baitA: String, baitB: String): String =
            if (baitA <= baitB) "$baitA|$baitB" else "$baitB|$baitA"

        val key = baitPairCacheKey(oldBaitName, newBaitName)
        val now = System.currentTimeMillis()
        val lastPublishedAt = baitChangedPublishCache[key]
        if (lastPublishedAt != null && now - lastPublishedAt < BAIT_CHANGED_CACHE_MS) return false

        baitChangedPublishCache.entries.removeIf { now - it.value >= BAIT_CHANGED_CACHE_MS }
        baitChangedPublishCache[key] = now
        return true
    }

    private fun shouldPublishBaitRunningOut(baitName: String): Boolean {
        val key = baitName
        val now = System.currentTimeMillis()
        val lastPublishedAt = baitRunningOutPublishCache[key]
        if (lastPublishedAt != null && now - lastPublishedAt < BAIT_RUNNING_OUT_CACHE_MS) return false

        baitRunningOutPublishCache.entries.removeIf { now - it.value >= BAIT_RUNNING_OUT_CACHE_MS }
        baitRunningOutPublishCache[key] = now
        return true
    }

    private fun isInFishingBag(): Boolean {
        val screen = FeeshMod.mc.getScreenCompat() ?: return false
        return screen is AbstractContainerScreen<*> && screen.title.getUnformattedString().contains("Fishing Bag")
    }

    private fun reset() {
        lastBaitName = ""
        lastBaitDisplayName = ""
        lastBaitRemaining = null
        baitChangedPublishCache.clear()
        baitRunningOutPublishCache.clear()
    }
}
