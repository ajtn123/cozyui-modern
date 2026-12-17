// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.mixin;

import dev.ajtn123.cozyui.ChestPanel;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractContainerScreen.class)
abstract class HighlightMixin {
    @Shadow protected Slot hoveredSlot;

    @Inject(method = "extractSlotHighlightBack", at = @At("HEAD"), cancellable = true)
    private void cozyui$highlight(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        if (!ChestPanel.supports(this)) return;
        if (hoveredSlot != null && hoveredSlot.isHighlightable())
            ChestPanel.highlight(graphics, hoveredSlot.x, hoveredSlot.y);
        ci.cancel();
    }

    @Inject(method = "extractSlotHighlightFront", at = @At("HEAD"), cancellable = true)
    private void cozyui$skipOverlay(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        if (ChestPanel.supports(this)) ci.cancel();
    }
}
