// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import dev.ajtn123.cozyui.svg.TablerGlyph;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(targets = "net.minecraft.client.gui.screens.inventory.BeaconScreen$BeaconSpriteScreenButton")
abstract class BeaconSpriteButtonMixin {
    @WrapWithCondition(method = "extractIcon", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V"))
    private boolean cozyui$beaconIcon(GuiGraphicsExtractor graphics, RenderPipeline pipeline, Identifier sprite,
                                      int x, int y, int width, int height) {
        if (!sprite.getNamespace().equals("minecraft") || width != 18 || height != 18) return true;
        switch (sprite.getPath()) {
            case "container/beacon/confirm" -> TablerGlyph.CHECK.drawCentered(graphics, x + width / 2f, y + height / 2f - 1, TablerGlyph.Size.LARGE, 0xff86e752, true);
            case "container/beacon/cancel" -> TablerGlyph.X.drawCentered(graphics, x + width / 2f, y + height / 2f - 1, TablerGlyph.Size.LARGE, 0xfff07161, true);
            default -> { return true; }
        }
        return false;
    }
}
