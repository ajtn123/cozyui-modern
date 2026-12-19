// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.svg;

import java.io.ByteArrayInputStream;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;
import javax.xml.stream.XMLOutputFactory;
import javax.xml.stream.XMLStreamException;

final class SvgTest {
    public static void main(String[] args) throws Exception {
        testPrimitives();
        testNormalization();
        testFillOpacity();
        testFillAnimation();
        testTranslationAnimation();
        testMesh();
        testAtlas();
        testBakedAtlas(Path.of(args[0]));
        testRejectedInput();
        System.out.println("SVG parser, preprocessing, animation, tessellation and atlas checks passed");
    }

    private static void testPrimitives() throws Exception {
        var svg = parse("""
                <g fill="#abcdef" transform="translate(1, 2)">
                  <rect x="2" y="3" width="10" height="9" rx="2"/>
                  <g transform="translate(3)" fill="#ffffff"><circle r="2"/></g>
                  <ellipse cx="2" cy="1" rx="2" ry="3"/>
                  <line x2="5" stroke="#123456" stroke-width="2"/>
                  <rect width="1" height="1" fill="none"/>
                </g>
                """, false);
        var shapes = svg.shapes();
        need(shapes.size() == 4, "invisible shape dropped");
        need(shapes.get(0).equals(new Svg.Rect(3, 5, 10, 9, 2, 0xffabcdef)), "rect/group style");
        need(shapes.get(1).equals(new Svg.Ellipse(4, 2, 2, 2, -1)), "nested transform and override");
        need(shapes.get(2).equals(new Svg.Ellipse(3, 3, 2, 3, 0xffabcdef)), "ellipse radii");
        need(shapes.get(3).equals(new Svg.Line(new Svg.Point(1, 2), new Svg.Point(6, 2), 2, 0xff123456)), "line stroke");
    }

    private static void testNormalization() throws Exception {
        var svg = parse("""
                <polygon points="1,2 8,2 8,7 1,7"/>
                <path d="M 1 2 V 7 H 8 V 2 Z"/>
                <path d="M 5 2 A 3 3 0 0 1 5 8 A 3 3 0 0 1 5 2 Z"/>
                <polyline points="0,0 3,0 1,3"/>
                """, true);
        need(svg.shapes().get(0).equals(new Svg.Rect(1, 2, 7, 5, 0, 0xff000000)), "recognize rectangle");
        need(svg.shapes().get(1).equals(svg.shapes().get(0)), "recognize rectangle in opposite winding");
        need(svg.shapes().get(2).equals(new Svg.Ellipse(5, 5, 3, 3, 0xff000000)), "recognize circle");
        need(svg.shapes().get(3) instanceof Svg.Path, "filled polyline becomes closed path");
        var buffer = new StringWriter();
        var writer = XMLOutputFactory.newDefaultFactory().createXMLStreamWriter(buffer);
        PreprocessSvg.write(writer, svg);
        writer.close();
        need(svg.equals(read(buffer.toString(), false)), "normalized SVG round trip");
        var attributed = read("<!-- Original artist -->" + buffer, true);
        need(attributed.comments().equals(java.util.List.of(" Original artist ")), "authoring comments retained");
    }

    private static void testFillOpacity() throws Exception {
        var svg = parse("""
                <g fill="#273849" fill-opacity="0.5">
                  <rect width="3" height="3"/>
                  <g><circle r="2" fill-opacity="0.75"/></g>
                  <ellipse rx="2" ry="3" fill-opacity="0"/>
                  <path d="M 0 0 H 8 V 2 H 2 V 8 H 0 Z"/>
                  <line x2="4" stroke="#273849"/>
                </g>
                """, true);
        var shapes = svg.shapes();
        need(shapes.size() == 4, "transparent fill dropped");
        need(shapes.get(0).color() == 0x80273849, "group fill-opacity");
        need(shapes.get(1).color() == 0xbf273849, "child overrides, rather than multiplies, fill-opacity");
        need(shapes.get(2).color() == 0x80273849, "path fill-opacity");
        need(shapes.get(3).color() == 0xff273849, "fill-opacity does not affect line strokes");
        var buffer = new StringWriter();
        var writer = XMLOutputFactory.newDefaultFactory().createXMLStreamWriter(buffer);
        PreprocessSvg.write(writer, svg);
        writer.close();
        need(svg.equals(read(buffer.toString(), false)), "normalized SVG preserves fill alpha");
    }

