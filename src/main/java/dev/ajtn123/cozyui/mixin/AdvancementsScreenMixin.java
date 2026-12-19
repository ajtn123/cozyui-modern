// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import dev.ajtn123.cozyui.svg.UiArt;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.advancements.AdvancementsScreen;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AdvancementsScreen.class)
abstract class AdvancementsScreenMixin {
    @Shadow @Final private static Identifier WINDOW_LOCATION;

    @Shadow private void extractInside(GuiGraphicsExtractor graphics, int x, int y) { throw new AssertionError(); }

    @WrapWithCondition(method = "extractRenderState", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/gui/screens/advancements/AdvancementsScreen;extractInside(Lnet/minecraft/client/gui/GuiGraphicsExtractor;II)V"))
    private boolean cozyui$deferGraph(AdvancementsScreen screen, GuiGraphicsExtractor graphics, int x, int y) {
        return false;
    }

    @WrapWithCondition(method = "extractWindow", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blit(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIFFIIII)V"))
    private boolean cozyui$windowFrame(GuiGraphicsExtractor graphics, RenderPipeline pipeline, Identifier texture,
                                        int x, int y, float u, float v, int width, int height, int textureWidth, int textureHeight) {
        return !WINDOW_LOCATION.equals(texture);
    }

    @Inject(method = "extractWindow", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/gui/GuiGraphicsExtractor;text(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;IIIZ)V"))
    private void cozyui$frameAboveTabs(GuiGraphicsExtractor graphics, int x, int y, int mouseX, int mouseY, CallbackInfo ci) {
        // Vanilla has extracted both tab backgrounds and icons by now. The icons sit outside
        // the frame bounds, but the tab backgrounds extend under the frame at each corner.
        graphics.nextStratum();
        UiArt.ADVANCEMENTS_FRAME.draw(graphics, x, y);
        // Draw the graph once, now on top of the solid panel. Vanilla keeps the graph clip
        // away from the title and icons. Later tooltips and scrolling cursor are unchanged.
        graphics.nextStratum();
        this.extractInside(graphics, x, y);
    }
}
