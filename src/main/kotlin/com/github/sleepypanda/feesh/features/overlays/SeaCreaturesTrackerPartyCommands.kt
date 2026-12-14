package com.github.sleepypanda.feesh.features.overlays

import com.github.sleepypanda.feesh.features.overlays.base.TrackerViewMode
import com.github.sleepypanda.feesh.settings.categories.Overlays
import com.github.sleepypanda.feesh.settings.categories.SeaCreaturesTrackerDisplayMode
import com.github.sleepypanda.feesh.utils.WorldUtils

object SeaCreaturesTrackerPartyCommands {
    fun getDoubleHookChanceChatMessage(): String? {
        if (!Overlays.seaCreaturesTrackerOverlay || !WorldUtils.isInSkyblock()) return null

        val sourceObj = SeaCreaturesTracker.getSourceObject(TrackerViewMode.SESSION)
        if (sourceObj.catches.isEmpty() || sourceObj.totalCount <= 0) return null

        val totalInfo = SeaCreaturesTracker.getTotalLineInfo(sourceObj)
        val seaCreaturesFilterLabel = when (Overlays.seaCreaturesTrackerMode) {
            SeaCreaturesTrackerDisplayMode.ALL -> "All"
            SeaCreaturesTrackerDisplayMode.ONLY_RARE -> "Rare"
        }
        return "DHC for All mobs: ${totalInfo.allDoubleHookPercentFormatted}%, Rare mobs: ${totalInfo.rareDoubleHookPercentFormatted}% [Session]"
    }
}