    private static void testFillAnimation() throws Exception {
        String attrs = "attributeName='fill' values='#102030;#90a0b0;#102030' dur='1.5s' repeatCount='indefinite'";
        String animate = "<animate " + attrs + "/>";
        String rect = "<rect width='10' height='3' fill='#102030' fill-opacity='0.5'>" + animate + "</rect>";
        var svg = parse(rect, true);
        var animation = svg.animation().timing();
        need(animation.durationNanos() == 1_500_000_000L, "clock duration in seconds");
        need(animation.colorAt(0) == 0xff102030, "animation starts at first keyframe");
        need(animation.colorAt(375_000_000) == 0xff506070, "interpolate RGB channels");
        need(animation.colorAt(750_000_000) == 0xff90a0b0, "evenly spaced keyframes");
        need(animation.colorAt(1_875_000_000L) == 0xff506070, "animation loops");
        need(svg.shapes().getFirst().color() == 0x80102030, "authored fill and alpha retained");
        var buffer = new StringWriter();
        var writer = XMLOutputFactory.newDefaultFactory().createXMLStreamWriter(buffer);
        PreprocessSvg.write(writer, svg);
        writer.close();
        need(svg.equals(read(buffer.toString(), false)), "normalized SVG preserves the color animation");

        String filledPath = "<path d='M 0 0 L 3 0 L 2 3 Z'/>";
        String group = "<g fill='#102030'>" + animate + filledPath
                + "<g transform='translate(3 2)'><circle cx='1' cy='1' r='1' fill-opacity='0.5'/></g></g>";
        String staticRect = "<rect width='1' height='2' fill='#112233'/>";
        var mixed = parse(staticRect + group + staticRect, true);
        need(mixed.animation().from() == 1 && mixed.animation().to() == 3, "only the painter span of inherited fills animates");
        need(mixed.shapes().get(1) instanceof Svg.Path, "animated path retained");
        need(mixed.shapes().get(2).color() == 0x80102030, "descendant alpha retained");
        need(mixed.shapes().get(0).color() == 0xff112233 && mixed.shapes().get(3).color() == 0xff112233, "static siblings retained");
        for (String markup : new String[]{staticRect + group + staticRect, staticRect + rect + staticRect,
                "<g fill='#102030'>" + animate + filledPath + "</g>",
                "<path d='M 0 0 L 3 0 L 2 3 Z'>" + animate + "</path>", "<circle r='1'>" + animate + "</circle>"}) {
            var authored = parse(markup, true);
            var normalized = new StringWriter();
            var out = XMLOutputFactory.newDefaultFactory().createXMLStreamWriter(normalized);
            PreprocessSvg.write(out, authored);
            out.close();
            need(authored.equals(read(normalized.toString(), false)), "normalized SVG preserves animated fills: " + markup);
        }

        for (String bad : new String[]{
                rect.replace("attributeName='fill'", "attributeName='width'"),
                rect.replace("dur='1.5s'", "dur='0s'"), rect.replace("dur='1.5s'", "dur='500ms'"),
                rect.replace("repeatCount='indefinite'", "repeatCount='2'"),
                rect.replace("#102030;#90a0b0;#102030", "#102030;none"),
                rect.replace("<animate ", "<animate calcMode='discrete' "),
                rect.replace("<animate ", "<animate begin='1s' "),
                rect.replace("<animate ", "<animate keyTimes='0;0.5;1' "),
                rect.replace(animate, animate + animate),
                rect + rect,
                rect.replace("fill-opacity='0.5'", "fill-opacity='0'"),
                "<line x2='2' stroke='#ffffff'>" + animate + "</line>",
                "<g>" + animate + filledPath + "</g>",
                "<g fill='#001122'>" + filledPath + animate + "</g>",
                staticRect + "<g fill='#001122'>" + animate + "</g>",
                group.replace("fill-opacity='0.5'", "fill='#ffffff'"),
                group.replace(filledPath, "<line x2='2' stroke='#ffffff'/>"),
                rect.replace(animate, animate.replace("/>", ">" + filledPath + "</animate>")), animate
        }) {
            reject(() -> parse(bad, true), bad);
            reject(() -> parse(bad, false), bad);
        }
    }

