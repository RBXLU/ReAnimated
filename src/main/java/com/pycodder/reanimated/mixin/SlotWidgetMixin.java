package com.pycodder.reanimated.mixin;

import com.pycodder.reanimated.anim.SlotHighlight;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Сдвигает ванильную подсветку слота к плавно едущей рамке ({@link SlotHighlight}). */
@Mixin(SlotWidget.class)
public abstract class SlotWidgetMixin extends AbstractWidget {

    @Shadow @Final private Slot slot;
    @Shadow @Final protected Minecraft minecraft;

    private SlotWidgetMixin(int x, int y, int width, int height, Component message) {
        super(x, y, width, height, message);
    }

    @Inject(method = "extractSlotHighlight", at = @At("HEAD"))
    private void reanimated$highlightHead(GuiGraphicsExtractor extractor, Identifier sprite, CallbackInfo ci) {
        // То же условие, при котором ваниль рисует подсветку: остальные слоты не трогаем.
        boolean keyboard = this.isFocused() && this.minecraft.getLastInputType().isKeyboard();
        if (!keyboard && !(this.isHovered() && this.slot.isHighlightable())) return;
        SlotHighlight.push(extractor, this.getX(), this.getY());
    }

    @Inject(method = "extractSlotHighlight", at = @At("RETURN"))
    private void reanimated$highlightTail(GuiGraphicsExtractor extractor, Identifier sprite, CallbackInfo ci) {
        SlotHighlight.pop(extractor);
    }
}
