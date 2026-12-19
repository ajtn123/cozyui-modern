// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.svg;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;

/** Supplies only the texture of Xaero's immediate-mode frame mesh. No map data or icons enter this atlas. */
public final class MinimapFrameArt {
    // Xaero's normalized UVs still address a logical 256-unit atlas, independent of texture resolution.
    private static final int VIEW_SIZE = 256;
    private static final int RASTER_SCALE = 4;
    private static final Identifier SOURCE = SvgResources.id("compat/xaero/minimap_frame");
    private static final Identifier NATIVE = Identifier.fromNamespaceAndPath("xaerobetterpvp", "gui/minimap_frame.png");
    private static final Identifier FRAME = Identifier.fromNamespaceAndPath("cozyui_modern", "compat/xaero/minimap_frame");
    // Accessed only on the render thread. Resource reload replaces the entry even if the pixels are unchanged.
    private static SvgResources.Entry previous;
    private static boolean installed;

    private MinimapFrameArt() {}

    public static Identifier texture(Identifier original) {
        if (!NATIVE.equals(original)) return original;
        var entry = SvgResources.lookup(SOURCE);
        if (entry != previous) {
            previous = entry;
            refresh(entry);
        }
        return installed ? FRAME : original;
    }

    private static void refresh(SvgResources.Entry entry) {
        var textures = Minecraft.getInstance().getTextureManager();
        if (installed) {
            textures.release(FRAME);
            installed = false;
        }
        if (!(entry instanceof SvgResources.Ready ready)) return;
        int size = VIEW_SIZE * RASTER_SCALE;
        var image = new NativeImage(size, size, true);
        try {
            ready.picture().writeAtlas(image, RASTER_SCALE);
        } catch (IllegalArgumentException ex) {
            image.close();
            LogUtils.getLogger().warn("Cannot prepare CozyUI Modern minimap frame {}: {}", SOURCE, ex.getMessage());
            return;
        }
        // The texture manager owns the GPU view and image until the next replacement or shutdown.
        textures.register(FRAME, new DynamicTexture(FRAME::toString, image));
        installed = true;
    }
}
