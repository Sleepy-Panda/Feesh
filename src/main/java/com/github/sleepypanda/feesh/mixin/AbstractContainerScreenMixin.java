package com.github.sleepypanda.feesh.mixin;

import com.github.sleepypanda.feesh.events.EventBus;
import com.github.sleepypanda.feesh.events.models.AfterSlotRenderedEvent;
import com.github.sleepypanda.feesh.events.models.BeforeSlotRenderedEvent;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;
//#if MC >= 26.4
//$$ import net.minecraft.client.Minecraft;
//$$ import net.minecraft.client.gui.components.inventory.SlotWidget;
//#endif
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//#if MC >= 26.4
//$$ @Mixin(SlotWidget.class)
//#else
@Mixin(AbstractContainerScreen.class)
//#endif
public abstract class AbstractContainerScreenMixin {

    //#if MC >= 26.4
    //$$ @Inject(method = "extractWidgetRenderState", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;item(Lnet/minecraft/world/item/ItemStack;III)V"), require = 1)
    //$$ private void feesh$onSlotBeforeItemDrawn(GuiGraphicsExtractor context, CallbackInfo ci) {
    //$$     SlotWidget widget = (SlotWidget) (Object) this;
    //$$     if (Minecraft.getInstance().gui.screen() instanceof AbstractContainerScreen<?> screen) {
    //$$         EventBus.INSTANCE.publish(new BeforeSlotRenderedEvent(context, widget.slot(), screen, widget.getX() + 1, widget.getY() + 1));
    //$$     }
    //$$ }
    //#else
    @Inject(method = "extractSlot(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/world/inventory/Slot;II)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;item(Lnet/minecraft/world/item/ItemStack;III)V"), require = 1)
    private void feesh$onSlotBeforeItemDrawn(GuiGraphicsExtractor context, Slot slot, int x, int y, CallbackInfo ci) {
        AbstractContainerScreen<?> screen = (AbstractContainerScreen<?>) (Object) this;
        EventBus.INSTANCE.publish(new BeforeSlotRenderedEvent(context, slot, screen, slot.x, slot.y));
    }
    //#endif

    //#if MC >= 26.4
    //$$ @Inject(method = "extractWidgetRenderState", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;itemDecorations(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;IILjava/lang/String;)V"), require = 1)
    //$$ private void feesh$onSlotAfterItemDrawn(GuiGraphicsExtractor context, CallbackInfo ci) {
    //$$     SlotWidget widget = (SlotWidget) (Object) this;
    //$$     if (Minecraft.getInstance().gui.screen() instanceof AbstractContainerScreen<?> screen) {
    //$$         EventBus.INSTANCE.publish(new AfterSlotRenderedEvent(context, widget.slot(), screen, widget.getX() + 1, widget.getY() + 1));
    //$$     }
    //$$ }
    //#else
    @Inject(method = "extractSlot(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/world/inventory/Slot;II)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;itemDecorations(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;IILjava/lang/String;)V"), require = 1)
    private void feesh$onSlotAfterItemDrawn(GuiGraphicsExtractor context, Slot slot, int x, int y, CallbackInfo ci) {
        AbstractContainerScreen<?> screen = (AbstractContainerScreen<?>) (Object) this;
        EventBus.INSTANCE.publish(new AfterSlotRenderedEvent(context, slot, screen, slot.x, slot.y));
    }
    //#endif
}
