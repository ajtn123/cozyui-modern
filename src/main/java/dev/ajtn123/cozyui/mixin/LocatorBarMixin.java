// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import dev.ajtn123.cozyui.svg.UiArt;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.contextualbar.LocatorBarRenderer;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LocatorBarRenderer.class)
abstract class LocatorBarMixin {
    @WrapWithCondition(method = {"extractBackground", "lambda$extractRenderState$1"}, at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V"))
    private boolean cozyui$trackOrArrow(GuiGraphicsExtractor graphics, RenderPipeline pipeline, Identifier sprite,
                                        int x, int y, int width, int height) {
        if (!sprite.getNamespace().equals("minecraft")) return true;
        UiArt art = switch (sprite.getPath()) {
            case "hud/locator_bar_background" -> UiArt.LOCATOR_TRACK;
            case "hud/locator_bar_arrow_up" -> UiArt.LOCATOR_UP;
            case "hud/locator_bar_arrow_down" -> UiArt.LOCATOR_DOWN;
            default -> null;
        };
        if (art == null || !art.matchesSize(width, height)) return true;
        art.draw(graphics, x, y);
        return false;
    }

    @WrapWithCondition(method = "lambda$extractRenderState$1", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIIII)V"))
    private boolean cozyui$marker(GuiGraphicsExtractor graphics, RenderPipeline pipeline, Identifier sprite,
                                   int x, int y, int width, int height, int tint) {
        if (!sprite.getNamespace().equals("minecraft") || width != 9 || height != 9) return true;
        // Match only the built-in sprites, preserving custom waypoint styles and vanilla tint.
        UiArt art = switch (sprite.getPath()) {
            case "hud/locator_bar_dot/default_0" -> UiArt.LOCATOR_DOT_0;
            case "hud/locator_bar_dot/default_1" -> UiArt.LOCATOR_DOT_1;
            case "hud/locator_bar_dot/default_2" -> UiArt.LOCATOR_DOT_2;
            case "hud/locator_bar_dot/default_3" -> UiArt.LOCATOR_DOT_3;
            case "hud/locator_bar_dot/bowtie" -> UiArt.LOCATOR_BOWTIE;
            default -> null;
        };
        if (art == null) return true;
        art.drawTinted(graphics, x, y, tint);
        return false;
    }
}
