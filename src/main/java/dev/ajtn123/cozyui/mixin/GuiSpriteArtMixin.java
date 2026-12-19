// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.mixin;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import dev.ajtn123.cozyui.svg.ListWidgetArt;
import dev.ajtn123.cozyui.svg.ToastArt;
import dev.ajtn123.cozyui.svg.UiArt;
import dev.ajtn123.cozyui.svg.VanillaIconArt;
import dev.ajtn123.cozyui.svg.WidgetArt;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiGraphicsExtractor.class)
abstract class GuiSpriteArtMixin {
    @Unique private static final Identifier cozyui$slot = Identifier.withDefaultNamespace("container/slot");

    // Route whole GUI sprites only; do not touch atlas slices or the item silhouettes under container/slot/.
    @Inject(method = "blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIIII)V",
            at = @At("HEAD"), cancellable = true)
    private void cozyui$drawSprite(RenderPipeline pipeline, Identifier sprite, int x, int y, int width, int height, int color,
                                 CallbackInfo ci) {
        if (pipeline != RenderPipelines.GUI_TEXTURED || !sprite.getNamespace().equals("minecraft")) return;
        var graphics = (GuiGraphicsExtractor) (Object) this;
        if (width == 18 && height == 18 && cozyui$slot.equals(sprite)) {
            UiArt.SHARED_SLOT.drawTinted(graphics, x, y, color);
            ci.cancel();
        } else if (cozyui$drawWholeSprite(graphics, sprite, x, y, width, height, color)) {
            ci.cancel();
        }
    }

    @Unique
    private static boolean cozyui$drawWholeSprite(GuiGraphicsExtractor graphics, Identifier sprite, int x, int y, int width, int height, int tint) {
        String path = sprite.getPath();
        if (path.startsWith("toast/")) return ToastArt.draw(graphics, path, x, y, width, height, tint);
        if (path.startsWith("widget/")) return WidgetArt.draw(graphics, path, x, y, width, height, tint);
        if (path.startsWith("world_list/")) return ListWidgetArt.drawWorldAction(graphics, path, x, y, width, height, tint);
        if (path.startsWith("statistics/")) return ListWidgetArt.drawStatistic(graphics, path, x, y, width, height, tint);
        return VanillaIconArt.draw(graphics, sprite, x, y, width, height, tint);
    }
}
