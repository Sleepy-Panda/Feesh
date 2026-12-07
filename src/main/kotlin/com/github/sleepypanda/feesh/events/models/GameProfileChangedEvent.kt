package com.github.sleepypanda.feesh.events.models

import com.github.sleepypanda.feesh.utils.enums.GameProfile

/*
 * Called when the confirmed Skyblock game profile (Main / Alpha / Bingo) changes.
 * Not fired while the profile state is unknown (e.g. right after a world change, before the scoreboard is readable).
 */
class GameProfileChangedEvent(val profile: GameProfile)
