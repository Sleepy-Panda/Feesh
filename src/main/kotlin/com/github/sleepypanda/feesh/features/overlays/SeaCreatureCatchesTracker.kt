package com.github.sleepypanda.feesh.features.overlays

import com.github.sleepypanda.feesh.constants.SeaCreatureNames
import com.github.sleepypanda.feesh.constants.SeaCreatures
import com.github.sleepypanda.feesh.constants.Sounds
import com.github.sleepypanda.feesh.constants.TrackableSeaCreature
import com.github.sleepypanda.feesh.constants.TrackableSeaCreatures
import com.github.sleepypanda.feesh.utils.WorldUtils
import com.github.sleepypanda.feesh.utils.PlayerUtils
import com.github.sleepypanda.feesh.utils.AlertUtils
import com.github.sleepypanda.feesh.utils.ChatUtils
import com.github.sleepypanda.feesh.utils.FishingHookUtils
import com.github.sleepypanda.feesh.utils.TabListAndScoreboardUtils
import com.github.sleepypanda.feesh.utils.enums.ColorCodes.*
import com.github.sleepypanda.feesh.utils.enums.FormattingCodes.*
import com.github.sleepypanda.feesh.events.EventBus
import com.github.sleepypanda.feesh.events.models.ClientTickEvent
import com.github.sleepypanda.feesh.events.models.GameClosedEvent
import com.github.sleepypanda.feesh.events.models.OwnSeaCreatureCaughtEvent
import com.github.sleepypanda.feesh.utils.gui.FeeshGui
import com.github.sleepypanda.feesh.utils.gui.LineInfo
import com.github.sleepypanda.feesh.settings.categories.General
import com.github.sleepypanda.feesh.settings.categories.Overlays
import com.github.sleepypanda.feesh.settings.categories.SoundMode
import com.github.sleepypanda.feesh.utils.data.PersistentDataManager
import com.github.sleepypanda.feesh.features.overlays.base.IResettableTracker

object SeaCreatureCatchesTracker : IResettableTracker {

    data class SeaCreatureCatchesData(
        val catches: MutableMap<String, CatchCounterData> = mutableMapOf() // Key = sea creature name
    )

    const val RESET_COMMAND = "feeshResetSeaCreatureCatchesTracker"

    override val trackerName = "Sea creature catches tracker"
    override val resetCommand = RESET_COMMAND

    private const val TICKS_PER_UPDATE = 20

    private val data: SeaCreatureCatchesData
        get() = PersistentDataManager.feeshData.seaCreatureCatchesTracker
    private var tickCounter = 0
    private val baseTitle = "${AQUA}${BOLD}${trackerName}"

    private val sampleFieryScuttler = SeaCreatures.allSeaCreatures.find { it.name == SeaCreatureNames.FIERY_SCUTTLER }!!
    private val sampleRagnarok = SeaCreatures.allSeaCreatures.find { it.name == SeaCreatureNames.RAGNAROK }!!
    private val sampleLordJawbus = SeaCreatures.allSeaCreatures.find { it.name == SeaCreatureNames.LORD_JAWBUS }!!

    private val gui = FeeshGui()
        .setCoordsDataKey("seaCreatureCatchesTracker")
        .setClickable(true)
        .setSampleLines(listOf(
            baseTitle,
            "${sampleFieryScuttler.displayName}${GRAY}: ${WHITE}50 ${GRAY}catches ago ${DARK_GRAY}(${GRAY}avg: ${WHITE}100${DARK_GRAY})",
            "${GRAY}Last on: ${WHITE}30m ago",
            "${sampleRagnarok.displayName}${GRAY}: ${WHITE}500 ${GRAY}catches ago ${DARK_GRAY}(${GRAY}avg: ${WHITE}1 000${DARK_GRAY})",
            "${GRAY}Last on: ${WHITE}3h 45m ago",
            "${sampleLordJawbus.displayName}${GRAY}: ${WHITE}1 000 ${GRAY}catches ago ${DARK_GRAY}(${GRAY}avg: ${WHITE}500${DARK_GRAY})",
            "${GRAY}Last on: ${WHITE}5h 20m ago"
        ))
        .setSettingsKey { Overlays.seaCreatureCatchesTrackerOverlay }
        .setApplyCustomStyleKey { Overlays.seaCreatureCatchesTrackerCustomStyle }
        .setCondition {
            !isTrackerDisabled()
        }

