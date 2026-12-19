// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.svg;

import static dev.ajtn123.cozyui.svg.Svg.*;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.util.Comparator;
import javax.xml.stream.XMLOutputFactory;
import javax.xml.stream.XMLStreamWriter;

final class PreprocessSvg {
    public static void main(String[] args) throws Exception {
        var sources = java.nio.file.Path.of(args[0]);
        var output = java.nio.file.Path.of(args[1]);
        if (Files.exists(output)) {
            try (var files = Files.walk(output)) {
                for (var file : files.sorted(Comparator.reverseOrder()).toList()) Files.delete(file);
            }
        }
        try (var files = Files.walk(sources)) {
            for (var source : files.filter(Files::isRegularFile).sorted().toList()) {
                if (!source.toString().endsWith(".svg")) continue;
                var target = output.resolve(sources.relativize(source));
                try (var input = Files.newInputStream(source)) {
                    var svg = SvgParser.parse(input, true);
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

    static void write(XMLStreamWriter out, Svg svg) throws Exception {
        for (String comment : svg.comments()) {
            out.writeComment(comment);
            out.writeCharacters("\n");
        }
        out.writeStartElement("svg");
        out.writeDefaultNamespace(SvgParser.NS);
        out.writeAttribute("viewBox", svg.x() + " " + svg.y() + " " + svg.width() + " " + svg.height());
        FillAnimation animation = svg.animation();
        for (Shape shape : svg.shapes()) {
            out.writeCharacters("\n  ");
            switch (shape) {
                case Rect r -> {
                    if (animation == null) out.writeEmptyElement("rect");
                    else out.writeStartElement("rect");
                    attr(out, "x", r.x()); attr(out, "y", r.y());
                    attr(out, "width", r.width()); attr(out, "height", r.height());
                    if (r.radius() > 0) attr(out, "rx", r.radius());
                }
                case Ellipse e -> {
                    out.writeEmptyElement(e.rx() == e.ry() ? "circle" : "ellipse");
                    attr(out, "cx", e.x()); attr(out, "cy", e.y());
                    if (e.rx() == e.ry()) attr(out, "r", e.rx());
                    else { attr(out, "rx", e.rx()); attr(out, "ry", e.ry()); }
                }
                case Line l -> {
                    out.writeEmptyElement("line");
                    attr(out, "x1", l.from().x()); attr(out, "y1", l.from().y());
                    attr(out, "x2", l.to().x()); attr(out, "y2", l.to().y()); attr(out, "stroke-width", l.width());
                }
                case Path p -> {
                    out.writeEmptyElement("path");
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
            out.writeAttribute(shape instanceof Line ? "stroke" : "fill", hex(shape.color()));
            int alpha = shape.color() >>> 24;
            if (!(shape instanceof Line) && alpha != 255) out.writeAttribute("fill-opacity", Double.toString(alpha / 255.0));
            if (animation != null) {
                out.writeCharacters("\n    ");
                out.writeEmptyElement("animate");
                out.writeAttribute("attributeName", "fill");
                out.writeAttribute("values", String.join(";", animation.colors().stream().map(PreprocessSvg::hex).toList()));
                out.writeAttribute("dur", BigDecimal.valueOf(animation.durationNanos(), 9).stripTrailingZeros().toPlainString() + "s");
                out.writeAttribute("calcMode", "linear");
                out.writeAttribute("repeatCount", "indefinite");
                out.writeCharacters("\n  ");
                out.writeEndElement();
            }
        }
        out.writeCharacters("\n");
        out.writeEndElement();
    }

    private static String hex(int color) { return "#%06x".formatted(color & 0xffffff); }

    private static void attr(XMLStreamWriter out, String name, double value) throws Exception {
        out.writeAttribute(name, Double.toString(value));
    }

    private static void append(StringBuilder data, Point point) {
        data.append(' ').append(point.x()).append(' ').append(point.y());
    }
}
