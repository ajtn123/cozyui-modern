// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import dev.ajtn123.cozyui.svg.ContainerArt;
import dev.ajtn123.cozyui.svg.ContainerSpriteArt;
import dev.ajtn123.cozyui.svg.UiArt;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.CartographyTableScreen;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CartographyTableScreen.class)
abstract class CartographyTableScreenMixin {
    @WrapWithCondition(method = "extractBackground", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blit(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIFFIIII)V"))
    private boolean cozyui$panel(GuiGraphicsExtractor graphics, RenderPipeline pipeline, Identifier texture,
                                 int x, int y, float u, float v, int width, int height, int textureWidth, int textureHeight,
                                 @Share("ownPanel") LocalBooleanRef ownPanel, @Share("panelDrawn") LocalBooleanRef panelDrawn) {
        if (width != 176 || height != 166 || !texture.getNamespace().equals("minecraft")
                || !texture.getPath().equals("textures/gui/container/cartography_table.png")) return true;
        var screen = (CartographyTableScreen) (Object) this;
        ownPanel.set(true);
        panelDrawn.set(UiArt.CARTOGRAPHY_WORKSTATION.draw(graphics, x, y));
        ContainerArt.drawPlayerInventory(graphics, x, y, screen.getMenu().getSlot(3));
        return false;
    }

    @WrapWithCondition(method = "extractBackground", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V"))
    private boolean cozyui$error(GuiGraphicsExtractor graphics, RenderPipeline pipeline, Identifier sprite,
                                 int x, int y, int width, int height, @Share("ownPanel") LocalBooleanRef ownPanel,
                                 @Share("invalid") LocalBooleanRef invalid) {
        if (!ownPanel.get() || !sprite.getNamespace().equals("minecraft")
                || !sprite.getPath().equals("container/cartography_table/error")) return true;
        invalid.set(true);
        return false;
    }

    @Inject(method = "extractBackground", at = @At("TAIL"))
    private void cozyui$icons(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci,
                              @Share("panelDrawn") LocalBooleanRef panelDrawn, @Share("invalid") LocalBooleanRef invalid) {
        if (!panelDrawn.get()) return;
        var screen = (CartographyTableScreen) (Object) this;
        ContainerArt.drawCartographyIcons(graphics, screen.getLeftPos(), screen.getTopPos(), invalid.get());
    }

    @WrapWithCondition(method = "extractResultingMap", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V"))
    private boolean cozyui$previewFrames(GuiGraphicsExtractor graphics, RenderPipeline pipeline, Identifier sprite,
                                         int x, int y, int width, int height) {
        var screen = (CartographyTableScreen) (Object) this;
        return screen.getImageWidth() != 176 || screen.getImageHeight() != 166
                || !ContainerSpriteArt.drawMapPreview(graphics, sprite, x, y, width, height);
    }

    @WrapOperation(method = "extractBackground", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/gui/screens/inventory/CartographyTableScreen;extractResultingMap(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/world/level/saveddata/maps/MapId;Lnet/minecraft/world/level/saveddata/maps/MapItemSavedData;ZZZZ)V"))
    private void cozyui$insetPreview(CartographyTableScreen screen, GuiGraphicsExtractor graphics,
                                     @Nullable MapId id, @Nullable MapItemSavedData data,
                                     boolean duplication, boolean scaling, boolean locking, boolean locked, Operation<Void> original,
                                     @Share("ownPanel") LocalBooleanRef ownPanel) {
        if (!ownPanel.get()) {
            original.call(screen, graphics, id, data, duplication, scaling, locking, locked);
            return;
        }
        int centerX = screen.getLeftPos() + 100;
        int topY = screen.getTopPos();
        // Fit the whole vanilla preview (including map pixels and decorations) into the detached frame.
        var pose = graphics.pose();
        int previewY = topY + 13;
        float scale = 56f / 66;
        pose.pushMatrix().translate(centerX, previewY).scale(scale, scale).translate(-centerX, -previewY);
        try {
            original.call(screen, graphics, id, data, duplication, scaling, locking, locked);
        } finally {
            pose.popMatrix();
        }
    }
}
