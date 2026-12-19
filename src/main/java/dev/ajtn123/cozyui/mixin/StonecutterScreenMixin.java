// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import dev.ajtn123.cozyui.svg.ContainerArt;
import dev.ajtn123.cozyui.svg.UiArt;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.StonecutterScreen;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(StonecutterScreen.class)
abstract class StonecutterScreenMixin {
    @Unique private static final Identifier cozyui$texture = Identifier.withDefaultNamespace("textures/gui/container/stonecutter.png");

    @WrapWithCondition(method = "extractBackground", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blit(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIFFIIII)V"))
    private boolean cozyui$panel(GuiGraphicsExtractor graphics, RenderPipeline pipeline, Identifier texture,
                                 int x, int y, float u, float v, int width, int height, int textureWidth, int textureHeight,
                                 @Share("ownPanel") LocalBooleanRef ownPanel) {
        if (width != 176 || height != 166 || u != 0 || v != 0 || !cozyui$texture.equals(texture)) return true;
        var screen = (StonecutterScreen) (Object) this;
        ContainerArt.drawPlayerInventory(graphics, x, y, screen.getMenu().getSlot(2));
        UiArt.STONECUTTER_WORKSTATION.draw(graphics, x, y);
        ownPanel.set(true);
        return false;
    }

    @WrapWithCondition(method = "extractBackground", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V"))
    private boolean cozyui$scroller(GuiGraphicsExtractor graphics, RenderPipeline pipeline, Identifier sprite,
                                    int x, int y, int width, int height, @Share("ownPanel") LocalBooleanRef ownPanel) {
        return !ownPanel.get() || !cozyui$control(graphics, sprite, x, y, width, height);
    }

    @WrapWithCondition(method = "extractButtons", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V"))
    private boolean cozyui$recipe(GuiGraphicsExtractor graphics, RenderPipeline pipeline, Identifier sprite,
                                  int x, int y, int width, int height) {
        var screen = (StonecutterScreen) (Object) this;
        return screen.getImageWidth() != 176 || screen.getImageHeight() != 166
                || !cozyui$control(graphics, sprite, x, y, width, height);
    }

    @Unique
    private static boolean cozyui$control(GuiGraphicsExtractor graphics, Identifier sprite, int x, int y, int width, int height) {
        if (!sprite.getNamespace().equals("minecraft")) return false;
        UiArt art = switch (sprite.getPath()) {
            case "container/stonecutter/scroller" -> UiArt.STONECUTTER_SCROLLER;
            case "container/stonecutter/scroller_disabled" -> UiArt.STONECUTTER_SCROLLER_DISABLED;
            case "container/stonecutter/recipe" -> UiArt.STONECUTTER_RECIPE;
            case "container/stonecutter/recipe_highlighted" -> UiArt.STONECUTTER_RECIPE_HIGHLIGHTED;
            case "container/stonecutter/recipe_selected" -> UiArt.STONECUTTER_RECIPE_SELECTED;
            default -> null;
        };
        if (art == null || !art.matchesSize(width, height)) return false;
        art.draw(graphics, x, y);
        return true;
    }
}
