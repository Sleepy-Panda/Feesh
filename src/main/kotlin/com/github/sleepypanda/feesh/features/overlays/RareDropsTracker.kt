package com.github.sleepypanda.feesh.features.overlays

import com.github.sleepypanda.feesh.constants.RareDrops
import com.github.sleepypanda.feesh.constants.SeaCreatures
import com.github.sleepypanda.feesh.constants.TrackableRareDrop
import com.github.sleepypanda.feesh.constants.TrackableRareDrops
import com.github.sleepypanda.feesh.utils.WorldUtils
import com.github.sleepypanda.feesh.utils.PlayerUtils
import com.github.sleepypanda.feesh.utils.ChatUtils
import com.github.sleepypanda.feesh.utils.CommonUtils
import com.github.sleepypanda.feesh.utils.FishingHookUtils
import com.github.sleepypanda.feesh.utils.enums.ColorCodes.*
import com.github.sleepypanda.feesh.utils.enums.FormattingCodes.*
import com.github.sleepypanda.feesh.events.EventBus
import com.github.sleepypanda.feesh.events.models.ClientTickEvent
import com.github.sleepypanda.feesh.events.models.GameClosedEvent
import com.github.sleepypanda.feesh.events.models.OwnSeaCreatureCaughtEvent
import com.github.sleepypanda.feesh.events.models.RareDropEvent
import com.github.sleepypanda.feesh.utils.gui.FeeshGui
import com.github.sleepypanda.feesh.utils.gui.LineInfo
import com.github.sleepypanda.feesh.settings.categories.Overlays
import com.github.sleepypanda.feesh.utils.data.PersistentDataManager
import com.github.sleepypanda.feesh.features.overlays.base.IResettableTracker
import java.util.Date

object RareDropsTracker : IResettableTracker {

    data class RareDropsData(
        val drops: MutableMap<String, DropCounterData> = mutableMapOf() // Key = drop item name
    )

    const val RESET_COMMAND = "feeshResetRareDropsTracker"

    override val trackerName = "Rare drops tracker"
    override val resetCommand = RESET_COMMAND

    private const val TICKS_PER_UPDATE = 20

    private val data: RareDropsData
        get() = PersistentDataManager.feeshData.rareDropsTracker
    private var tickCounter = 0
    private val baseTitle = "${AQUA}${BOLD}${trackerName}"

    private val gui = FeeshGui()
        .setCoordsDataKey("rareDropsTracker")
        .setClickable(true)
        .setSampleLines(listOf(
            baseTitle,
            "${LIGHT_PURPLE}Radioactive Vials${GRAY}: ${WHITE}5",
            "${GRAY}Last on: ${WHITE}2h 15m ago",
            "${GRAY}Last on: ${WHITE}5 ${GRAY}Lord Jawbuses ago",
            "${GOLD}Tiki Masks${GRAY}: ${WHITE}3",
            "${GRAY}Last on: ${WHITE}3h 45m ago",
            "${GRAY}Last on: ${WHITE}567 ${GRAY}Wiki Tikis ago"
        ))
        .setSettingsKey { Overlays.rareDropsTrackerOverlay }
        .setApplyCustomStyleKey { Overlays.rareDropsTrackerCustomStyle }
        .setCondition {
            !isTrackerDisabled()
        }

    fun init() {
        registerResetCommand()
        EventBus.subscribe(OwnSeaCreatureCaughtEvent::class, ::onSeaCreature)
        EventBus.subscribe(ClientTickEvent::class, ::onClientTick)
        EventBus.subscribe(RareDropEvent::class, ::onRareDrop)
        EventBus.subscribe(GameClosedEvent::class, ::onGameClosed)
    }

    override fun hasData(): Boolean {
        return data.drops.values.any { it.hasData() }
    }

    override fun resetData(force: Boolean) {
        data.drops.values.forEach { it.reset() }
        saveData(force)
    }

    override fun refreshGui() {
        updateGuiLines()
    }

    private fun counter(itemName: String): DropCounterData {
        return data.drops.getOrPut(itemName) { DropCounterData() }
    }

    private fun isSelected(trackable: TrackableRareDrop): Boolean {
        return Overlays.rareDropsTrackerDrops.any { it.displayName == trackable.itemName }
    }

    private fun isInTrackableWorld(trackable: TrackableRareDrop, worldName: String?): Boolean {
        if (trackable.requiresWaterHotspotWorld) return WorldUtils.isInWaterHotspotFishingWorld()
        if (worldName.isNullOrEmpty()) return false
        return trackable.worlds.contains(worldName)
    }

