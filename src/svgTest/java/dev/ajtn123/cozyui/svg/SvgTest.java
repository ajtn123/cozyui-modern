// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.svg;

import java.io.ByteArrayInputStream;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import javax.xml.stream.XMLOutputFactory;
import javax.xml.stream.XMLStreamException;

final class SvgTest {
    public static void main(String[] args) throws Exception {
        testPrimitives();
        testNormalization();
        testMesh();
        testRejectedInput();
        System.out.println("SVG parser, preprocessing and tessellation checks passed");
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

    private static void testRejectedInput() throws Exception {
        for (String body : new String[]{
                "<image href='file:///not-an-svg'/>", "<rect width='2' height='3' opacity='0.5'/>",
                "<rect width='2px' height='3'/>", "<rect width='1e100' height='3'/>",
                "<g transform='rotate(15)'/>", "<polygon points='0 0 2 0 2 2'/>",
                "<path d='M0 0 L8 8 L0 6 L8 0 Z'/>", "<path d='M0 0 L5 0 L0 5 Z M0 0 Z'/>",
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
