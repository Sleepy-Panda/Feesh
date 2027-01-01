package com.github.sleepypanda.feesh.features.overlays

import com.github.sleepypanda.feesh.features.overlays.base.TrackerViewMode
import com.github.sleepypanda.feesh.settings.categories.Overlays
import com.github.sleepypanda.feesh.utils.WorldUtils

object SeaCreaturesTrackerPartyCommands {
    fun getDoubleHookChanceChatMessage(): String? {
        if (!Overlays.seaCreaturesTrackerOverlay || !WorldUtils.isInSkyblock()) return null

        val sourceObj = SeaCreaturesTracker.getSourceObject(TrackerViewMode.SESSION)
        if (sourceObj.catches.isEmpty() || sourceObj.totalCount <= 0) return null

        val totalInfo = SeaCreaturesTracker.getTotalLineInfo(sourceObj)
        return "DHC for All SC: ${totalInfo.allDoubleHookPercentFormatted}, Rare SC: ${totalInfo.rareDoubleHookPercentFormatted} [Session]"
    }

    fun getSeaCreatureChatMessage(viewMode: TrackerViewMode, query: String): String? {
        if (!Overlays.seaCreaturesTrackerOverlay || !WorldUtils.isInSkyblock()) return null
        if (query.isBlank()) return null

        val sourceObj = SeaCreaturesTracker.getSourceObject(viewMode)
        val match = SeaCreaturesTracker.getSeaCreatureEntriesInfo(sourceObj)
            .filter { it.seaCreatureInfo.name.contains(query, ignoreCase = true) }
            .maxByOrNull { it.totalAmount }
            ?: return null

        val viewModeLabel = if (viewMode == TrackerViewMode.SESSION) "Session" else "Total"
        return "${match.seaCreatureInfo.name}: ${match.totalAmountFormatted}x [$viewModeLabel]"
    }
}
