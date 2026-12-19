// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import dev.ajtn123.cozyui.CreativePageButton;
import dev.ajtn123.cozyui.svg.CreativeInventoryArt;
import dev.ajtn123.cozyui.svg.UiArt;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.neoforge.client.gui.CreativeTabsScreenPage;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CreativeModeInventoryScreen.class)
abstract class CreativeInventoryScreenMixin {
    @Unique private static final String cozyui$backgroundBlit =
            "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blit(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIFFIIII)V";
    @Unique private static final String cozyui$spriteBlit =
            "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V";

    @Shadow private static CreativeModeTab selectedTab;
    @Shadow private CreativeTabsScreenPage currentPage;
    @Shadow protected abstract void extractTabButton(GuiGraphicsExtractor graphics, int mouseX, int mouseY, CreativeModeTab tab);
    @Shadow private boolean canScroll() { throw new AssertionError(); }

    @WrapOperation(method = "init", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/gui/components/Button$Builder;build()Lnet/minecraft/client/gui/components/Button;"), require = 2, allow = 2)
    private Button cozyui$pageButton(Button.Builder builder, Operation<Button> original) {
        return builder.build(CreativePageButton::new);
    }

    @Unique
    private @Nullable UiArt cozyui$panel() {
        var screen = (CreativeModeInventoryScreen) (Object) this;
        return CreativeInventoryArt.panelFor(selectedTab.getBackgroundTexture(), selectedTab.getType(),
                screen.getImageWidth(), screen.getImageHeight());
    }

    @Inject(method = "extractBackground", at = @At(value = "INVOKE", target = cozyui$backgroundBlit))
    private void cozyui$dockSelectedTab(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        // Draw the selected tab under the panel alongside the unselected tabs, as on Advancements.
        if (cozyui$panel() != null && currentPage.getVisibleTabs().contains(selectedTab)) {
            extractTabButton(graphics, mouseX, mouseY, selectedTab);
        }
    }

    @WrapWithCondition(method = "extractBackground", at = @At(value = "INVOKE", ordinal = 1, target =
            "Lnet/minecraft/client/gui/screens/inventory/CreativeModeInventoryScreen;extractTabButton(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IILnet/minecraft/world/item/CreativeModeTab;)V"))
    private boolean cozyui$keepLateSelectedTab(CreativeModeInventoryScreen screen, GuiGraphicsExtractor graphics,
                                              int mouseX, int mouseY, CreativeModeTab tab) {
        return cozyui$panel() == null;
    }

    @WrapWithCondition(method = "extractBackground", at = @At(value = "INVOKE", target = cozyui$backgroundBlit))
    private boolean cozyui$inventoryPanel(GuiGraphicsExtractor graphics, RenderPipeline pipeline, Identifier texture,
                                         int x, int y, float u, float v, int width, int height, int textureWidth, int textureHeight) {
        var panel = CreativeInventoryArt.panelFor(texture, selectedTab.getType(), width, height);
        if (panel == null) return true;
        CreativeInventoryArt.drawPanel(graphics, panel, x, y);
        return false;
    }

    @WrapWithCondition(method = "extractTabButton", at = @At(value = "INVOKE", target = cozyui$spriteBlit))
    private boolean cozyui$tabFace(GuiGraphicsExtractor graphics, RenderPipeline pipeline, Identifier sprite,
                                   int x, int y, int width, int height) {
        return cozyui$panel() == null || !CreativeInventoryArt.drawTab(graphics, sprite, x, y, width, height);
    }

    @WrapWithCondition(method = "extractBackground", at = @At(value = "INVOKE", target = cozyui$spriteBlit))
    private boolean cozyui$scrollThumb(GuiGraphicsExtractor graphics, RenderPipeline pipeline, Identifier sprite,
                                       int x, int y, int width, int height) {
        return cozyui$panel() == null || !CreativeInventoryArt.drawScroller(graphics, sprite, x, y, width, height, canScroll());
    }
}
