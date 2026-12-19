// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import dev.ajtn123.cozyui.svg.ContainerArt;
import dev.ajtn123.cozyui.svg.UiArt;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.GrindstoneScreen;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GrindstoneScreen.class)
abstract class GrindstoneScreenMixin {
    @Unique private static final Identifier cozyui$texture = Identifier.withDefaultNamespace("textures/gui/container/grindstone.png");
    @Unique private static final Identifier cozyui$error = Identifier.withDefaultNamespace("container/grindstone/error");

    @WrapWithCondition(method = "extractBackground", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blit(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIFFIIII)V"))
    private boolean cozyui$panel(GuiGraphicsExtractor graphics, RenderPipeline pipeline, Identifier texture,
                                 int x, int y, float u, float v, int width, int height, int textureWidth, int textureHeight,
                                 @Share("ownPanel") LocalBooleanRef ownPanel, @Share("panelDrawn") LocalBooleanRef panelDrawn) {
        if (width != 176 || height != 166 || !cozyui$texture.equals(texture)) return true;
        var screen = (GrindstoneScreen) (Object) this;
        ContainerArt.drawPlayerInventory(graphics, x, y, screen.getMenu().getSlot(3));
        ownPanel.set(true);
        panelDrawn.set(UiArt.GRINDSTONE_WORKSTATION.draw(graphics, x, y));
        return false;
    }

    @WrapWithCondition(method = "extractBackground", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V"))
    private boolean cozyui$status(GuiGraphicsExtractor graphics, RenderPipeline pipeline, Identifier sprite,
                                  int x, int y, int width, int height, @Share("ownPanel") LocalBooleanRef ownPanel,
                                  @Share("invalid") LocalBooleanRef invalid) {
        if (!ownPanel.get() || !cozyui$error.equals(sprite) || width != 28 || height != 21) return true;
        invalid.set(true);
        return false;
    }

    @Inject(method = "extractBackground", at = @At("TAIL"))
    private void cozyui$drawStatus(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float tick, CallbackInfo ci,
                                   @Share("panelDrawn") LocalBooleanRef panelDrawn, @Share("invalid") LocalBooleanRef invalid) {
        if (!panelDrawn.get()) return;
        var screen = (GrindstoneScreen) (Object) this;
        ContainerArt.drawStatus(graphics, screen.getLeftPos() + 106, screen.getTopPos() + 42, invalid.get());
    }
}