    private fun getRelevantDrops(): List<TrackableRareDrop> {
        val worldName = WorldUtils.getWorldName()
        return TrackableRareDrops.entries.filter { isInTrackableWorld(it, worldName) && isSelected(it) }
    }

    private fun onSeaCreature(event: OwnSeaCreatureCaughtEvent) {
        if (!Overlays.rareDropsTrackerOverlay || !WorldUtils.isInSkyblock()) return

        val matching = getRelevantDrops().filter { it.sourceSeaCreatureName == event.seaCreatureName }
        if (matching.isEmpty()) return

        matching.forEach { counter(it.itemName).updateAfterCatch(event.isDoubleHook) }
        saveData()
        updateGuiLines()
    }

    private fun onRareDrop(event: RareDropEvent) {
        if (!Overlays.rareDropsTrackerOverlay || !WorldUtils.isInSkyblock()) return

        val trackable = getRelevantDrops().find { it.itemName == event.itemName } ?: return
        val dropInfo = RareDrops.rareDrops.find { it.itemName == trackable.itemName } ?: return
        val sourceSeaCreature = SeaCreatures.allSeaCreatures.find { it.name == trackable.sourceSeaCreatureName } ?: return

        counter(trackable.itemName).updateAfterDrop(dropInfo.boldDisplayName, sourceSeaCreature.displayName, event.magicFind)
        saveData()
        updateGuiLines()
    }

    private fun onClientTick(@Suppress("UNUSED_PARAMETER") event: ClientTickEvent) {
        tickCounter++
        if (tickCounter < TICKS_PER_UPDATE) return
        tickCounter = 0

        updateGuiLines()
    }

    private fun isTrackerDisabled(): Boolean {
        if (!Overlays.rareDropsTrackerOverlay || !WorldUtils.isInSkyblock()) return true
        val relevant = getRelevantDrops()
        if (relevant.isEmpty()) return true
        if (PlayerUtils.isInTrophyArmor()) return true

        val wasFishing = FishingHookUtils.wasFishingHookSubmergedMinutesAgo(5)
        val wasFishingInHotspot = relevant.any { it.requiresWaterHotspotWorld } && FishingHookUtils.wasFishingHookSubmergedInHotspotSecondsAgo(300)
        if (!wasFishing && !wasFishingInHotspot) return true
        return false
    }

    private fun updateGuiLines() {
        gui.clearLines()

        if (isTrackerDisabled() || !hasData()) return

        val lines = mutableListOf<LineInfo>()
        lines.add(LineInfo(baseTitle))

        getRelevantDrops().forEach { trackable ->
            val dropInfo = RareDrops.rareDrops.find { it.itemName == trackable.itemName } ?: return@forEach
            val sourceSeaCreature = SeaCreatures.allSeaCreatures.find { it.name == trackable.sourceSeaCreatureName } ?: return@forEach
            lines.addAll(counter(trackable.itemName).getOverlayLines(dropInfo.displayName, sourceSeaCreature.displayName))
        }

        gui.setLines(lines)
        gui.setButtons(listOf(getResetGuiButton { requestReset(false) }))
    }

    private fun onGameClosed(@Suppress("UNUSED_PARAMETER") event: GameClosedEvent) {
        if (Overlays.resetRareDropsTrackerOnGameClosed) {
            resetOnGameClosed()
        }
    }

    private fun saveData(force: Boolean = false) {
        if (force) {
            PersistentDataManager.forceSaveFeeshDataToFileSync()
        } else {
            PersistentDataManager.saveFeeshDataToFileAsync()
        }
    }

    fun setDrop(itemName: String, count: Int, catchesSinceLast: Int, lastOn: Date?) {
        CommonUtils.runWithCatching(
            message = "Failed to set ${itemName}.",
            onError = {
                ChatUtils.sendLocalChat("${RED}Failed to set ${itemName}.", true)
            }
        ) {
            if (!WorldUtils.isInSkyblock()) return
            val trackable = TrackableRareDrops.entries.find { it.itemName == itemName } ?: return

            counter(itemName).initDropCount(count, lastOn, catchesSinceLast)
            saveData()
            ChatUtils.sendLocalChat("Successfully changed ${itemName} for the ${trackerName}.\nCount = ${count}, ${trackable.sourceSeaCreatureName} catches since last = ${catchesSinceLast}, last on = ${lastOn}.", true)
        }
    }
}
