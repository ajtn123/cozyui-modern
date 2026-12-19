// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import dev.ajtn123.cozyui.svg.AdvancementCardArt;
import dev.ajtn123.cozyui.svg.UiArt;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.advancements.AdvancementWidget;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AdvancementWidget.class)
abstract class AdvancementWidgetMixin {
    @Shadow @Final private int width;
    @Unique private static final String cozyui$blit =
            "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V";
    @Unique private static final String cozyui$blitSlice =
            "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIIIIIII)V";

    @WrapWithCondition(method = {"extractRenderState", "extractHover"}, at = @At(value = "INVOKE", target = cozyui$blit))
    private boolean cozyui$widgetArt(GuiGraphicsExtractor graphics, RenderPipeline pipeline, Identifier sprite,
                                      int x, int y, int width, int height) {
        if (!sprite.getNamespace().equals("minecraft")) return true;
        if (width == 26 && height == 26) {
            var node = switch (sprite.getPath()) {
                case "advancements/task_frame_obtained" -> UiArt.TASK_OBTAINED;
                case "advancements/task_frame_unobtained" -> UiArt.TASK_UNOBTAINED;
                case "advancements/goal_frame_obtained" -> UiArt.GOAL_OBTAINED;
                case "advancements/goal_frame_unobtained" -> UiArt.GOAL_UNOBTAINED;
                case "advancements/challenge_frame_obtained" -> UiArt.CHALLENGE_OBTAINED;
                case "advancements/challenge_frame_unobtained" -> UiArt.CHALLENGE_UNOBTAINED;
                default -> null;
            };
            if (node != null) {
                node.draw(graphics, x, y);
                return false;
            }
        }
        var card = sprite.getPath().equals("advancements/title_box") ? AdvancementCardArt.CARD : cozyui$bar(sprite);
        if (card == null) return true;
        card.draw(graphics, x, y, width, height);
        return false;
    }

    @WrapWithCondition(method = "extractHover", at = @At(value = "INVOKE", target = cozyui$blitSlice, ordinal = 0))
    private boolean cozyui$leftBar(GuiGraphicsExtractor graphics, RenderPipeline pipeline, Identifier sprite,
                                     int spriteWidth, int spriteHeight, int u, int v, int x, int y, int segment, int height) {
        return cozyui$progress(graphics, sprite, x, x, y, segment, height);
    }

    @WrapWithCondition(method = "extractHover", at = @At(value = "INVOKE", target = cozyui$blitSlice, ordinal = 1))
    private boolean cozyui$rightBar(GuiGraphicsExtractor graphics, RenderPipeline pipeline, Identifier sprite,
                                      int spriteWidth, int spriteHeight, int u, int v, int x, int y, int segment, int height) {
        return cozyui$progress(graphics, sprite, x - (this.width - segment), x, y, segment, height);
    }

    @Unique
    private boolean cozyui$progress(GuiGraphicsExtractor graphics, Identifier sprite, int fullX, int clipX, int y, int segment, int height) {
        var art = cozyui$bar(sprite);
        if (art == null) return true;
        art.drawSlice(graphics, fullX, y, this.width, height, clipX, segment);
        return false;
    }

    @Unique
    private static AdvancementCardArt cozyui$bar(Identifier sprite) {
        if (!sprite.getNamespace().equals("minecraft")) return null;
        return switch (sprite.getPath()) {
            case "advancements/box_obtained" -> AdvancementCardArt.OBTAINED;
            case "advancements/box_unobtained" -> AdvancementCardArt.UNOBTAINED;
            default -> null;
        };
    }
}
