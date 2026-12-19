// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import dev.ajtn123.cozyui.svg.TablerGlyph;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(targets = "net.minecraft.client.gui.screens.reporting.ChatSelectionScreen$ChatSelectionList$MessageEntry")
abstract class ChatSelectionMessageEntryMixin {
    @Unique private static final Identifier cozyui$checkmark = Identifier.withDefaultNamespace("icon/checkmark");

    @WrapWithCondition(method = "extractSelectedCheckmark", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V"))
    private boolean cozyui$selectionMark(GuiGraphicsExtractor graphics, RenderPipeline pipeline, Identifier sprite,
                                         int x, int y, int width, int height) {
        if (!cozyui$checkmark.equals(sprite) || width != 9 || height != 8) return true;
        TablerGlyph.CHECK.drawCentered(graphics, x + width / 2f, y + height / 2f, TablerGlyph.Size.COMPACT, 0xff72df52, false);
        return false;
    }
}
