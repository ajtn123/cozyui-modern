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

@Mixin(targets = "net.minecraft.client.gui.components.ImageWidget$Sprite")
abstract class RealmsInfoBadgeMixin {
    @Unique private static final Identifier cozyui$info = Identifier.withDefaultNamespace("icon/info");

    @WrapWithCondition(method = "extractWidgetRenderState", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V"))
    private boolean cozyui$infoBadge(GuiGraphicsExtractor graphics, RenderPipeline pipeline, Identifier sprite,
                                     int x, int y, int width, int height) {
        if (!sprite.equals(cozyui$info) || width != 20 || height != 20) return true;
        TablerGlyph.INFO_CIRCLE.drawCentered(graphics, x + 10, y + 10, TablerGlyph.Size.PROGRESS, 0xfff3f9ff, true);
        return false;
    }
}
