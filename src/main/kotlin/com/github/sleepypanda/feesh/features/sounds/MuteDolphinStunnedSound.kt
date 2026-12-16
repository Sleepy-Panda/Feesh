package com.github.sleepypanda.feesh.features.sounds

import com.github.sleepypanda.feesh.settings.categories.WorldRendering
import com.github.sleepypanda.feesh.utils.WorldUtils
import net.minecraft.resources.Identifier

object MuteDolphinStunnedSound {
    private val mutedPitchRange = 1.5f..2.0f

    @JvmStatic
    fun shouldCancel(soundId: Identifier?, volume: Float, pitch: Float): Boolean {
        if (!WorldRendering.muteDolphinStunnedSound) return false
        if (!WorldUtils.isInSkyblock() || !WorldUtils.isInFishingWorld()) return false
        if (soundId == null || soundId.namespace != "minecraft" || soundId.path != "entity.parrot.ambient") return false
        if (pitch !in mutedPitchRange) return false

        return true
    }
}
