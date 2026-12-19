// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import dev.ajtn123.cozyui.svg.InsetPanelArt;
import dev.ajtn123.cozyui.svg.UiArt;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientBundleTooltip;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ClientBundleTooltip.class)
abstract class BundleTooltipMixin {
    @WrapWithCondition(method = "extractSlot", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V"))
    private boolean cozyui$slot(GuiGraphicsExtractor graphics, RenderPipeline pipeline, Identifier sprite, int x, int y, int width, int height) {
        if (!sprite.getNamespace().equals("minecraft") || width != 24 || height != 24) return true;
        if (sprite.getPath().equals("container/bundle/slot_highlight_front")) return false;
        var art = switch (sprite.getPath()) {
            case "container/bundle/slot_background" -> UiArt.BUNDLE_SLOT;
            case "container/bundle/slot_highlight_back" -> UiArt.BUNDLE_SLOT_SELECTED;
            default -> null;
        };
        if (art == null) return true;
        art.draw(graphics, x - 1, y - 1);
        return false;
    }

    @WrapWithCondition(method = "extractProgressbar", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V"))
    private static boolean cozyui$fullness(GuiGraphicsExtractor graphics, RenderPipeline pipeline, Identifier sprite,
                                           int x, int y, int width, int height, @Share("fullness") LocalBooleanRef fullness) {
        if (!sprite.getNamespace().equals("minecraft") || height != 13) return true;
        String path = sprite.getPath();
        if (path.equals("container/bundle/bundle_progressbar_border")) return !fullness.get() || width != 96;
        var fill = switch (path) {
            case "container/bundle/bundle_progressbar_fill" -> InsetPanelArt.BUNDLE_FILL;
            case "container/bundle/bundle_progressbar_full" -> InsetPanelArt.BUNDLE_FULL;
            default -> null;
        };
        if (fill == null || width < 0 || width > 94) return true;
        // Keep the native origin and width. Submit the fill as geometry, not a screen-aligned
        // scissor, so both layers follow the tooltip's fractional movement together.
        boolean trackDrawn = UiArt.BUNDLE_TRACK.draw(graphics, x - 2, y - 1);
        if (trackDrawn && width > 0) fill.draw(graphics, x - 1, y - 1, width + 2, height + 2);
        fullness.set(true);
        return false;
    }
}
