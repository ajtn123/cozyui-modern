// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import dev.ajtn123.cozyui.svg.InsetPanelArt;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.FocusableTextWidget;
import net.minecraft.client.gui.screens.GenericMessageScreen;
import net.minecraft.network.chat.contents.TranslatableContents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(FocusableTextWidget.class)
abstract class WorldLoadingMessageMixin {
    @WrapWithCondition(method = "extractWidgetRenderState", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/gui/GuiGraphicsExtractor;fill(IIIII)V"))
    private boolean cozyui$messageBox(GuiGraphicsExtractor graphics, int x0, int y0, int x1, int y1, int color,
                                       @Share("loadingBoxDrawn") LocalBooleanRef drawn) {
        var widget = (FocusableTextWidget) (Object) this;
        if (!cozyui$isWorldLoadingMessage(widget)) return true;
        var art = widget.isFocused() ? InsetPanelArt.LOADING_MESSAGE_FOCUSED : InsetPanelArt.LOADING_MESSAGE;
        // The vanilla outline begins one unit left of the fill. Use the entire widget rectangle.
        art.drawBackdrop(graphics, widget.getX(), y0, x1, y1, color);
        drawn.set(true);
        return false;
    }

    @WrapWithCondition(method = "extractWidgetRenderState", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/gui/GuiGraphicsExtractor;outline(IIIII)V"))
    private boolean cozyui$messageOutline(GuiGraphicsExtractor graphics, int x, int y, int width, int height, int color,
                                           @Share("loadingBoxDrawn") LocalBooleanRef drawn) {
        return !drawn.get();
    }

    @Unique
    private static boolean cozyui$isWorldLoadingMessage(FocusableTextWidget widget) {
        if (!(Minecraft.getInstance().screen instanceof GenericMessageScreen screen)
                || !(screen.getTitle().getContents() instanceof TranslatableContents text)
                || !screen.getTitle().equals(widget.getMessage())) return false;
        return switch (text.getKey()) {
            case "selectWorld.data_read", "selectWorld.resource_load", "createWorld.preparing", "menu.savingLevel" -> true;
            default -> false;
        };
    }
}
