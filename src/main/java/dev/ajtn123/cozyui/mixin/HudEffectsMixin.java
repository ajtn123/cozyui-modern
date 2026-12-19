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
abstract class HudEffectsMixin {
    @WrapWithCondition(method = "extractEffects", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V"))
    private boolean cozyui$effectBadge(GuiGraphicsExtractor graphics, RenderPipeline pipeline, Identifier sprite,
                                       int x, int y, int width, int height) {
        if (!sprite.getNamespace().equals("minecraft")) return true;
        UiArt art = switch (sprite.getPath()) {
            case "hud/effect_background" -> UiArt.HUD_EFFECT;
            case "hud/effect_background_ambient" -> UiArt.HUD_EFFECT_AMBIENT;
            default -> null;
        };
        if (art == null || !art.matchesSize(width, height)) return true;
        art.draw(graphics, x, y);
        return false;
    }
}
