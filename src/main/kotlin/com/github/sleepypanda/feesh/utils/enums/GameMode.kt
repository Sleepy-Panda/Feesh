package com.github.sleepypanda.feesh.utils.enums

/**
 * Skyblock game mode the player is currently in.
 * MAIN - regular gamemode, ALPHA - Alpha network, BINGO - Bingo game mode.
 */
enum class GameMode(val fileName: String) {
    MAIN("data.json"),
    ALPHA("data-alpha.json"),
    BINGO("data-bingo.json")
}
