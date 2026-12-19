// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.svg;

import static dev.ajtn123.cozyui.svg.Svg.*;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import javax.imageio.ImageIO;
import javax.xml.stream.XMLOutputFactory;
import javax.xml.stream.XMLStreamWriter;

final class PreprocessSvg {
    private static final Path MINIMAP_SVG = Path.of("assets/cozyui_modern/svg/compat/xaero/minimap_frame.svg");
    private static final Path MINIMAP_PNG = Path.of("assets/xaerobetterpvp/gui/minimap_frame.png");

    public static void main(String[] args) throws Exception {
        var sources = Path.of(args[0]);
        var output = Path.of(args[1]);
        if (Files.exists(output)) {
            try (var files = Files.walk(output)) {
                for (var file : files.sorted(Comparator.reverseOrder()).toList()) Files.delete(file);
            }
        }
        try (var files = Files.walk(sources)) {
            for (var source : files.filter(Files::isRegularFile).sorted().toList()) {
                if (!source.toString().endsWith(".svg")) continue;
                var relative = sources.relativize(source);
                try (var input = Files.newInputStream(source)) {
                    var svg = SvgParser.parse(input, true);
                    if (relative.equals(MINIMAP_SVG)) {
                        // Xaero's normalized UVs address a logical 256-unit atlas, regardless of resolution.
                        writePng(output.resolve(MINIMAP_PNG), SvgAtlas.rasterize(svg, 256, 256, 4));
                        continue;
                    }
                    var target = output.resolve(relative);
                    Files.createDirectories(target.getParent());
                    try (var stream = Files.newOutputStream(target)) {
                        var writer = XMLOutputFactory.newDefaultFactory().createXMLStreamWriter(stream, "UTF-8");
                        write(writer, svg);
                        writer.close();
                    }
                    // Validate exactly what the client sees, not just the authoring input.
                    try (var generated = Files.newInputStream(target)) { SvgParser.parse(generated, false); }
                } catch (Exception ex) {
                    throw new IOException(source + ": " + ex.getMessage(), ex);
                }
            }
        }
    }

    private static void writePng(Path target, SvgAtlas.Raster raster) throws IOException {
        var image = new BufferedImage(raster.width(), raster.height(), BufferedImage.TYPE_INT_ARGB);
        image.setRGB(0, 0, raster.width(), raster.height(), raster.argb(), 0, raster.width());
        Files.createDirectories(target.getParent());
        try (var stream = Files.newOutputStream(target)) {
            if (!ImageIO.write(image, "PNG", stream)) throw new IOException("No PNG writer available");
        }
    }

    static void write(XMLStreamWriter out, Svg svg) throws Exception {
        for (String comment : svg.comments()) {
            out.writeComment(comment);
            out.writeCharacters("\n");
        }
        out.writeStartElement("svg");
        out.writeDefaultNamespace(SvgParser.NS);
        out.writeAttribute("viewBox", svg.x() + " " + svg.y() + " " + svg.width() + " " + svg.height());
        AnimatedFill animation = svg.animation();
        AnimatedTranslation motion = svg.translation();
        boolean grouped = animation != null && animation.to() - animation.from() > 1;
        for (int i = 0; i < svg.shapes().size(); i++) {
            Shape shape = svg.shapes().get(i);
            boolean animated = animation != null && animation.contains(i);
            boolean moving = motion != null && i >= motion.from() && i < motion.to();
            if (grouped && i == animation.from()) {
                out.writeCharacters("\n  ");
                out.writeStartElement("g");
                out.writeAttribute("fill", hex(shape.color()));
                writeAnimation(out, animation.timing());
            }
            if (motion != null && i == motion.from()) {
                out.writeCharacters("\n  ");
                out.writeStartElement("g");
                writeTranslation(out, motion.timing());
            }
            out.writeCharacters((animated && grouped) || moving ? "\n    " : "\n  ");
            boolean inline = animated && !grouped;
            switch (shape) {
                case Rect r -> {
                    element(out, "rect", inline);
                    attr(out, "x", r.x()); attr(out, "y", r.y());
                    attr(out, "width", r.width()); attr(out, "height", r.height());
                    if (r.radius() > 0) attr(out, "rx", r.radius());
                }
                case Ellipse e -> {
                    element(out, e.rx() == e.ry() ? "circle" : "ellipse", inline);
                    attr(out, "cx", e.x()); attr(out, "cy", e.y());
                    if (e.rx() == e.ry()) attr(out, "r", e.rx());
                    else { attr(out, "rx", e.rx()); attr(out, "ry", e.ry()); }
                }
                case Line l -> {
                    out.writeEmptyElement("line");
                    attr(out, "x1", l.from().x()); attr(out, "y1", l.from().y());
                    attr(out, "x2", l.to().x()); attr(out, "y2", l.to().y()); attr(out, "stroke-width", l.width());
                }
                case Svg.Path p -> {
                    element(out, "path", inline);
                    var data = new StringBuilder("M");
                    append(data, p.start());
                    for (var segment : p.segments()) {
                        data.append(segment.control() == null ? " L" : " Q");
                        if (segment.control() != null) append(data, segment.control());
                        append(data, segment.end());
                    }
                    out.writeAttribute("d", data.append(" Z").toString());
                }
            }
            if (!animated || !grouped) out.writeAttribute(shape instanceof Line ? "stroke" : "fill", hex(shape.color()));
            int alpha = shape.color() >>> 24;
            if (!(shape instanceof Line) && alpha != 255) out.writeAttribute("fill-opacity", Double.toString(alpha / 255.0));
            if (inline) writeAnimation(out, animation.timing());
            if (inline || (grouped && i + 1 == animation.to()) || (moving && i + 1 == motion.to())) {
                out.writeCharacters("\n  ");
                out.writeEndElement();
            }
        }
        out.writeCharacters("\n");
        out.writeEndElement();
    }

    private static void element(XMLStreamWriter out, String name, boolean hasChild) throws Exception {
        if (hasChild) out.writeStartElement(name);
        else out.writeEmptyElement(name);
    }

    private static void writeAnimation(XMLStreamWriter out, FillAnimation animation) throws Exception {
        out.writeCharacters("\n    ");
        out.writeEmptyElement("animate");
        out.writeAttribute("attributeName", "fill");
        out.writeAttribute("values", String.join(";", animation.colors().stream().map(PreprocessSvg::hex).toList()));
        writeTiming(out, animation.durationNanos());
    }

    private static void writeTranslation(XMLStreamWriter out, TranslationAnimation animation) throws Exception {
        out.writeCharacters("\n    ");
        out.writeEmptyElement("animateTransform");
        out.writeAttribute("attributeName", "transform");
        out.writeAttribute("type", "translate");
        out.writeAttribute("values", String.join(";", animation.offsets().stream().map(p -> p.x() + " " + p.y()).toList()));
        writeTiming(out, animation.durationNanos());
    }

    private static void writeTiming(XMLStreamWriter out, long duration) throws Exception {
        out.writeAttribute("dur", BigDecimal.valueOf(duration, 9).stripTrailingZeros().toPlainString() + "s");
        out.writeAttribute("calcMode", "linear");
        out.writeAttribute("repeatCount", "indefinite");
    }

    private static String hex(int color) { return "#%06x".formatted(color & 0xffffff); }

    private static void attr(XMLStreamWriter out, String name, double value) throws Exception {
        out.writeAttribute(name, Double.toString(value));
    }

    private static void append(StringBuilder data, Point point) {
        data.append(' ').append(point.x()).append(' ').append(point.y());
    }
}
