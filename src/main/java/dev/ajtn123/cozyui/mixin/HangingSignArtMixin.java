// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import dev.ajtn123.cozyui.svg.UiArt;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.HangingSignEditScreen;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(HangingSignEditScreen.class)
abstract class HangingSignArtMixin {
    @WrapWithCondition(method = "extractSignBackground", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blit(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIFFIIII)V"))
    private boolean cozyui$board(GuiGraphicsExtractor graphics, RenderPipeline pipeline, Identifier texture,
                                 int x, int y, float u, float v, int width, int height, int textureWidth, int textureHeight) {
        if (!texture.getNamespace().equals("minecraft") || x != -8 || y != -8 || u != 0 || v != 0 || width != 16 || height != 16
                || textureWidth != 16 || textureHeight != 16) return true;
        var art = switch (texture.getPath()) {
            case "textures/gui/hanging_signs/oak.png" -> UiArt.HANGING_SIGN_OAK;
            case "textures/gui/hanging_signs/spruce.png" -> UiArt.HANGING_SIGN_SPRUCE;
            case "textures/gui/hanging_signs/birch.png" -> UiArt.HANGING_SIGN_BIRCH;
            case "textures/gui/hanging_signs/jungle.png" -> UiArt.HANGING_SIGN_JUNGLE;
            case "textures/gui/hanging_signs/acacia.png" -> UiArt.HANGING_SIGN_ACACIA;
            case "textures/gui/hanging_signs/dark_oak.png" -> UiArt.HANGING_SIGN_DARK_OAK;
            case "textures/gui/hanging_signs/mangrove.png" -> UiArt.HANGING_SIGN_MANGROVE;
            case "textures/gui/hanging_signs/cherry.png" -> UiArt.HANGING_SIGN_CHERRY;
            case "textures/gui/hanging_signs/bamboo.png" -> UiArt.HANGING_SIGN_BAMBOO;
            case "textures/gui/hanging_signs/crimson.png" -> UiArt.HANGING_SIGN_CRIMSON;
            case "textures/gui/hanging_signs/warped.png" -> UiArt.HANGING_SIGN_WARPED;
            case "textures/gui/hanging_signs/pale_oak.png" -> UiArt.HANGING_SIGN_PALE_OAK;
            default -> null;
        };
        if (art == null) return true;
        // The background transform scales a 16px texture up to 72 GUI units. Art is already 72 units.
        var pose = graphics.pose();
        pose.pushMatrix().scale(1 / HangingSignEditScreen.MAGIC_BACKGROUND_SCALE);
        try {
            art.draw(graphics, -36, -36);
        } finally {
            pose.popMatrix();
        }
        return false;
    }
}
