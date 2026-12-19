// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.svg;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.ColorTargetState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexFormatElement;
import icyllis.modernui.mc.MuiModApi;
import java.util.function.Consumer;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import org.joml.Matrix3x2f;
import org.joml.Matrix3x2fc;

/** Modern UI's Minecraft bridge submits one painter-ordered batch to the regular GUI pass. */
public final class GuiSvg {
    private static final Identifier SHADER = Identifier.fromNamespaceAndPath("cozyui_modern", "core/svg");
    private static final RenderPipeline PIPELINE = RenderPipeline.builder(RenderPipelines.GUI_SNIPPET)
            .withLocation(Identifier.fromNamespaceAndPath("cozyui_modern", "pipeline/svg"))
            .withVertexShader(SHADER).withFragmentShader(SHADER).withCull(false)
            .withVertexFormat(DefaultVertexFormat.POSITION_COLOR_TEX_LIGHTMAP, VertexFormat.Mode.QUADS)
            .build();
    private static final RenderPipeline INVERT_PIPELINE = RenderPipeline.builder(RenderPipelines.GUI_SNIPPET)
            .withLocation(Identifier.fromNamespaceAndPath("cozyui_modern", "pipeline/svg_invert"))
            .withVertexShader(SHADER).withFragmentShader(SHADER).withShaderDefine("COZYUI_INVERT").withCull(false)
            .withColorTargetState(new ColorTargetState(BlendFunction.INVERT))
            .withVertexFormat(DefaultVertexFormat.POSITION_COLOR_TEX_LIGHTMAP, VertexFormat.Mode.QUADS)
            .build();
    private static final Identifier INSET_SHADER = Identifier.fromNamespaceAndPath("cozyui_modern", "core/svg_inset_track");
    private static final RenderPipeline INSET_PIPELINE = RenderPipeline.builder(RenderPipelines.GUI_SNIPPET)
            .withLocation(Identifier.fromNamespaceAndPath("cozyui_modern", "pipeline/svg_inset_track"))
            .withVertexShader(INSET_SHADER).withFragmentShader(INSET_SHADER).withCull(false)
            .withVertexFormat(VertexFormat.builder()
                    .add("Position", VertexFormatElement.POSITION).add("Color", VertexFormatElement.COLOR)
                    .add("UV0", VertexFormatElement.UV0).add("UV1", VertexFormatElement.UV1).add("UV2", VertexFormatElement.UV2)
                    .build(), VertexFormat.Mode.QUADS)
            .build();

    public static void registerPipelines(Consumer<RenderPipeline> register) {
        register.accept(PIPELINE);
        register.accept(INVERT_PIPELINE);
        register.accept(INSET_PIPELINE);
    }

    /** Uses the existing GUI pose and scissor. The optional visible width clips, never resizes, the artwork. */
    public static void draw(GuiGraphicsExtractor graphics, SvgPicture.Prepared picture, int x, int y, int tint, int visibleWidth) {
        draw(graphics, picture, x, y, tint, 0, visibleWidth);
    }

    static void draw(GuiGraphicsExtractor graphics, SvgPicture.Prepared picture, int x, int y, int tint, int from, int to) {
        drawRegion(graphics, picture, x, y, tint, from, to, 0, false);
    }

    static void drawRegion(GuiGraphicsExtractor graphics, SvgPicture.Prepared picture, int x, int y, int tint,
                           int from, int to, int fromY, boolean invert) {
        int start = Math.max(0, from), top = Math.max(0, fromY);
        int width = Math.min(to, picture.width) - start, height = picture.height - top;
        if (width <= 0 || height <= 0 || picture.gui.length == 0 || tint >>> 24 == 0) return;
        var api = MuiModApi.get();
        var pose = new Matrix3x2f(graphics.pose()).translate(x, y);
        var viewport = new ScreenRectangle(start, top, width, height);
        var bounds = viewport.transformMaxBounds(pose);
        var clip = api.peekScissorStack(graphics);
        if (clip != null) bounds = bounds.intersection(clip);
        if (bounds != null) {
            long elapsed = picture.animationTime();
            Svg.Point offset = picture.animatedOffset(elapsed);
            boolean wholePicture = width == picture.width && height == picture.height && picture.insideViewport && offset == null;
            RenderPipeline pipeline = invert ? INVERT_PIPELINE : picture.insetTrack == null ? PIPELINE : INSET_PIPELINE;
            api.submitGuiElementRenderState(graphics, new State(picture, pose, tint, picture.animatedTint(tint, elapsed), offset, pipeline,
                    wholePicture ? clip : bounds, bounds));
        }
    }

    private record State(SvgPicture.Prepared picture, Matrix3x2fc pose, int tint, int animatedTint, Svg.Point offset, RenderPipeline pipeline,
                         ScreenRectangle scissorArea, ScreenRectangle bounds) implements GuiElementRenderState {
        @Override public TextureSetup textureSetup() { return TextureSetup.noTexture(); }
        @Override public void buildVertices(VertexConsumer out) {
            var inset = picture.insetTrack;
            int center = inset == null ? 0 : tint(inset.centerColor(), tint);
            for (int i = 0; i < picture.gui.length; i++) {
                var v = picture.gui[i];
                boolean animated = picture.guiAnimated.contains(i);
                float vx = v.x(), vy = v.y();
                if (animated && offset != null) {
                    vx += (float)offset.x();
                    vy += (float)offset.y();
                }
                // Avoid a temporary Vector2f for every vertex.
                float x = Math.fma(pose.m00(), vx, Math.fma(pose.m10(), vy, pose.m20()));
                float y = Math.fma(pose.m01(), vx, Math.fma(pose.m11(), vy, pose.m21()));
                int modulation = animated ? animatedTint : tint;
                out.addVertex(x, y, 0).setColor(tint(v.color(), modulation)).setUv(v.u(), v.v());
                if (inset == null) {
                    out.setUv2(v.rx(), v.ry());
                } else {
                    // Pack the inner ARGB into the two shorts normally used for the overlay UV.
                    out.setUv1(center & 65535, center >>> 16).setUv2(inset.outerRadius(), inset.innerRadius());
                }
            }
        }

        private static int tint(int color, int modulation) { return modulation == -1 ? color : ARGB.multiply(modulation, color); }
    }

    private GuiSvg() {}
}