    private static void testTranslationAnimation() throws Exception {
        String anim = "<animateTransform attributeName='transform' type='translate' values='-2 1;6,5;-2 1' dur='2s' repeatCount='indefinite'/>";
        String rect = "<rect width='3' height='2' fill='#112233'/>";
        String polygon = "<polygon points='0,0 3,0 1,2' fill='#556677' fill-opacity='0.5'/>";
        String group = "<g>" + anim + rect + polygon + "</g>";
        var svg = parse(rect + group + rect, true);
        var translation = svg.translation();
        need(svg.animation() == null && translation.from() == 1 && translation.to() == 3, "only the translated group moves");
        need(translation.timing().offsetAt(0).equals(new Svg.Point(-2, 1)), "translation starts at first offset");
        need(translation.timing().offsetAt(500_000_000).equals(new Svg.Point(2, 3)), "translation interpolates both axes");
        need(translation.timing().offsetAt(2_500_000_000L).equals(new Svg.Point(2, 3)), "translation loops");
        need(svg.shapes().get(2).color() == 0x80556677, "translation preserves fill and alpha");
        var normalized = new StringWriter();
        var writer = XMLOutputFactory.newDefaultFactory().createXMLStreamWriter(normalized);
        PreprocessSvg.write(writer, svg);
        writer.close();
        need(svg.equals(read(normalized.toString(), false)), "normalized SVG preserves motion, paint order, and geometry");
        need(parse(group.replace("-2 1;6,5;-2 1", "0;2;0"), true).translation().timing().offsetAt(1_000_000_000)
                .equals(new Svg.Point(2, 0)), "omitting the y offset defaults to zero");
        for (String bad : new String[]{
                group.replace("type='translate'", "type='rotate'"), group.replace("type='translate'", "type='scale'"),
                group.replace("type='translate'", "type='translate' additive='sum'"),
                group.replace("type='translate'", "type='translate' keyTimes='0;0.5;1'"),
                group.replace("-2 1;6,5;-2 1", "0;2px"), group.replace("-2 1;6,5;-2 1", "0;1 2 3"),
                group.replace("-2 1;6,5;-2 1", "0;"), group.replace("-2 1;6,5;-2 1", "0;999999"),
                group.replace("<g>", "<g transform='translate(1)'>"),
                rect.replace("/>", ">" + anim + "</rect>"), "<g>" + rect + anim + "</g>",
                "<g>" + anim + "</g>" + rect, "<g>" + anim + anim + rect + "</g>",
                group + "<rect width='1' height='1'><animate attributeName='fill' values='#000000;#ffffff' dur='1s' repeatCount='indefinite'/></rect>"
        }) {
            reject(() -> parse(bad, true), bad);
            reject(() -> parse(bad.replace(polygon, rect), false), bad);
        }
    }

    private static void testMesh() throws Exception {
        var svg = read("<svg xmlns='" + SvgParser.NS + "' viewBox='-4 -6 40 30'>"
                + "<path d='M 0 0 H 8 V 2 H 2 V 8 H 0 Z'/></svg>", false);
        var path = (Svg.Path) svg.shapes().getFirst();
        for (int scale : new int[]{1, 2, 4}) {
            var mesh = SvgMesh.build(path, -svg.x(), -svg.y(), scale);
            int n = mesh.opaqueVertices();
            need(n == 6 && mesh.indices().length == 48, "one fill and one fringe");
            float[] xy = mesh.xy();
            need(xy[0] == 4 && xy[1] == 6 && xy[2] == 12 && xy[3] == 6, "translation without artwork scaling");
            short[] index = mesh.indices();
            double area = 0;
            for (int i = 0; i < (n - 2) * 3; i += 3) {
                int a = 2 * index[i], b = 2 * index[i + 1], c = 2 * index[i + 2];
                need(a < n * 2 && b < n * 2 && c < n * 2, "fill triangle uses opaque vertices only");
                area += ((xy[b] - xy[a]) * (xy[c + 1] - xy[a + 1]) - (xy[b + 1] - xy[a + 1]) * (xy[c] - xy[a])) / 2;
            }
            need(area == 28, "concave triangulation covers the contour exactly");
            need(xy[2 * n] == 4 - 1f / scale && xy[2 * n + 1] == 6 - 1f / scale, "fringe is one device pixel wide");
            for (int i = (n - 2) * 3; i < index.length; i += 3) {
                need(index[i] < n && index[i + 1] >= n, "fringe connects opaque edge to transparent vertices");
            }
        }
        var curve = (Svg.Path) parse("<path d='M 0 8 Q 4 0 8 8 Z'/>", false).shapes().getFirst();
        int small = SvgMesh.build(curve, 0, 0, 1).opaqueVertices();
        need(SvgMesh.build(curve, 0, 0, 4).opaqueVertices() > small, "curve adapts to GUI scale");
    }

