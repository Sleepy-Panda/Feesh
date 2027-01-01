package com.github.sleepypanda.feesh.events.models

//#if MC >= 26.4
//$$ import net.fabricmc.fabric.api.client.rendering.v1.level.LevelSubmitContext
//#else
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext
//#endif

/*
 * Called from LevelRenderEvents.COLLECT_SUBMITS, while world features are submitted.
 * @param context The level render context for this frame.
 */
//#if MC >= 26.4
//$$ data class LevelCollectSubmitsEvent(val context: LevelSubmitContext)
//#else
data class LevelCollectSubmitsEvent(val context: LevelRenderContext)
//#endif
