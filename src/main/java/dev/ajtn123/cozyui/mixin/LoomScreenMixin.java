// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import dev.ajtn123.cozyui.svg.ContainerArt;
import dev.ajtn123.cozyui.svg.UiArt;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.LoomScreen;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LoomScreen.class)
abstract class LoomScreenMixin {
    @Unique private static final Identifier cozyui$texture = Identifier.withDefaultNamespace("textures/gui/container/loom.png");

    @WrapWithCondition(method = "extractBackground", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blit(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIFFIIII)V"))
    private boolean cozyui$panel(GuiGraphicsExtractor graphics, RenderPipeline pipeline, Identifier texture,
                                 int x, int y, float u, float v, int width, int height, int textureWidth, int textureHeight,
                                 @Share("ownPanel") LocalBooleanRef ownPanel, @Share("panelDrawn") LocalBooleanRef panelDrawn) {
        if (width != 176 || height != 166 || !cozyui$texture.equals(texture)) return true;
        var screen = (LoomScreen) (Object) this;
        ContainerArt.drawPlayerInventory(graphics, x, y, screen.getMenu().getSlot(4));
        ownPanel.set(true);
        panelDrawn.set(UiArt.LOOM_WORKSTATION.draw(graphics, x, y));
        return false;
    }

    @WrapWithCondition(method = "extractBackground", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V"))
    private boolean cozyui$sprite(GuiGraphicsExtractor graphics, RenderPipeline pipeline, Identifier sprite,
                                  int x, int y, int width, int height, @Share("ownPanel") LocalBooleanRef ownPanel,
                                  @Share("panelDrawn") LocalBooleanRef panelDrawn) {
        if (!ownPanel.get() || !sprite.getNamespace().equals("minecraft")) return true;
        if (width == 26 && height == 26 && sprite.getPath().equals("container/loom/error")) {
            if (panelDrawn.get()) ContainerArt.drawStatus(graphics, x + 13, y + 13, true);
            return false;
        }
        UiArt art = switch (sprite.getPath()) {
            case "container/loom/scroller" -> UiArt.LOOM_SCROLLER;
            case "container/loom/scroller_disabled" -> UiArt.LOOM_SCROLLER_DISABLED;
            case "container/loom/pattern" -> UiArt.LOOM_PATTERN;
            case "container/loom/pattern_highlighted" -> UiArt.LOOM_PATTERN_HIGHLIGHTED;
            case "container/loom/pattern_selected" -> UiArt.LOOM_PATTERN_SELECTED;
            default -> null;
        };
        if (art == null || !art.matchesSize(width, height)) return true;
        art.draw(graphics, x, y);
        return false;
    }
}
