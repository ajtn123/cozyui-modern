// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.mixin;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import dev.ajtn123.cozyui.svg.UiArt;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiGraphicsExtractor.class)
abstract class SharedSlotArtMixin {
    @Unique private static final Identifier cozyui$slot = Identifier.withDefaultNamespace("container/slot");

    // Match only the shared well, never the item silhouettes under container/slot/.
    @Inject(method = "blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIIII)V",
            at = @At("HEAD"), cancellable = true)
    private void cozyui$drawSlot(RenderPipeline pipeline, Identifier sprite, int x, int y, int width, int height, int color,
                                 CallbackInfo ci) {
        if (pipeline != RenderPipelines.GUI_TEXTURED || width != 18 || height != 18 || !cozyui$slot.equals(sprite)) return;
        UiArt.SHARED_SLOT.drawTinted((GuiGraphicsExtractor) (Object) this, x, y, color);
        ci.cancel();
    }
}
