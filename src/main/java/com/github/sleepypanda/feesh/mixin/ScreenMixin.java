package com.github.sleepypanda.feesh.mixin;

import com.github.sleepypanda.feesh.events.EventBus;
import com.github.sleepypanda.feesh.events.models.ScreenAfterBackgroundRenderEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Screen.class)
public class ScreenMixin {
    @Inject(method = "extractBackground", at = @At("RETURN"))
    //#if MC >= 26.4
    //$$ private void feesh$onRenderBackgroundReturn(GuiGraphicsExtractor drawContext, CallbackInfo ci) {
    //#else
    private void feesh$onRenderBackgroundReturn(
        GuiGraphicsExtractor drawContext,
        int mouseX,
        int mouseY,
        float delta,
        CallbackInfo ci
    ) {
    //#endif
        Screen screen = (Screen)(Object)this;
        // Only publish event for InventoryScreen
        if (screen instanceof InventoryScreen) {
            Minecraft client = Minecraft.getInstance();
            //#if MC >= 26.4
            //$$ int mouseX = drawContext.mouseX();
            //$$ int mouseY = drawContext.mouseY();
            //$$ float delta = drawContext.partialTicks();
            //#endif
            EventBus.INSTANCE.publish(new ScreenAfterBackgroundRenderEvent(drawContext, client.font, client, screen, mouseX, mouseY, delta));
        }
    }
}
