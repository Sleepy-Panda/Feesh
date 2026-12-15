package com.github.sleepypanda.feesh.features.overlays

import com.github.sleepypanda.feesh.constants.SeaCreatureNames
import com.github.sleepypanda.feesh.constants.SeaCreatures
import com.github.sleepypanda.feesh.utils.CommonUtils
import com.github.sleepypanda.feesh.utils.WorldUtils
import com.github.sleepypanda.feesh.utils.PlayerUtils
import com.github.sleepypanda.feesh.utils.FishingHookUtils
import com.github.sleepypanda.feesh.utils.enums.ColorCodes.*
import com.github.sleepypanda.feesh.utils.enums.FormattingCodes.*
import com.github.sleepypanda.feesh.events.EventBus
import com.github.sleepypanda.feesh.events.models.ClientTickEvent
import com.github.sleepypanda.feesh.events.models.GameClosedEvent
import com.github.sleepypanda.feesh.events.models.OwnSeaCreatureCaughtEvent
import com.github.sleepypanda.feesh.utils.gui.FeeshGui
import com.github.sleepypanda.feesh.utils.gui.LineInfo
import com.github.sleepypanda.feesh.settings.categories.Overlays
import com.github.sleepypanda.feesh.utils.data.PersistentDataManager
import com.github.sleepypanda.feesh.features.overlays.base.IResettableTracker

object HubTracker : IResettableTracker {
    data class HubTrackerData(
        val hubGuardian: CatchCounterData = CatchCounterData(),
        val waterHydra: CatchCounterData = CatchCounterData()
    )

    const val RESET_COMMAND = "feeshResetHubTracker"

    override val trackerName = "Hub tracker"
    override val resetCommand = RESET_COMMAND

    private const val TICKS_PER_UPDATE = 20

    private val data: HubTrackerData
        get() = PersistentDataManager.feeshData.hubTracker
    private var tickCounter = 0

    private val baseTitle = "${AQUA}${BOLD}${trackerName}"
    private val hubGuardian = SeaCreatures.allSeaCreatures.find { it.name == SeaCreatureNames.HUB_GUARDIAN }!!
    private val waterHydra = SeaCreatures.allSeaCreatures.find { it.name == SeaCreatureNames.WATER_HYDRA }!!

    private val gui = FeeshGui()
        .setCoordsDataKey("hubTracker")
        .setClickable(true)
        .setSampleLines(listOf(
            baseTitle,
            "${hubGuardian.displayName}${GRAY}: ${WHITE}200 ${GRAY}catches ago ${DARK_GRAY}(${GRAY}avg: ${WHITE}75${DARK_GRAY})",
            "${GRAY}Last on: ${WHITE}10m ago",
            "${waterHydra.displayName}${GRAY}: ${WHITE}750 ${GRAY}catches ago ${DARK_GRAY}(${GRAY}avg: ${WHITE}350${DARK_GRAY})",
            "${GRAY}Last on: ${WHITE}35m ago"
        ))
        .setSettingsKey { Overlays.hubTrackerOverlay }
        .setApplyCustomStyleKey { Overlays.hubTrackerCustomStyle }
        .setCondition {
            isTrackerVisible()
        }

    fun init() {
        registerResetCommand()
        EventBus.subscribe(OwnSeaCreatureCaughtEvent::class, ::onSeaCreature)
        EventBus.subscribe(ClientTickEvent::class, ::onClientTick)
        EventBus.subscribe(GameClosedEvent::class, ::onGameClosed)
    }

    override fun hasData(): Boolean {
        return data.hubGuardian.hasData() || data.waterHydra.hasData()
    }

    override fun resetData(force: Boolean) {
        data.hubGuardian.reset()
        data.waterHydra.reset()
        saveData(force)
    }

    override fun refreshGui() {
        updateGuiLines()
    }

    private fun onGameClosed(@Suppress("UNUSED_PARAMETER") event: GameClosedEvent) {
        if (Overlays.resetHubTrackerOnGameClosed) {
            resetOnGameClosed()
        }
    }

    private fun onClientTick(@Suppress("UNUSED_PARAMETER") event: ClientTickEvent) {
        tickCounter++
        if (tickCounter < TICKS_PER_UPDATE) return
        tickCounter = 0

        CommonUtils.runWithCatching("Failed to update $trackerName GUI lines") {
            updateGuiLines()
        }
    }

    private fun onSeaCreature(event: OwnSeaCreatureCaughtEvent) {
        if (!Overlays.hubTrackerOverlay || !WorldUtils.isInSkyblock() || WorldUtils.getWorldName() != WorldUtils.HUB) return

        fun onHubGuardian() {
            data.hubGuardian.updateAfterCatch(hubGuardian.boldDisplayName)
            data.waterHydra.incrementCatches()
            saveData()
            updateGuiLines()
        }
    
        fun onWaterHydra() {
            data.waterHydra.updateAfterCatch(waterHydra.boldDisplayName)
            data.hubGuardian.incrementCatches()
            saveData()
            updateGuiLines()
        }
    
        fun onOtherSeaCreature() {
            data.hubGuardian.incrementCatches()
            data.waterHydra.incrementCatches()
            saveData()
            updateGuiLines()
        }

        CommonUtils.runWithCatching("Failed to track sea creature catch in $trackerName") {
            when (event.seaCreatureName) {
                hubGuardian.name -> onHubGuardian()
                waterHydra.name -> onWaterHydra()
                else -> onOtherSeaCreature()
            }
        }
    }

    private fun isTrackerVisible(): Boolean {
        if (!Overlays.hubTrackerOverlay || !WorldUtils.isInSkyblock() || WorldUtils.getWorldName() != WorldUtils.HUB) return false
        if (!FishingHookUtils.wasFishingHookSubmergedMinutesAgo(5)) return false
        if (PlayerUtils.isInTrophyArmor()) return false
        return true
    }

    private fun updateGuiLines() {
        gui.clearLines()

        if (!isTrackerVisible() || !hasData()) return

        val lines = mutableListOf<LineInfo>()
        lines.add(LineInfo(baseTitle))
        lines.addAll(data.hubGuardian.getOverlayLines(hubGuardian.displayName))
        lines.addAll(data.waterHydra.getOverlayLines(waterHydra.displayName))

        gui.setLines(lines)
        gui.setButtons(listOf(getResetGuiButton { requestReset(false) }))
    }

    private fun saveData(force: Boolean = false) {
        if (force) {
            PersistentDataManager.forceSaveFeeshDataToFileSync()
        } else {
            PersistentDataManager.saveFeeshDataToFileAsync()
        }
    }
}
