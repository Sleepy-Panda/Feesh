package com.github.sleepypanda.feesh.settings.models

import com.github.sleepypanda.feesh.features.overlays.base.IResettableTracker
import com.github.sleepypanda.feesh.features.overlays.base.IResettableViewModeTracker
import com.github.sleepypanda.feesh.features.overlays.FishingProfitTracker
import com.github.sleepypanda.feesh.features.overlays.MagmaCoreFishingTracker
import com.github.sleepypanda.feesh.features.overlays.EfficiencyTracker
import com.github.sleepypanda.feesh.features.overlays.SeaCreaturesTracker
import com.github.sleepypanda.feesh.features.overlays.SeaCreatureCatchesTracker
import com.github.sleepypanda.feesh.features.overlays.RareDropsTracker
import com.github.sleepypanda.feesh.features.overlays.TreasureFishingTracker

enum class BulkResettableTrackerTypes(
    val displayName: String,
    val isEnabledByDefault: Boolean = false,
    val hasSessionMode: Boolean = false,
    val resettableTracker: IResettableTracker? = null,
    val resettableViewModeTracker: IResettableViewModeTracker? = null,
) {
    SEA_CREATURES_TRACKER("Sea creatures tracker", isEnabledByDefault = true, hasSessionMode = true, resettableViewModeTracker = SeaCreaturesTracker),
    FISHING_PROFIT_TRACKER("Fishing profit tracker", isEnabledByDefault = true, hasSessionMode = true, resettableViewModeTracker = FishingProfitTracker),
    EFFICIENCY_TRACKER("Efficiency tracker", isEnabledByDefault = true, resettableTracker = EfficiencyTracker),
    SEA_CREATURE_CATCHES_TRACKER("Sea creature catches tracker", resettableTracker = SeaCreatureCatchesTracker),
    RARE_DROPS_TRACKER("Rare drops tracker", resettableTracker = RareDropsTracker),
    TREASURE_FISHING_TRACKER("Treasure fishing tracker", hasSessionMode = true, resettableViewModeTracker = TreasureFishingTracker),
    MAGMA_CORE_FISHING_TRACKER("Magma Core fishing tracker", hasSessionMode = true, resettableViewModeTracker = MagmaCoreFishingTracker);

    override fun toString(): String = displayName
}
