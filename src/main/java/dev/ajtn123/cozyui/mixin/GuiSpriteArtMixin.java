// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.mixin;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import dev.ajtn123.cozyui.svg.HudMeterArt;
import dev.ajtn123.cozyui.svg.ListWidgetArt;
import dev.ajtn123.cozyui.svg.PackModArt;
import dev.ajtn123.cozyui.svg.ToastArt;
import dev.ajtn123.cozyui.svg.UiArt;
import dev.ajtn123.cozyui.svg.VanillaIconArt;
import dev.ajtn123.cozyui.svg.WidgetArt;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.metadata.gui.GuiSpriteScaling;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiGraphicsExtractor.class)
abstract class GuiSpriteArtMixin {
    @Unique private static final Identifier cozyui$slot = Identifier.withDefaultNamespace("container/slot");

    // Route whole vanilla GUI sprites without touching the item silhouettes under container/slot/.
    @Inject(method = "blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIIII)V",
            at = @At("HEAD"), cancellable = true)
    private void cozyui$drawSprite(RenderPipeline pipeline, Identifier sprite, int x, int y, int width, int height, int color,
                                 CallbackInfo ci) {
        if (pipeline != RenderPipelines.GUI_TEXTURED) return;
        var graphics = (GuiGraphicsExtractor) (Object) this;
        if (!sprite.getNamespace().equals("minecraft")) {
            if (PackModArt.drawSprite(graphics, sprite, x, y, width, height, color)) ci.cancel();
            return;
        }
        if (width == 18 && height == 18 && cozyui$slot.equals(sprite)) {
            UiArt.SHARED_SLOT.drawTinted(graphics, x, y, color);
            ci.cancel();
        } else if (cozyui$drawWholeSprite(graphics, sprite, x, y, width, height, color)) {
            ci.cancel();
        }
    }

    // JEI passes atlas sprites to the extractor directly, bypassing the Identifier overload.
    @Inject(method = "blitNineSlicedSprite", at = @At("HEAD"), cancellable = true)
    private void cozyui$jeiPanel(RenderPipeline pipeline, TextureAtlasSprite sprite, GuiSpriteScaling.NineSlice scaling,
                                 int x, int y, int width, int height, int tint, CallbackInfo ci) {
        cozyui$jeiSprite(pipeline, sprite, x, y, width, height, tint, ci);
    }

    @Inject(method = "blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;IIIII)V",
            at = @At("HEAD"), cancellable = true)
    private void cozyui$jeiSprite(RenderPipeline pipeline, TextureAtlasSprite sprite, int x, int y, int width, int height,
                                  int tint, CallbackInfo ci) {
        if (pipeline == RenderPipelines.GUI_TEXTURED
                && PackModArt.drawJei((GuiGraphicsExtractor) (Object) this, sprite.contents().name(), x, y, width, height, tint)) ci.cancel();
    }

    @Inject(method = "blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;IIIIIIIII)V",
            at = @At("HEAD"), cancellable = true)
    private void cozyui$jeiFullRegion(RenderPipeline pipeline, TextureAtlasSprite sprite, int spriteWidth, int spriteHeight,
                                      int textureX, int textureY, int x, int y, int width, int height, int tint, CallbackInfo ci) {
        if (textureX == 0 && textureY == 0 && width == spriteWidth && height == spriteHeight) {
            cozyui$jeiSprite(pipeline, sprite, x, y, width, height, tint, ci);
        }
    }

    @Inject(method = "blit(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIFFIIIIIII)V",
            at = @At("HEAD"), cancellable = true)
    private void cozyui$modAtlasRegion(RenderPipeline pipeline, Identifier texture, int x, int y, float u, float v, int width, int height,
                                       int sourceWidth, int sourceHeight, int textureWidth, int textureHeight, int tint, CallbackInfo ci) {
        if (pipeline == RenderPipelines.GUI_TEXTURED && textureWidth == 256 && textureHeight == 256
                && width == sourceWidth && height == sourceHeight
                && PackModArt.drawAtlasRegion((GuiGraphicsExtractor) (Object) this, texture, x, y, u, v, width, height, tint)) ci.cancel();
    }

    @Unique
    private static boolean cozyui$drawWholeSprite(GuiGraphicsExtractor graphics, Identifier sprite, int x, int y, int width, int height, int tint) {
        String path = sprite.getPath();
        // AppleSkin and Overflowing Bars also draw the vanilla meter IDs directly, with their own tint or alpha.
        if (path.startsWith("hud/")) return HudMeterArt.pip(graphics, sprite, x, y, width, height, tint);
        if (path.startsWith("toast/")) return ToastArt.draw(graphics, path, x, y, width, height, tint);
        if (path.startsWith("widget/")) return WidgetArt.draw(graphics, path, x, y, width, height, tint);
        if (path.startsWith("world_list/")) return ListWidgetArt.drawWorldAction(graphics, path, x, y, width, height, tint);
        if (path.startsWith("statistics/")) return ListWidgetArt.drawStatistic(graphics, path, x, y, width, height, tint);
        return VanillaIconArt.draw(graphics, sprite, x, y, width, height, tint);
    }
}
