package com.github.sleepypanda.feesh.features.overlays

import com.github.sleepypanda.feesh.features.overlays.base.TrackerViewMode
import com.github.sleepypanda.feesh.settings.categories.Overlays
import com.github.sleepypanda.feesh.utils.CommonUtils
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

        val match = SeaCreaturesTracker.getSourceObject(viewMode).catches.entries
            .filter { SeaCreaturesTracker.getKnownSeaCreatureInfo(it.key).name.contains(query, ignoreCase = true) }
            .maxByOrNull { it.value.amount + it.value.cocoonedAmount }
            ?: return null

        val seaCreatureInfo = SeaCreaturesTracker.getKnownSeaCreatureInfo(match.key) ?: return null
        val seaCreatureName = seaCreatureInfo.name
        val totalAmount = match.value.amount + match.value.cocoonedAmount
        val countStr = CommonUtils.formatNumberWithSpaces(totalAmount)
        val viewModeLabel = if (viewMode == TrackerViewMode.SESSION) "Session" else "Total"
        return "${seaCreatureName}: ${countStr}x [$viewModeLabel]"
    }
}
