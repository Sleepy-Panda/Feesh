package com.github.sleepypanda.feesh.utils

import net.minecraft.client.Minecraft
import net.minecraft.client.gui.screens.Screen

fun Minecraft.getScreenCompat(): Screen? {
    return gui.screen()
}

fun Minecraft.setScreenCompat(screen: Screen?) {
    if (screen == null) gui.setScreen(null) else setScreenAndShow(screen)
}

fun openUriCompat(url: String) {
    //#if MC >= 26.3
    //$$ com.mojang.blaze3d.Blaze3D.openUri(java.net.URI.create(url))
    //#else
    net.minecraft.util.Util.getPlatform().openUri(url)
    //#endif
}

fun openPathCompat(path: java.nio.file.Path) {
    //#if MC >= 26.3
    //$$ com.mojang.blaze3d.Blaze3D.openPath(path)
    //#else
    net.minecraft.util.Util.getPlatform().openUri(path.toUri().toString())
    //#endif
}
