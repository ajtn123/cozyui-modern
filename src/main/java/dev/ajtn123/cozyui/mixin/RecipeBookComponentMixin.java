// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import dev.ajtn123.cozyui.RecipeBookSearchBox;
import dev.ajtn123.cozyui.svg.UiArt;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.gui.screens.recipebook.RecipeBookTabButton;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

@Mixin(RecipeBookComponent.class)
abstract class RecipeBookComponentMixin {
    @Unique private static final Identifier cozyui$recipeBookTexture = Identifier.withDefaultNamespace("textures/gui/recipe_book.png");
    @Shadow @Final private List<RecipeBookTabButton> tabButtons;

    @WrapWithCondition(method = "extractRenderState", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blit(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIFFIIII)V"))
    private boolean cozyui$sidebar(GuiGraphicsExtractor graphics, RenderPipeline pipeline, Identifier texture,
                                   int x, int y, float u, float v, int width, int height, int textureWidth, int textureHeight,
                                   @Local(argsOnly = true, ordinal = 0) int mouseX, @Local(argsOnly = true, ordinal = 1) int mouseY,
                                   @Local(argsOnly = true) float partialTick, @Share("dockedTabs") LocalBooleanRef dockedTabs) {
        if (!texture.equals(cozyui$recipeBookTexture) || u != 1 || v != 1
                || !UiArt.RECIPE_SIDEBAR.matchesSize(width, height) || textureWidth != 256 || textureHeight != 256) return true;
        for (var tab : tabButtons) tab.extractRenderState(graphics, mouseX, mouseY, partialTick);
        dockedTabs.set(true);
        UiArt.RECIPE_SIDEBAR.draw(graphics, x, y);
        return false;
    }

    @WrapWithCondition(method = "extractRenderState", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/gui/screens/recipebook/RecipeBookTabButton;extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIF)V"))
    private boolean cozyui$keepLateTabs(RecipeBookTabButton tab, GuiGraphicsExtractor graphics, int mouseX, int mouseY,
                                        float partialTick, @Share("dockedTabs") LocalBooleanRef dockedTabs) {
        return !dockedTabs.get();
    }

    @WrapOperation(method = "initVisuals", at = @At(value = "NEW", target =
            "(Lnet/minecraft/client/gui/Font;IIIILnet/minecraft/network/chat/Component;)Lnet/minecraft/client/gui/components/EditBox;"))
    private EditBox cozyui$tagSearchBox(Font font, int x, int y, int width, int height, Component narration, Operation<EditBox> original) {
        if (width != 81 || height != 14) return original.call(font, x, y, width, height, narration);
        return new RecipeBookSearchBox(font, x, y, width, height, narration);
    }
}
