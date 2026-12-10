package com.pycodder.reanimated.mixin;

import net.minecraft.world.item.CreativeModeTab;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Вкладка креатива за кнопкой: класс-обёртка приватный, поэтому через аксессор. */
@Mixin(targets = "net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen$CreativeModeTabAdapter")
public interface CreativeTabAdapterAccessor {
    @Accessor("tab")
    CreativeModeTab reanimated$tab();
}
