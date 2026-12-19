// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import dev.ajtn123.cozyui.svg.CraftingArt;
import dev.ajtn123.cozyui.svg.UiArt;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.CrafterScreen;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(CrafterScreen.class)
abstract class CrafterIndicatorsMixin {
    @WrapWithCondition(method = "extractDisabledSlot", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V"))
    private boolean cozyui$disabledSlot(GuiGraphicsExtractor graphics, RenderPipeline pipeline, Identifier sprite,
                                        int x, int y, int width, int height) {
        if (width != 18 || height != 18 || !sprite.getNamespace().equals("minecraft")
                || !sprite.getPath().equals("container/crafter/disabled_slot")) return true;
        UiArt.CRAFTER_DISABLED_SLOT.draw(graphics, x, y);
        return false;
    }

    @WrapWithCondition(method = "extractRedstone", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V"))
    private boolean cozyui$redstoneArrow(GuiGraphicsExtractor graphics, RenderPipeline pipeline, Identifier sprite,
                                         int x, int y, int width, int height) {
        if (width != 16 || height != 16 || !sprite.getNamespace().equals("minecraft")) return true;
        switch (sprite.getPath()) {
            case "container/crafter/powered_redstone" -> CraftingArt.drawArrow(graphics, x + 8, y + 8, 0xffa42627);
            case "container/crafter/unpowered_redstone" -> CraftingArt.drawArrow(graphics, x + 8, y + 8, 0xff594648);
            default -> { return true; }
        }
        return false;
    }
}
