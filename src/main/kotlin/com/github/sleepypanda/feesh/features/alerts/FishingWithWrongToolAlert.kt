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

object FishingWithWrongToolAlert {
    private var tickCounter = 0
    private var submergedHookId: Int? = null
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
            val wrongToolName = ItemUtils.isFishingRodLikeItem(player.mainHandItem) ?: run {
                reset()
                return
            }

            val fishingHook = EntityUtils.getPlayersFishingHookEntity() ?: run {
                reset()
                return
            }

            if (submergedHookId != fishingHook.id) { // New alert on recast
                submergedHookId = fishingHook.id
                submergedSince = null
                hasAlertedForCurrentCast = false
            }

            if (!FishingHookUtils.isFishingHookInFluid(fishingHook)) {
                submergedSince = null
                return
            }

            if (hasAlertedForCurrentCast) return

            if (submergedSince == null) {
                submergedSince = Date()
                return
            }
            if (Date().time - submergedSince!!.time < SUBMERGED_THRESHOLD_MS) return

            hasAlertedForCurrentCast = true

            AlertUtils.alert(
                title = AlertUtils.TitleConfig("${RED}Wrong fishing tool!"),
                sound = AlertUtils.SoundConfig.McSound(),
            )
            ChatUtils.sendLocalChat("${RED}You tried to fish with a ${wrongToolName}!", true)
        }
    }

    private fun reset() {
        submergedHookId = null
        submergedSince = null
        hasAlertedForCurrentCast = false
    }
}
