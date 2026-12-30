package com.github.sleepypanda.feesh.events.models

import com.github.sleepypanda.feesh.utils.enums.GameMode

/*
 * Fired when the Skyblock game mode (Main / Alpha / Bingo) changes.
 */
class GameModeChangedEvent(val mode: GameMode)