    private static void testAtlas() throws Exception {
        var source = parse("""
                <rect x="1.125" y="1" width="2" height="2" fill="#ff0000" fill-opacity="0.5"/>
                <path fill="#0033cc" d="M 4 8 Q 6 4 8 8 Z"/>
                """, false);
        var frame = SvgAtlas.rasterize(source, 10, 10, 4);
        need(frame.width() == 40 && frame.height() == 40, "atlas resolution is independent of the viewBox");
        need(frame.argb()[6 * 40 + 3] == 0, "transparent margin");
        need(frame.argb()[6 * 40 + 4] == 0x40ff0000, "AA scales alpha without darkening straight RGB");
        need(frame.argb()[6 * 40 + 6] == 0x80ff0000, "rail keeps its authored alpha");
        need(frame.argb()[30 * 40 + 24] == 0xff0033cc, "quadratic corner is filled");
        need(frame.argb()[20 * 40 + 24] == 0, "quadratic corner stays hollow outside its path");
        reject(() -> SvgAtlas.rasterize(source, 9, 10, 4), "atlas with a mismatched viewBox");
        reject(() -> SvgAtlas.rasterize(parse("<rect x='9' width='2' height='2'/>", false), 10, 10, 4), "out-of-bounds atlas shape");
        reject(() -> SvgAtlas.rasterize(parse("<circle cx='4' cy='4' r='2'/>", false), 10, 10, 4), "unsupported atlas primitive");
    }

    private static void testBakedAtlas(Path generated) throws Exception {
        var frame = ImageIO.read(generated.resolve("assets/xaerobetterpvp/gui/minimap_frame.png").toFile());
        need(frame != null && frame.getWidth() == 1024 && frame.getHeight() == 1024 && frame.getColorModel().hasAlpha(),
                "minimap builds as a 1024-square transparent PNG at its native path");
        need(!Files.exists(generated.resolve("assets/cozyui_modern/svg/compat/xaero/minimap_frame.svg")),
                "the build does not ship the texture-only source SVG");
    }

    private static void testRejectedInput() throws Exception {
        for (String body : new String[]{
                "<image href='file:///not-an-svg'/>", "<rect width='2' height='3' opacity='0.5'/>",
                "<rect width='2' height='3' fill-opacity='-0.1'/>", "<rect width='2' height='3' fill-opacity='1.1'/>",
                "<rect width='2' height='3' fill-opacity='50%'/>", "<line x2='2' stroke='#000000' stroke-opacity='0.5'/>",
                "<rect width='2px' height='3'/>", "<rect width='1e100' height='3'/>",
                "<g transform='rotate(15)'/>", "<polygon points='0 0 2 0 2 2'/>",
                "<path d='M0 0 L8 8 L0 6 L8 0 Z'/>", "<path d='M0 0 H8 V8 L4 0 L0 8 Z'/>",
                "<path d='M0 0 L5 0 L0 5 Z M0 0 Z'/>",
                "<path d='M0 0 A2 2 0 0 1 1 1 Z'/>", "<path d='M,0 0 L5 0 L0 5 Z'/>",
                "<rect width='2' height='3'><circle r='1'/></rect>", "<use xmlns='urn:unknown'/>"
        }) {
            reject(() -> parse(body, false), body);
            if (!body.startsWith("<polygon")) reject(() -> parse(body, true), body);
        }
        reject(() -> read("<!DOCTYPE svg [<!ENTITY external SYSTEM 'file:///should-not-open'>]>"
                + "<svg xmlns='" + SvgParser.NS + "' viewBox='0 0 1 1'>&external;</svg>", false), "DTD and external entity");
    }

    private static Svg parse(String body, boolean authoring) throws Exception {
        return read("<svg xmlns='" + SvgParser.NS + "' viewBox='0 0 10 10'>" + body + "</svg>", authoring);
    }

    private static Svg read(String xml, boolean authoring) throws Exception {
        return SvgParser.parse(new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8)), authoring);
    }

    private interface Check { void run() throws Exception; }
    private static void reject(Check test, String reason) throws Exception {
        try { test.run(); }
        catch (IllegalArgumentException | XMLStreamException expected) { return; }
        throw new AssertionError("accepted " + reason);
    }

    private static void need(boolean result, String message) {
        if (!result) throw new AssertionError(message);
    }
}