    fun init() {
        registerResetCommand()
        EventBus.subscribe(OwnSeaCreatureCaughtEvent::class, ::onSeaCreature)
        EventBus.subscribe(ClientTickEvent::class, ::onClientTick)
        EventBus.subscribe(GameClosedEvent::class, ::onGameClosed)
    }

    override fun hasData(): Boolean {
        return data.catches.values.any { it.hasData() }
    }

    override fun resetData(force: Boolean) {
        data.catches.values.forEach { it.reset() }
        saveData(force)
    }

    override fun refreshGui() {
        updateGuiLines()
    }

    private fun counter(seaCreatureName: String): CatchCounterData {
        return data.catches.getOrPut(seaCreatureName) { CatchCounterData() }
    }

    private fun isSelected(trackable: TrackableSeaCreature): Boolean {
        return Overlays.seaCreatureCatchesTrackerCreatures.any { it.displayName == trackable.seaCreatureName }
    }

    private fun getRelevantSeaCreatures(worldName: String?): List<TrackableSeaCreature> {
        if (worldName.isNullOrEmpty()) return emptyList()
        return TrackableSeaCreatures.entries.filter { it.worlds.contains(worldName) && isSelected(it) }
    }

    private fun onSeaCreature(event: OwnSeaCreatureCaughtEvent) {
        if (!Overlays.seaCreatureCatchesTrackerOverlay || !WorldUtils.isInSkyblock()) return

        val relevant = getRelevantSeaCreatures(WorldUtils.getWorldName())
        if (relevant.isEmpty()) return

        val isInHotspot = relevant.any { it.requiresHotspot } && FishingHookUtils.wasFishingHookSubmergedInHotspotSecondsAgo(15)
        val zoneName = if (relevant.any { it.requiresZone != null }) WorldUtils.getZoneName() else null

        var isAnyChanged = false
        relevant.forEach { trackable ->
            if (trackable.onlyTypes.isNotEmpty() && trackable.onlyTypes.none { event.seaCreatureInfo.types.contains(it) }) return@forEach
            if (trackable.excludeTypes.isNotEmpty() && trackable.excludeTypes.any { event.seaCreatureInfo.types.contains(it) }) return@forEach
            if (trackable.requiresHotspot && !isInHotspot) return@forEach
            if (trackable.requiresZone != null && trackable.requiresZone != zoneName) return@forEach

            val counter = counter(trackable.seaCreatureName)
            if (event.seaCreatureName == trackable.seaCreatureName) {
                val seaCreatureInfo = SeaCreatures.allSeaCreatures.find { it.name == trackable.seaCreatureName }!!
                counter.updateAfterCatch(seaCreatureInfo.boldDisplayName)
            } else {
                counter.incrementCatches()
            }
            isAnyChanged = true
        }

        if (!isAnyChanged) return
        saveData()
        updateGuiLines()

        alertOnLongLordJawbusDryStreak(event, relevant)
    }

