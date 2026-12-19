// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import dev.ajtn123.cozyui.svg.UiArt;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AbstractContainerScreen.class)
abstract class HighlightMixin {
    @Unique private static final Identifier cozyui$back = Identifier.withDefaultNamespace("container/slot_highlight_back");
    @Unique private static final Identifier cozyui$front = Identifier.withDefaultNamespace("container/slot_highlight_front");

    @WrapWithCondition(method = "extractSlotHighlightBack", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V"))
    private boolean cozyui$highlight(GuiGraphicsExtractor graphics, RenderPipeline pipeline, Identifier sprite,
                                     int x, int y, int width, int height) {
        if (!cozyui$back.equals(sprite) || width != 24 || height != 24) return true;
        // Center the 20-unit art in the native 24-unit draw region, behind the item.
        UiArt.SLOT_HOVER.draw(graphics, x + 2, y + 2);
        return false;
    }

    @WrapWithCondition(method = "extractSlotHighlightFront", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V"))
    private boolean cozyui$skipOverlay(GuiGraphicsExtractor graphics, RenderPipeline pipeline, Identifier sprite,
                                       int x, int y, int width, int height) {
        return !cozyui$front.equals(sprite) || width != 24 || height != 24;
    }
}
