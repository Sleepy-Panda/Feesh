package com.github.sleepypanda.feesh.events.publishers

import com.github.sleepypanda.feesh.events.EventBus
import com.github.sleepypanda.feesh.events.models.ChatCancellableEvent
import com.github.sleepypanda.feesh.events.models.DoubledOrDeletedCancellableChatEvent
import com.github.sleepypanda.feesh.events.models.RareDropGamblingOutcome
import com.github.sleepypanda.feesh.utils.ChatUtils.removeFormatting
import com.github.sleepypanda.feesh.utils.CommonUtils
import com.github.sleepypanda.feesh.utils.WorldUtils

const val DOUBLED_MESSAGE_PREFIX = "JACKPOT!"
const val DELETED_MESSAGE_PREFIX = "WOMP WOMP!"

object DoubledOrDeletedChatPublisher {
    // WOMP WOMP! You just DELETED a Isopod Husk!
    // WOMP WOMP! You just DELETED a Prismarine Crystals x32!
    // WOMP WOMP! You just DELETED a Enchanted Book (Flash I)!
    // §c§lWOMP WOMP! §eYou just §c§lDELETED §ea §fWalker Scute§e!
    private val DROP_DELETED_PATTERN = Regex(
        "^(?:§.)*$DELETED_MESSAGE_PREFIX (?:§.)*You just (?:§.)*DELETED (?:(?:§.)*(?:a|an) )?(?<item>.+?)(?: (?:§.)*x(?<count>\\d+))?(?:§.)*!$"
    )

    // JACKPOT! You just DOUBLED a [Lvl 1] Flying Fish!
    // JACKPOT! You just DOUBLED a Enchanted Raw Cod x8!
    // JACKPOT! You just DOUBLED a Enchanted Book (Prosperity I)!
    // JACKPOT! You just DOUBLED a Enchanted Book (Piscary VI)!
    // §a§lJACKPOT! §eYou just §a§lDOUBLED §ea §5Wilted Rose §8x2§e!
    private val DROP_DOUBLED_PATTERN = Regex(
        "^(?:§.)*$DOUBLED_MESSAGE_PREFIX (?:§.)*You just (?:§.)*DOUBLED (?:(?:§.)*(?:a|an) )?(?<item>.+?)(?: (?:§.)*x(?<count>\\d+))?(?:§.)*!$"
    )

    fun init() {
        EventBus.subscribe(ChatCancellableEvent::class, ::onChat)
    }

    private fun onChat(event: ChatCancellableEvent) {
        if (!WorldUtils.isInSkyblock()) return

        CommonUtils.runWithCatching("Failed to publish High Class Archfiend Helmet doubled/deleted event.") {
            if (!event.unformattedText.startsWith(DOUBLED_MESSAGE_PREFIX) && !event.unformattedText.startsWith(DELETED_MESSAGE_PREFIX)) {
                return@onChat
            }

            val doubledMatch = DROP_DOUBLED_PATTERN.matchEntire(event.formattedText)
            val deletedMatch = if (doubledMatch == null) DROP_DELETED_PATTERN.matchEntire(event.formattedText) else null
            val match = doubledMatch ?: deletedMatch ?: return@runWithCatching
            
            val itemDisplayName = match.groups["item"]?.value ?: return@runWithCatching
            val itemName = itemDisplayName.removeFormatting()
            if (itemName.isBlank()) return@runWithCatching

            val gamblingOutcome = if (doubledMatch != null) RareDropGamblingOutcome.DOUBLED else RareDropGamblingOutcome.DELETED
            
            EventBus.publish(
                DoubledOrDeletedCancellableChatEvent(
                    gamblingOutcome = gamblingOutcome,
                    itemName = itemName,
                    itemDisplayName = itemDisplayName,
                    count = match.groups["count"]?.value?.toIntOrNull() ?: 1,
                    chatEvent = event,
                )
            )
        }
    }
}
