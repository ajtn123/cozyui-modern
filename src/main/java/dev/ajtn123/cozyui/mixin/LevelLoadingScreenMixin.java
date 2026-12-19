// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.ajtn123.cozyui.svg.InsetPanelArt;
import java.util.Map;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.LevelLoadingScreen;
import net.minecraft.server.level.progress.ChunkLoadStatusView;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LevelLoadingScreen.class)
abstract class LevelLoadingScreenMixin {
    // The native chunk painter is also used by the debug overlay. Style only this call on the render thread.
    @Unique private static GuiGraphicsExtractor cozyui$loadingGrid;
    @Unique private static final Map<ChunkStatus, Integer> cozyui$chunkColors = Map.ofEntries(
            Map.entry(ChunkStatus.EMPTY, 0xff454754), Map.entry(ChunkStatus.STRUCTURE_STARTS, 0xff5b606e),
            Map.entry(ChunkStatus.STRUCTURE_REFERENCES, 0xff666d57), Map.entry(ChunkStatus.BIOMES, 0xff718764),
            Map.entry(ChunkStatus.NOISE, 0xff88869b), Map.entry(ChunkStatus.SURFACE, 0xff93825e),
            Map.entry(ChunkStatus.CARVERS, 0xff676791), Map.entry(ChunkStatus.FEATURES, 0xff78a193),
            Map.entry(ChunkStatus.INITIALIZE_LIGHT, 0xffa39bc0), Map.entry(ChunkStatus.LIGHT, 0xffc3accb),
            Map.entry(ChunkStatus.SPAWN, 0xffc98996), Map.entry(ChunkStatus.FULL, 0xffd6cbe8));

    @WrapOperation(method = "extractRenderState", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/gui/screens/LevelLoadingScreen;extractChunksForRendering(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIIILnet/minecraft/server/level/progress/ChunkLoadStatusView;)V"))
    private void cozyui$frameChunks(GuiGraphicsExtractor graphics, int centerX, int centerY, int size, int margin,
                                    ChunkLoadStatusView view, Operation<Void> original) {
        int gridSize = (view.radius() * 2 + 1) * (size + margin) - margin;
        int pad = 3;
        InsetPanelArt.LOADING_GRID.draw(graphics, centerX - gridSize / 2 - pad, centerY - gridSize / 2 - pad,
                gridSize + pad * 2, gridSize + pad * 2);
        var previous = cozyui$loadingGrid;
        cozyui$loadingGrid = graphics;
        try {
            original.call(graphics, centerX, centerY, size, margin, view);
        } finally {
            cozyui$loadingGrid = previous;
        }
    }

    @WrapOperation(method = "extractChunksForRendering", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/gui/GuiGraphicsExtractor;fill(IIIII)V", ordinal = 1))
    private static void cozyui$chunkColor(GuiGraphicsExtractor graphics, int x0, int y0, int x1, int y1, int color,
                                          Operation<Void> original, @Local ChunkStatus status) {
        if (cozyui$loadingGrid == graphics) {
            // Untouched/untracked chunks let the board show through. Unknown stages keep their native color.
            if (status == null) return;
            color = cozyui$chunkColors.getOrDefault(status, color);
        }
        original.call(graphics, x0, y0, x1, y1, color);
    }

    @WrapWithCondition(method = "extractRenderState", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/gui/screens/LevelLoadingScreen;drawProgressBar(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIIIF)V"))
    private boolean cozyui$progress(LevelLoadingScreen screen, GuiGraphicsExtractor graphics, int left, int top,
                                    int width, int height, float progress) {
        int xpHeight = 5;
        int y = top + (height - xpHeight) / 2;
        InsetPanelArt.EXPERIENCE_TRACK.draw(graphics, left, y, width, xpHeight);
        int filled = Math.min(width, Math.round(progress * width));
        if (filled > 0) InsetPanelArt.EXPERIENCE_FILL.drawSlice(graphics, left, y, width, xpHeight, left, filled);
        return false;
    }
}
