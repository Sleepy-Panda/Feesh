
package com.github.sleepypanda.feesh.mixin;

import com.github.sleepypanda.feesh.events.EventBus;
import com.github.sleepypanda.feesh.events.models.GameRenderEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Hud;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Hud.class)
public class GuiMixin {
    // Lets to draw custom content UNDER TabList and the rest of the HUD.
    //#if MC >= 26.4
    //$$ @Inject(method = "extractRenderState", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/PlayerTabOverlay;extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V", shift = At.Shift.BEFORE))
    //$$ private void feesh$onRenderInGameHudBeforePlayerList(GuiGraphicsExtractor drawContext, CallbackInfo ci) {
    //#else
    @Inject(method = "extractRenderState", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Hud;extractTabList(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/DeltaTracker;)V", shift = At.Shift.BEFORE))
    private void feesh$onRenderInGameHudBeforePlayerList(
        GuiGraphicsExtractor drawContext,
        DeltaTracker renderTickCounter,
        CallbackInfo ci
    ) {
    //#endif
        Minecraft client = Minecraft.getInstance();
        //#if MC >= 26.4
        //$$ DeltaTracker renderTickCounter = drawContext.deltaTracker();
        //#endif
        EventBus.INSTANCE.publish(new GameRenderEvent(drawContext, client.font, client, renderTickCounter));
    }
}
