// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.svg;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import icyllis.modernui.mc.MuiModApi;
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
    public static final RenderPipeline PIPELINE = RenderPipeline.builder(RenderPipelines.GUI_SNIPPET)
            .withLocation(Identifier.fromNamespaceAndPath("cozyui_modern", "pipeline/svg"))
            .withVertexShader(SHADER).withFragmentShader(SHADER).withCull(false)
            .withVertexFormat(DefaultVertexFormat.POSITION_COLOR_TEX_LIGHTMAP, VertexFormat.Mode.QUADS)
            .build();

    /** Uses the existing GUI pose and scissor. The optional visible width clips, never resizes, the artwork. */
    public static void draw(GuiGraphicsExtractor graphics, SvgPicture.Prepared picture, int x, int y, int tint, int visibleWidth) {
        int width = Math.min(visibleWidth, picture.width);
        if (width <= 0 || picture.gui.length == 0 || tint >>> 24 == 0) return;
        var api = MuiModApi.get();
        var pose = new Matrix3x2f(graphics.pose()).translate(x, y);
        var viewport = new ScreenRectangle(0, 0, width, picture.height);
        var bounds = viewport.transformMaxBounds(pose);
        var clip = api.peekScissorStack(graphics);
        if (clip != null) bounds = bounds.intersection(clip);
        if (bounds != null) api.submitGuiElementRenderState(graphics, new State(picture, pose, picture.animatedTint(tint),
                width == picture.width && picture.insideViewport ? clip : bounds, bounds));
    }

    private record State(SvgPicture.Prepared picture, Matrix3x2fc pose, int tint, ScreenRectangle scissorArea,
                         ScreenRectangle bounds) implements GuiElementRenderState {
        @Override public RenderPipeline pipeline() { return PIPELINE; }
        @Override public TextureSetup textureSetup() { return TextureSetup.noTexture(); }
        @Override public void buildVertices(VertexConsumer out) {
            for (var v : picture.gui) {
                // Avoid a temporary Vector2f for every vertex.
                float x = Math.fma(pose.m00(), v.x(), Math.fma(pose.m10(), v.y(), pose.m20()));
                float y = Math.fma(pose.m01(), v.x(), Math.fma(pose.m11(), v.y(), pose.m21()));
                out.addVertex(x, y, 0).setColor(tint == -1 ? v.color() : ARGB.multiply(tint, v.color()))
                        .setUv(v.u(), v.v()).setUv2(v.rx(), v.ry());
            }
        }
    }

    private GuiSvg() {}
}
