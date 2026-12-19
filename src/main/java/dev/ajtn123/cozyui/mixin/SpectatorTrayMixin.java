// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import dev.ajtn123.cozyui.svg.UiArt;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.spectator.SpectatorGui;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(SpectatorGui.class)
abstract class SpectatorTrayMixin {
    @WrapWithCondition(method = "extractPage", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIIII)V"))
    private boolean cozyui$tray(GuiGraphicsExtractor graphics, RenderPipeline pipeline, Identifier sprite,
                                int x, int y, int width, int height, int color) {
        if (!sprite.getNamespace().equals("minecraft")) return true;
        var art = switch (sprite.getPath()) {
            case "hud/hotbar" -> UiArt.HOTBAR;
            case "hud/hotbar_selection" -> UiArt.HOTBAR_SELECTION;
            default -> null;
        };
        if (art == null || !art.matchesSize(width, height)) return true;
        art.drawTinted(graphics, x, y, color);
        return false;
    }
}
