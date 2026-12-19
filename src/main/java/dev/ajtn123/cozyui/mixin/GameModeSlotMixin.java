// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import dev.ajtn123.cozyui.svg.UiArt;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.debug.GameModeSwitcherScreen;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(GameModeSwitcherScreen.GameModeSlot.class)
abstract class GameModeSlotMixin {
    @Unique private static final Identifier cozyui$slot = Identifier.withDefaultNamespace("gamemode_switcher/slot");
    @Unique private static final Identifier cozyui$selection = Identifier.withDefaultNamespace("gamemode_switcher/selection");
    @Shadow private boolean isSelected;

    @WrapWithCondition(method = {"extractSlot", "extractSelection"}, at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V"))
    private boolean cozyui$face(GuiGraphicsExtractor graphics, RenderPipeline pipeline, Identifier sprite,
                                 int x, int y, int width, int height) {
        UiArt art;
        if (cozyui$slot.equals(sprite)) art = UiArt.GAMEMODE_SWITCHER_SLOT;
        else if (cozyui$selection.equals(sprite)) art = UiArt.GAMEMODE_SWITCHER_SELECTION;
        else return true;
        if (!art.matchesSize(width, height)) return true;
        // The selected face replaces the normal face beneath it.
        if (art != UiArt.GAMEMODE_SWITCHER_SLOT || !this.isSelected) art.draw(graphics, x, y);
        return false;
    }
}
