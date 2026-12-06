package com.github.sleepypanda.feesh.features.alerts

import com.github.sleepypanda.feesh.FeeshMod
import com.github.sleepypanda.feesh.settings.categories.Alerts
import com.github.sleepypanda.feesh.utils.AlertUtils
import com.github.sleepypanda.feesh.utils.ChatUtils
import com.github.sleepypanda.feesh.utils.CommonUtils
import com.github.sleepypanda.feesh.utils.EntityUtils
import com.github.sleepypanda.feesh.utils.FishingHookUtils
import com.github.sleepypanda.feesh.utils.ItemUtils
import com.github.sleepypanda.feesh.utils.WorldUtils
import com.github.sleepypanda.feesh.utils.enums.ColorCodes.*
import com.github.sleepypanda.feesh.events.EventBus
import com.github.sleepypanda.feesh.events.models.ClientTickEvent
import com.github.sleepypanda.feesh.events.models.WorldChangedEvent
import java.util.Date
import net.minecraft.world.item.ItemStack

object FishingWithWrongToolAlert {
    private var tickCounter = 0
    private var trackedHookId: Int? = null
    private var submergedSince: Date? = null
    private var hasAlertedForCurrentCast = false

    private const val TICKS_PER_CHECK = 10
    private const val SUBMERGED_THRESHOLD_MS = 3_000L

    fun init() {
        EventBus.subscribe(ClientTickEvent::class, ::onClientTick)
        EventBus.subscribe(WorldChangedEvent::class, ::onWorldChanged)
    }

    private fun onWorldChanged(@Suppress("UNUSED_PARAMETER") event: WorldChangedEvent) {
        reset()
    }

    private fun reset() {
        trackedHookId = null
        submergedSince = null
        hasAlertedForCurrentCast = false
    }

    private fun onClientTick(@Suppress("UNUSED_PARAMETER") event: ClientTickEvent) {
        if (!Alerts.alertOnFishingWithWrongTool || !WorldUtils.isInSkyblock() || !WorldUtils.isInFishingWorld()) return

        tickCounter++
        if (tickCounter < TICKS_PER_CHECK) return
        tickCounter = 0

        checkAndAlertOnFishingWithWrongTool()
    }

    private fun checkAndAlertOnFishingWithWrongTool() {
        if (!Alerts.alertOnFishingWithWrongTool || !WorldUtils.isInSkyblock() || !WorldUtils.isInFishingWorld()) return

        CommonUtils.runWithCatching("Failed to check and alert on fishing with a wrong tool") {
            val player = FeeshMod.mc.player ?: return
            val wrongToolName = getNonFishingToolName(player.mainHandItem) ?: run {
                reset()
                return
            }

            val fishingHook = EntityUtils.getPlayersFishingHookEntity() ?: run {
                reset()
                return
            }

            if (trackedHookId != fishingHook.id) {
                trackedHookId = fishingHook.id
                submergedSince = null
                hasAlertedForCurrentCast = false
            }

            if (!FishingHookUtils.isFishingHookInFluid(fishingHook)) {
                submergedSince = null
                return
            }

            val since = submergedSince ?: Date().also { submergedSince = it }
            if (hasAlertedForCurrentCast) return
            if (Date().time - since.time < SUBMERGED_THRESHOLD_MS) return

            hasAlertedForCurrentCast = true

            AlertUtils.alert(
                title = AlertUtils.TitleConfig("${RED}Wrong fishing tool!"),
                sound = AlertUtils.SoundConfig.McSound(),
            )
            ChatUtils.sendLocalChat("${RED}You tried to fish with a ${wrongToolName}!")
        }
    }

    /**
     * Returns the display name of the held tool if it looks like a fishing rod but cannot be used for fishing (e.g. Grappling Hook), or null otherwise.
     */
    private fun getNonFishingToolName(heldItem: ItemStack): String? {
        if (ItemUtils.isGrapplingHook(heldItem)) return "Grappling Hook"
        return null
    }
}
