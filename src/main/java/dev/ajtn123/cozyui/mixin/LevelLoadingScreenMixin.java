// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.ajtn123.cozyui.svg.ChunkLoadingArt;
import dev.ajtn123.cozyui.svg.InsetPanelArt;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.LevelLoadingScreen;
import net.minecraft.server.level.progress.ChunkLoadStatusView;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelLoadingScreen.class)
abstract class LevelLoadingScreenMixin {
    // The native chunk painter is also used by the debug overlay. Style only this call on the render thread.
    @Unique private static ChunkLoadingArt cozyui$loadingGrid;

    @WrapOperation(method = "extractRenderState", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/gui/screens/LevelLoadingScreen;extractChunksForRendering(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIIILnet/minecraft/server/level/progress/ChunkLoadStatusView;)V"))
    private void cozyui$frameChunks(GuiGraphicsExtractor graphics, int centerX, int centerY, int size, int margin,
                                    ChunkLoadStatusView view, Operation<Void> original) {
        var batch = new ChunkLoadingArt(graphics, centerX, centerY, size, margin, view.radius());
        var previous = cozyui$loadingGrid;
        cozyui$loadingGrid = batch;
        try {
            original.call(graphics, centerX, centerY, size, margin, view);
            batch.flush();
        } finally {
            cozyui$loadingGrid = previous;
        }
    }

    @WrapWithCondition(method = "extractChunksForRendering", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/gui/GuiGraphicsExtractor;fill(IIIII)V", ordinal = 1))
    private static boolean cozyui$chunkCell(GuiGraphicsExtractor graphics, int x0, int y0, int x1, int y1, int color,
                                            @Local ChunkStatus status) {
        var batch = cozyui$loadingGrid;
        if (batch == null || !batch.uses(graphics)) return true;
        batch.cell(x0, y0, x1, y1, color, status);
        return false;
    }

    @Inject(method = "drawProgressBar", at = @At("HEAD"), cancellable = true)
    private void cozyui$progress(GuiGraphicsExtractor graphics, int left, int top, int width, int height,
                                 float progress, CallbackInfo callback) {
        int barHeight = 5;
        int y = top + (height - barHeight) / 2;
        InsetPanelArt.LOADING_TRACK.draw(graphics, left, y, width, barHeight);
        int filled = Math.min(width, Math.round(progress * width));
        if (filled > 0) InsetPanelArt.LOADING_FILL.drawSlice(graphics, left, y, width, barHeight, left, filled);
        callback.cancel();
    }
}
