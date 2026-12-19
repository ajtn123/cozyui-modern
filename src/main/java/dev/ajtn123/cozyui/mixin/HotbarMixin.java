// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import dev.ajtn123.cozyui.svg.UiArt;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Gui.class)
abstract class HotbarMixin {
    @WrapWithCondition(method = "extractItemHotbar", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V"))
    private boolean cozyui$hotbar(GuiGraphicsExtractor graphics, RenderPipeline pipeline, Identifier sprite,
                                  int x, int y, int width, int height) {
        if (!sprite.getNamespace().equals("minecraft")) return true;
        UiArt art = switch (sprite.getPath()) {
            case "hud/hotbar" -> UiArt.HOTBAR;
            case "hud/hotbar_selection" -> UiArt.HOTBAR_SELECTION;
            case "hud/hotbar_offhand_left" -> UiArt.HOTBAR_OFFHAND_LEFT;
            case "hud/hotbar_offhand_right" -> UiArt.HOTBAR_OFFHAND_RIGHT;
            case "hud/hotbar_attack_indicator_background" -> UiArt.HOTBAR_ATTACK_TRACK;
            default -> null;
        };
        if (art == null || !art.matchesSize(width, height)) return true;
        if (art == UiArt.HOTBAR_SELECTION) UiArt.drawHotbarSelection(graphics, x, y);
        else art.draw(graphics, x, y);
        return false;
    }

    @WrapWithCondition(method = "extractItemHotbar", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIIIIIII)V"))
    private boolean cozyui$attackProgress(GuiGraphicsExtractor graphics, RenderPipeline pipeline, Identifier sprite,
                                          int spriteWidth, int spriteHeight, int u, int v, int x, int y, int width, int height) {
        if (!sprite.getNamespace().equals("minecraft") || !sprite.getPath().equals("hud/hotbar_attack_indicator_progress")
                || !UiArt.HOTBAR_ATTACK_FILL.matchesSize(spriteWidth, spriteHeight) || u != 0 || width != spriteWidth
                || v < 0 || height < 0 || height + v != spriteHeight) return true;
        if (height > 0) UiArt.HOTBAR_ATTACK_FILL.drawBottomSlice(graphics, x, y - v, v);
        return false;
    }
}
