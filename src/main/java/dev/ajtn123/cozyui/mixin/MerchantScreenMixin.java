// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import dev.ajtn123.cozyui.svg.ContainerArt;
import dev.ajtn123.cozyui.svg.TablerGlyph;
import dev.ajtn123.cozyui.svg.UiArt;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.MerchantScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(MerchantScreen.class)
abstract class MerchantScreenMixin {
    @Unique private static final Identifier cozyui$texture = Identifier.withDefaultNamespace("textures/gui/container/villager.png");
    @Unique private static final Identifier cozyui$outOfStock = Identifier.withDefaultNamespace("container/villager/out_of_stock");
    @Unique private static final int cozyui$arrowColor = 0xfff3f5fa;
    @Unique private static final int cozyui$warningColor = 0xffff8275;
    @Shadow private int shopItem;

    @WrapWithCondition(method = "extractBackground", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blit(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIFFIIII)V"))
    private boolean cozyui$panel(GuiGraphicsExtractor graphics, RenderPipeline pipeline, Identifier texture,
                                 int x, int y, float u, float v, int width, int height, int textureWidth, int textureHeight,
                                 @Share("ownPanel") LocalBooleanRef ownPanel) {
        if (!cozyui$texture.equals(texture) || u != 0 || v != 0 || !UiArt.MERCHANT_WORKSTATION.matchesSize(width, height)) return true;
        var menu = ((MerchantScreen) (Object) this).getMenu();
        var offers = menu.getOffers();
        ContainerArt.drawPlayerInventory(graphics, x, y, menu.getSlot(3));
        if (UiArt.MERCHANT_WORKSTATION.draw(graphics, x, y)) {
            boolean soldOut = shopItem >= 0 && shopItem < offers.size() && offers.get(shopItem).isOutOfStock();
            cozyui$drawIcon(graphics, soldOut ? TablerGlyph.X : TablerGlyph.ARROW_RIGHT, x + 200, y + 46);
        }
        ownPanel.set(true);
        return false;
    }

    @WrapWithCondition(method = "extractBackground", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V"))
    private boolean cozyui$stock(GuiGraphicsExtractor graphics, RenderPipeline pipeline, Identifier sprite,
                                 int x, int y, int width, int height, @Share("ownPanel") LocalBooleanRef ownPanel) {
        return !ownPanel.get() || !cozyui$outOfStock.equals(sprite)
                || width != 28 || height != 21;
    }

    @WrapWithCondition(method = {"extractButtonArrows", "extractAndDecorateCostA"}, at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V"))
    private boolean cozyui$offerIcon(GuiGraphicsExtractor graphics, RenderPipeline pipeline, Identifier sprite,
                                     int x, int y, int width, int height) {
        if (!cozyui$nativeSize() || !sprite.getNamespace().equals("minecraft")) return true;
        TablerGlyph glyph = switch (sprite.getPath()) {
            case "container/villager/trade_arrow" -> TablerGlyph.ARROW_RIGHT;
            case "container/villager/trade_arrow_out_of_stock" -> TablerGlyph.X;
            case "container/villager/discount_strikethrough" -> TablerGlyph.MINUS;
            default -> null;
        };
        boolean price = glyph == TablerGlyph.MINUS;
        if (glyph == null || (price ? width != 9 || height != 2 : width != 10 || height != 9)) return true;
        cozyui$drawIcon(graphics, glyph, x + width / 2f, y + height / 2f + (price ? 0 : 1));
        return false;
    }

    @Unique
    private static void cozyui$drawIcon(GuiGraphicsExtractor graphics, TablerGlyph glyph, float x, float y) {
        glyph.drawCentered(graphics, x, y, TablerGlyph.Size.COMPACT,
                glyph == TablerGlyph.ARROW_RIGHT ? cozyui$arrowColor : cozyui$warningColor, true);
    }

    @WrapWithCondition(method = "extractProgressBar", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V"))
    private boolean cozyui$xpTrack(GuiGraphicsExtractor graphics, RenderPipeline pipeline, Identifier sprite,
                                  int x, int y, int width, int height) {
        var art = UiArt.MERCHANT_XP_TRACK;
        if (!cozyui$nativeSize() || !art.matchesSize(width, height)
                || !sprite.getNamespace().equals("minecraft") || !sprite.getPath().equals("container/villager/experience_bar_background")) return true;
        art.draw(graphics, x, y);
        return false;
    }

    @WrapWithCondition(method = "extractProgressBar", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIIIIIII)V"))
    private boolean cozyui$xpSlice(GuiGraphicsExtractor graphics, RenderPipeline pipeline, Identifier sprite,
                                  int spriteWidth, int spriteHeight, int u, int v, int x, int y, int width, int height) {
        if (!cozyui$nativeSize() || !sprite.getNamespace().equals("minecraft")) return true;
        UiArt art = switch (sprite.getPath()) {
            case "container/villager/experience_bar_current" -> UiArt.MERCHANT_XP_FILL;
            case "container/villager/experience_bar_result" -> UiArt.MERCHANT_XP_PREVIEW;
            default -> null;
        };
        if (art == null || !art.matchesSize(spriteWidth, spriteHeight) || v != 0 || height != spriteHeight
                || u < 0 || width < 0 || u + width > spriteWidth) return true;
        // Minecraft supplies the same source and destination offsets for the projected segment.
        if (width > 0) art.drawSlice(graphics, x - u, y, u, u + width);
        return false;
    }

    @WrapWithCondition(method = "extractScroller", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V"))
    private boolean cozyui$scrollThumb(GuiGraphicsExtractor graphics, RenderPipeline pipeline, Identifier sprite,
                                      int x, int y, int width, int height) {
        if (!cozyui$nativeSize() || !sprite.getNamespace().equals("minecraft")) return true;
        UiArt art = switch (sprite.getPath()) {
            case "container/villager/scroller" -> UiArt.MERCHANT_SCROLLER;
            case "container/villager/scroller_disabled" -> UiArt.MERCHANT_SCROLLER_DISABLED;
            default -> null;
        };
        if (art == null || !art.matchesSize(width, height)) return true;
        art.draw(graphics, x, y);
        return false;
    }

    @WrapWithCondition(method = "extractLabels", at = @At(value = "INVOKE", ordinal = 2, target =
            "Lnet/minecraft/client/gui/GuiGraphicsExtractor;text(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;IIIZ)V"))
    private boolean cozyui$inventoryLabel(GuiGraphicsExtractor graphics, Font font, Component text,
                                          int x, int y, int color, boolean shadow) {
        return !cozyui$nativeSize();
    }

    @Unique
    private boolean cozyui$nativeSize() {
        var screen = (MerchantScreen) (Object) this;
        return UiArt.MERCHANT_WORKSTATION.matchesSize(screen.getImageWidth(), screen.getImageHeight());
    }
}