    // Alert every 1000 catches without Lord Jawbus, only on regular (non-tracked) catches
    private fun alertOnLongLordJawbusDryStreak(event: OwnSeaCreatureCaughtEvent, relevant: List<TrackableSeaCreature>) {
        if (WorldUtils.getWorldName() != WorldUtils.CRIMSON_ISLE) return
        if (relevant.any { it.seaCreatureName == event.seaCreatureName }) return
        val counter = data.catches[SeaCreatureNames.LORD_JAWBUS] ?: return
        if (counter.catchesSinceLast <= 0 || counter.catchesSinceLast % 1000 != 0) return

        val sound = when (General.soundMode) {
            SoundMode.MEME -> AlertUtils.SoundConfig.CustomSound(Sounds.FEESH_SAD_TROMBONE)
            SoundMode.NORMAL -> AlertUtils.SoundConfig.McSound()
            else -> null
        }
        AlertUtils.alert(
            title = AlertUtils.TitleConfig("", "${RED}No ${LIGHT_PURPLE}Lord Jawbus ${RED}for ${counter.catchesSinceLast} catches"),
            sound = sound,
            priority = AlertUtils.AlertPriority.LOW,
        )
        ChatUtils.sendLocalChat("${RED}${BOLD}Yikes! ${RESET}${RED}No ${LIGHT_PURPLE}Lord Jawbus ${RED}for ${counter.catchesSinceLast} catches...", true)
    }

    private fun onClientTick(@Suppress("UNUSED_PARAMETER") event: ClientTickEvent) {
        tickCounter++
        if (tickCounter < TICKS_PER_UPDATE) return
        tickCounter = 0

        updateGuiLines()
    }

    private fun isTrackerDisabled(): Boolean {
        if (!Overlays.seaCreatureCatchesTrackerOverlay || !WorldUtils.isInSkyblock()) return true
        val relevant = getRelevantSeaCreatures(WorldUtils.getWorldName())
        if (relevant.isEmpty()) return true
        if (PlayerUtils.isInTrophyArmor()) return true

        val wasFishing = FishingHookUtils.wasFishingHookSubmergedMinutesAgo(5)
        val wasFishingInHotspot = relevant.any { it.requiresHotspot } && FishingHookUtils.wasFishingHookSubmergedInHotspotSecondsAgo(300)
        if (!wasFishing && !wasFishingInHotspot) return true
        return false
    }

    private fun updateGuiLines() {
        gui.clearLines()

        if (isTrackerDisabled() || !hasData()) return

        val worldName = WorldUtils.getWorldName()
        val relevant = getRelevantSeaCreatures(worldName)
        val isInHotspot = FishingHookUtils.wasFishingHookSubmergedInHotspotSecondsAgo(15)
        val zoneName = WorldUtils.getZoneName()

        // Display order: hotspot creatures, then zone-specific, then the rest (matches old per-world trackers)
        val sorted = relevant.sortedWith(compareBy(
            { if (it.requiresHotspot) 0 else if (it.requiresZone != null) 1 else 2 },
            { TrackableSeaCreatures.entries.indexOf(it) }
        ))

        val lines = mutableListOf<LineInfo>()
        lines.add(LineInfo(baseTitle))

        sorted.forEach { trackable ->
            if (trackable.requiresHotspot && !isInHotspot) return@forEach
            if (trackable.requiresZone != null && trackable.requiresZone != zoneName) return@forEach

            val seaCreatureInfo = SeaCreatures.allSeaCreatures.find { it.name == trackable.seaCreatureName } ?: return@forEach
            lines.addAll(counter(trackable.seaCreatureName).getOverlayLines(seaCreatureInfo.displayName))
        }

        if (worldName == WorldUtils.JERRY_WORKSHOP) {
            val islandOpen = TabListAndScoreboardUtils.getLineAfter("Island open:")
            val islandClosesIn = TabListAndScoreboardUtils.getLineAfter("Island closes in:")
            if (!islandOpen.isNullOrEmpty()) {
                lines.add(LineInfo("${GRAY}Island open: ${WHITE}${islandOpen}"))
            } else if (!islandClosesIn.isNullOrEmpty()) {
                lines.add(LineInfo("${GRAY}Island closes in: ${WHITE}${islandClosesIn}"))
            }
        }

        gui.setLines(lines)
        gui.setButtons(listOf(getResetGuiButton { requestReset(false) }))
    }

    private fun onGameClosed(@Suppress("UNUSED_PARAMETER") event: GameClosedEvent) {
        if (Overlays.resetSeaCreatureCatchesTrackerOnGameClosed) {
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
}
