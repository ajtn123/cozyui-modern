// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.svg;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.TextureFormat;
import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;

/** Supplies only the texture view of Xaero's immediate-mode frame mesh. */
public final class MinimapFrameArt {
    // Xaero's normalized UVs address a logical 256-unit atlas, independent of texture resolution.
    private static final int VIEW_SIZE = 256;
    private static final int RASTER_SCALE = 4;
    static final Identifier SOURCE = SvgResources.id("compat/xaero/minimap_frame");
    private static final Identifier NATIVE = Identifier.fromNamespaceAndPath("xaerobetterpvp", "gui/minimap_frame.png");
    private static final Identifier FRAME = Identifier.fromNamespaceAndPath("cozyui_modern", "compat/xaero/minimap_frame");
    private static boolean installed;

    private MinimapFrameArt() {}

    public static Identifier texture(Identifier original) {
        return installed && NATIVE.equals(original) ? FRAME : original;
    }

    static SvgAtlas.Raster prepare(Resource resource) {
        try (var input = resource.open()) {
            return SvgAtlas.rasterize(SvgParser.parse(input, false), VIEW_SIZE, VIEW_SIZE, RASTER_SCALE);
        } catch (Exception ex) {
            LogUtils.getLogger().warn("Cannot prepare CozyUI Modern minimap frame {} from {}: {}", SOURCE, resource.sourcePackId(), ex.getMessage());
            return null;
        }
    }

    static void apply(SvgAtlas.Raster raster) {
        if (raster == null && !installed) return;
        var textures = Minecraft.getInstance().getTextureManager();
        if (installed) {
            textures.release(FRAME);
            installed = false;
        }
        if (raster == null) return;
        int width = raster.width(), height = raster.height();
        int[] pixels = raster.argb();
        try (var image = new NativeImage(width, height, false)) {
            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) image.setPixel(x, y, pixels[y * width + x]);
            }
            textures.register(FRAME, new FrameTexture(image));
            installed = true;
        } catch (RuntimeException ex) {
            LogUtils.getLogger().warn("Cannot upload CozyUI Modern minimap frame {}", SOURCE, ex);
        }
    }

    private static final class FrameTexture extends AbstractTexture {
        FrameTexture(NativeImage image) {
            var device = RenderSystem.getDevice();
            try {
                texture = device.createTexture(FRAME::toString, GpuTexture.USAGE_COPY_DST | GpuTexture.USAGE_TEXTURE_BINDING,
                        TextureFormat.RGBA8, image.getWidth(), image.getHeight(), 1, 1);
                textureView = device.createTextureView(texture);
                device.createCommandEncoder().writeToTexture(texture, image);
            } catch (RuntimeException | Error ex) {
                close();
                throw ex;
            }
        }
    }
}
