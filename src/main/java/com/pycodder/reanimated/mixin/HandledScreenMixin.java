package com.pycodder.reanimated.mixin;

import com.pycodder.reanimated.anim.SlotHighlight;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Контейнерные экраны (Minecraft 26.x). Сам выезд/масштаб панели делает ScreenMixin
 * (общая обёртка), а блюр остаётся на месте (встречный трансформ в extractBackground).
 * Здесь — границы панели для других миксинов и кадр плавной подсветки слота
 * ({@link SlotHighlight}).
 */
@Mixin(AbstractContainerScreen.class)
public abstract class HandledScreenMixin implements com.pycodder.reanimated.anim.PanelBounds {

    @Shadow protected int leftPos;
    @Shadow protected int topPos;
    @Shadow protected int imageWidth;
    @Shadow protected int imageHeight;

    @Override
    public int reanimated$panelLeft() {
        return this.leftPos;
    }

    @Override
    public int reanimated$panelTop() {
        return this.topPos;
    }

    @Override
    public int reanimated$panelBottom() {
        return this.topPos + this.imageHeight;
    }
    @Shadow protected abstract SlotWidget getHoveredSlot();
    @Shadow protected abstract SlotWidget getFocusedSlotWidget();

    @Inject(method = "extractSlots", at = @At("HEAD"))
    private void reanimated$slotsHead(GuiGraphicsExtractor extractor, CallbackInfo ci) {
        SlotHighlight.begin(this, this.getHoveredSlot() != null || this.getFocusedSlotWidget() != null);
    }

    @Inject(method = "extractSlots", at = @At("RETURN"))
    private void reanimated$slotsTail(GuiGraphicsExtractor extractor, CallbackInfo ci) {
        SlotHighlight.end();
    }
}
