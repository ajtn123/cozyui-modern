// SPDX-License-Identifier: GPL-3.0-only
package cc.aoii.cozyui.mixin;

import cc.aoii.cozyui.svg.HudMeterArt;
import cc.aoii.cozyui.svg.MenuControlArt;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.multiplayer.ServerSelectionList;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ServerSelectionList.OnlineServerEntry.class)
abstract class ServerListStatusMixin {
    @WrapWithCondition(method = "extractContent", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V"))
    private boolean cozyui$ping(GuiGraphicsExtractor graphics, RenderPipeline pipeline, Identifier sprite,
                                int x, int y, int width, int height) {
        return !HudMeterArt.ping(graphics, sprite, x, y, width, height)
                && !MenuControlArt.drawListAction(graphics, sprite, x, y, width, height);
    }
}
