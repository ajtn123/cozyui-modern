// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui.svg;

import static dev.ajtn123.cozyui.svg.Svg.*;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLStreamConstants;
import javax.xml.stream.XMLStreamException;

final class SvgParser {
    static final String NS = "http://www.w3.org/2000/svg";
    private static final int MAX_BYTES = 128 * 1024;
    private static final Pattern TRANSLATE = Pattern.compile("translate\\s*\\(([^()]*)\\)");
    private static final Pattern NUMBER = Pattern.compile("[+-]?(?:[0-9]+(?:\\.[0-9]*)?|\\.[0-9]+)(?:[eE][+-]?[0-9]+)?");
    private static final Pattern SECONDS = Pattern.compile("(?:[0-9]+(?:\\.[0-9]+)?|\\.[0-9]+)s");
    private static final Pattern HEX_COLOR = Pattern.compile("#[0-9A-Fa-f]{6}");

    static Svg parse(InputStream input, boolean authoring) throws IOException, XMLStreamException {
        byte[] bytes = input.readNBytes(MAX_BYTES + 1);
        if (bytes.length > MAX_BYTES) throw invalid("document exceeds " + MAX_BYTES + " bytes");
        var factory = XMLInputFactory.newDefaultFactory();
        factory.setProperty(XMLInputFactory.SUPPORT_DTD, false);
        factory.setProperty(XMLInputFactory.IS_SUPPORTING_EXTERNAL_ENTITIES, false);
        var reader = factory.createXMLStreamReader(new ByteArrayInputStream(bytes));
        var stack = new ArrayDeque<Element>();
        var shapes = new ArrayList<Shape>();
        var comments = new ArrayList<String>();
        double[] box = null;
        FillAnimation timing = null;
        TranslationAnimation motion = null;
        Element animationTarget = null;
        int animationEnd = -1;
        int elements = 0;
        try {
            while (reader.hasNext()) {
                switch (reader.next()) {
                    case XMLStreamConstants.START_ELEMENT -> {
                        if (++elements > 768 || stack.size() >= 24) throw invalid("too many or too deeply nested elements");
                        String tag = reader.getLocalName();
                        if (!NS.equals(reader.getNamespaceURI())) throw invalid("expected SVG namespace on <" + tag + ">");
                        var a = new Attrs(new HashMap<>());
                        for (int i = 0; i < reader.getAttributeCount(); i++) {
                            if (reader.getAttributeNamespace(i) != null) throw invalid("namespaced attributes are not supported");
                            a.values.put(reader.getAttributeLocalName(i), reader.getAttributeValue(i));
                        }
                        Element parent = stack.peek();
                        if (tag.equals("animate") || tag.equals("animateTransform")) {
                            if (parent == null || animationTarget != null) throw invalid("only one animation is supported per SVG");
                            boolean startsGroup = parent.tag().equals("g") && shapes.size() == parent.firstShape();
                            if (tag.equals("animateTransform")) {
                                if (!startsGroup || parent.hasTransform()) {
                                    throw invalid("put translate animation at the start of a group without its own transform");
                                }
                                motion = translation(a);
                            } else {
                                if (!(parent.visibleFill() || startsGroup && parent.explicitFill())) {
                                    throw invalid("put fill animation on a visible filled shape or at the start of a group with a solid fill");
                                }
                                timing = animation(a);
                            }
                            animationTarget = parent;
                            stack.push(new Element(tag, parent.style(), shapes.size(), false, false, false));
                            continue;
                        }
                        if (parent != null && (!parent.style().container() || parent.tag().startsWith("animate"))) {
                            throw invalid("unsupported child of a shape or animation");
                        }
                        boolean explicitFill = a.values.containsKey("fill");
                        if (timing != null && animationEnd == -1 && animationTarget.tag().equals("g")
                                && (explicitFill || tag.equals("line"))) {
                            throw invalid("animated group descendants must inherit its fill and cannot be lines");
                        }
                        boolean root = parent == null;
                        if (root != tag.equals("svg")) throw invalid("only the root may be <svg>");
                        boolean container = root || tag.equals("g");
                        boolean hasTransform = a.values.containsKey("transform");
                        Style style = (root ? new Style(true, 0, 0, 0xff000000, 1, 0, 1) : parent.style()).resolve(a, container);
                        boolean visibleFill = false;
                        int firstShape = shapes.size();
                        if (root) {
                            box = new double[4];
                            var tokens = new Tokens(a.require("viewBox"));
                            for (int i = 0; i < box.length; i++) box[i] = tokens.number();
                            tokens.end();
                            if (box[2] < 1.0 / 1024 || box[3] < 1.0 / 1024) throw invalid("viewBox dimensions are too small");
                        } else if (!container) {
                            Shape shape = shape(tag, a, style, authoring);
                            if (shape != null && (shape.color() >>> 24) != 0) {
                                shapes.add(shape);
                                visibleFill = !(shape instanceof Line);
                            }
                        }
                        stack.push(new Element(tag, style, firstShape, explicitFill && style.fill() != 0, visibleFill, hasTransform));
                        if (!a.values.isEmpty()) throw invalid("unsupported attribute(s) on <" + tag + ">: " + a.values.keySet());
                    }
                    case XMLStreamConstants.END_ELEMENT -> {
                        if (stack.pop() == animationTarget) {
                            animationEnd = shapes.size();
                            if (animationEnd == animationTarget.firstShape()) throw invalid("animated group has no visible shapes");
                        }
                    }
                    case XMLStreamConstants.COMMENT -> {
                        if (authoring) comments.add(reader.getText());
                    }
                    case XMLStreamConstants.DTD, XMLStreamConstants.ENTITY_REFERENCE,
                         XMLStreamConstants.PROCESSING_INSTRUCTION -> throw invalid("DTD, entities and processing instructions are not supported");
                    case XMLStreamConstants.CDATA, XMLStreamConstants.CHARACTERS -> {
                        if (!reader.isWhiteSpace()) throw invalid("text is not supported");
                    }
                    default -> { }
                }
            }
        } catch (IllegalArgumentException ex) {
            throw new XMLStreamException(ex.getMessage(), reader.getLocation(), ex);
        } finally {
            reader.close();
        }
        if (box == null || shapes.isEmpty()) throw invalid("SVG has no visible shapes");
        var animation = timing == null ? null : new AnimatedFill(animationTarget.firstShape(), animationEnd, timing);
        var translation = motion == null ? null : new AnimatedTranslation(animationTarget.firstShape(), animationEnd, motion);
        return new Svg(box[0], box[1], box[2], box[3], List.copyOf(shapes), List.copyOf(comments), animation, translation);
    }

    private record Element(String tag, Style style, int firstShape, boolean explicitFill, boolean visibleFill, boolean hasTransform) {}

    private static FillAnimation animation(Attrs a) {
        if (!a.require("attributeName").equals("fill")) throw invalid("only fill color can be animated");
        long duration = animationDuration(a);
        String[] keyframes = animationValues(a);
        var colors = new ArrayList<Integer>(keyframes.length);
        for (String frame : keyframes) colors.add(hexColor(frame.strip()));
        return new FillAnimation(duration, List.copyOf(colors));
    }

    private static TranslationAnimation translation(Attrs a) {
        if (!a.require("attributeName").equals("transform") || !a.require("type").equals("translate")) {
            throw invalid("only animateTransform type=translate is supported");
        }
        long duration = animationDuration(a);
        String[] keyframes = animationValues(a);
        var offsets = new ArrayList<Point>(keyframes.length);
        for (String frame : keyframes) {
            var tokens = new Tokens(frame);
            double x = tokens.number();
            double y = tokens.peek() == 0 ? 0 : tokens.number();
            tokens.end();
            offsets.add(new Point(x, y));
        }
        return new TranslationAnimation(duration, List.copyOf(offsets));
    }

    private static long animationDuration(Attrs a) {
        String mode = a.take("calcMode");
        if (mode != null && !mode.equals("linear")) throw invalid("animation requires linear interpolation");
        if (!a.require("repeatCount").equals("indefinite")) throw invalid("animation must repeat indefinitely");
        String duration = a.require("dur").strip();
        if (!SECONDS.matcher(duration).matches()) throw invalid("animation duration must be in seconds, e.g. 1.65s");
        double seconds = scalar(duration.substring(0, duration.length() - 1));
        if (seconds < 0.001 || seconds > 3600) throw invalid("animation duration must be between 0.001s and 3600s");
        return Math.round(seconds * 1_000_000_000L);
    }

    private static String[] animationValues(Attrs a) {
        String[] keyframes = a.require("values").split(";", 33);
        if (keyframes.length < 2 || keyframes.length > 32) throw invalid("animation requires 2–32 keyframes");
        if (!a.values.isEmpty()) throw invalid("unsupported animation attribute(s): " + a.values.keySet());
        return keyframes;
    }

    private static Shape shape(String tag, Attrs a, Style s, boolean authoring) {
        if (!tag.equals("line") && s.stroke != 0) throw invalid("stroke is supported only on <line>");
        return switch (tag) {
            case "rect" -> {
                double x = a.number("x", 0) + s.x, y = a.number("y", 0) + s.y;
                double w = a.size("width", null), h = a.size("height", null);
                String rx = a.take("rx"), ry = a.take("ry");
                double radius = rx != null ? scalar(rx) : ry != null ? scalar(ry) : 0;
                if (radius < 0 || (ry != null && scalar(ry) != radius)) throw invalid("rect requires equal nonnegative rx and ry");
                if (radius > Math.min(w, h) / 2) throw invalid("rect radius exceeds half the shorter side");
                yield w == 0 || h == 0 ? null : new Rect(x, y, w, h, radius, s.fillColor());
            }
            case "circle", "ellipse" -> {
                double rx = a.size(tag.equals("circle") ? "r" : "rx", null);
                double ry = tag.equals("circle") ? rx : a.size("ry", null);
                double x = a.number("cx", 0) + s.x, y = a.number("cy", 0) + s.y;
                yield rx == 0 || ry == 0 ? null : new Ellipse(x, y, rx, ry, s.fillColor());
            }
            case "line" -> {
                var from = new Point(a.number("x1", 0) + s.x, a.number("y1", 0) + s.y);
                var to = new Point(a.number("x2", 0) + s.x, a.number("y2", 0) + s.y);
                yield from.equals(to) || s.strokeWidth == 0 ? null : new Line(from, to, s.strokeWidth, s.stroke);
            }
            case "path" -> {
                var tokens = new Tokens(a.require("d"));
                if (tokens.command() != 'M') throw invalid("path must start with absolute M");
                Point start = tokens.point(s.x, s.y);
                // Exact circles drawn as two absolute, diametrically opposed semicircles.
                if (authoring && tokens.peek() == 'A') yield circle(start, tokens, s);
                Point last = start;
                var segments = new ArrayList<Segment>();
                char command = 'L'; // extra pairs following M are implicit L commands
                while (true) {
                    if (Character.isLetter(tokens.peek())) command = tokens.command();
                    if (command == 'Z' || command == 'z') break;
                    if (segments.size() >= 128) throw invalid("too many path segments");
                    Segment segment = switch (command) {
                        case 'L' -> new Segment(null, tokens.point(s.x, s.y));
                        case 'H' -> new Segment(null, new Point(tokens.number() + s.x, last.y()));
                        case 'V' -> new Segment(null, new Point(last.x(), tokens.number() + s.y));
                        case 'Q' -> new Segment(tokens.point(s.x, s.y), tokens.point(s.x, s.y));
                        default -> throw invalid("unsupported path command " + command);
                    };
                    segments.add(segment);
                    last = segment.end();
                }
                tokens.end();
                yield path(start, segments, s.fillColor(), authoring);
            }
            case "polygon", "polyline" -> {
                if (!authoring) throw invalid("preprocess <" + tag + "> to a path first");
                // A filled SVG polyline closes implicitly, just like a polygon.
                var tokens = new Tokens(a.require("points"));
                Point start = tokens.point(s.x, s.y);
                var segments = new ArrayList<Segment>();
                while (tokens.peek() != 0) {
                    if (segments.size() >= 128) throw invalid("too many points");
                    segments.add(new Segment(null, tokens.point(s.x, s.y)));
                }
                yield path(start, segments, s.fillColor(), true);
            }
            default -> throw invalid("unsupported element <" + tag + ">");
        };
    }

    private static Ellipse circle(Point start, Tokens t, Style s) {
        t.command(); // first A
        double r = t.number();
        if (!(r > 0 && t.number() == r && t.number() == 0)) throw invalid("only exact circle arcs can be preprocessed");
        double large = t.number(), sweep = t.number();
        Point opposite = t.point(s.x, s.y);
        if (t.peek() == 'A') t.command();
        if (!(t.number() == r && t.number() == r && t.number() == 0 && t.number() == large && t.number() == sweep
                && (large == 0 || large == 1) && (sweep == 0 || sweep == 1)
                && t.point(s.x, s.y).equals(start)
                && Math.abs(Math.hypot(start.x() - opposite.x(), start.y() - opposite.y()) - 2 * r) < 1e-8)) {
            throw invalid("only exact circle arcs can be preprocessed");
        }
        char close = t.command();
        if (close != 'Z' && close != 'z') throw invalid("expected closed circle");
        t.end();
        return new Ellipse((start.x() + opposite.x()) / 2, (start.y() + opposite.y()) / 2, r, r, s.fillColor());
    }

    private static Shape path(Point start, ArrayList<Segment> segments, int color, boolean recognize) {
        if (!segments.isEmpty()) {
            var last = segments.getLast();
            if (last.control() == null && last.end().equals(start)) segments.removeLast();
        }
        if (recognize && segments.size() == 3 && segments.stream().allMatch(segment -> segment.control() == null)) {
            var points = List.of(start, segments.get(0).end(), segments.get(1).end(), segments.get(2).end());
            boolean orthogonal = true;
            boolean horizontalFirst = start.y() == points.get(1).y();
            for (int i = 0; i < 4; i++) {
                Point p = points.get(i), q = points.get((i + 1) % 4);
                boolean horizontal = p.y() == q.y() && p.x() != q.x();
                boolean vertical = p.x() == q.x() && p.y() != q.y();
                boolean expectHorizontal = (i % 2 == 0) == horizontalFirst;
                orthogonal &= expectHorizontal ? horizontal : vertical;
            }
            if (orthogonal) {
                Point end = points.get(2);
                return new Rect(Math.min(start.x(), end.x()), Math.min(start.y(), end.y()),
                        Math.abs(start.x() - end.x()), Math.abs(start.y() - end.y()), 0, color);
            }
        }
        Path path = new Path(start, List.copyOf(segments), color);
        SvgMesh.validate(path);
        return path;
    }

    private record Style(boolean container, double x, double y, int fill, double fillOpacity, int stroke, double strokeWidth) {
        /** Fill colour with fill-opacity folded into its alpha byte (0 when the fill is none). */
        int fillColor() {
            if (fill == 0) return 0;
            return (int) Math.round(fillOpacity * 255) << 24 | (fill & 0xffffff);
        }

        Style resolve(Attrs a, boolean children) {
            double dx = x, dy = y;
            String transform = a.take("transform");
            if (transform != null) {
                var m = TRANSLATE.matcher(transform.strip());
                if (!m.matches()) throw invalid("only translate(x [, y]) is supported");
                var tokens = new Tokens(m.group(1));
                dx += tokens.number();
                if (tokens.peek() != 0) dy += tokens.number();
                tokens.end();
            }
            return new Style(children, dx, dy, a.color("fill", fill), a.opacity("fill-opacity", fillOpacity),
                    a.color("stroke", stroke), a.size("stroke-width", strokeWidth));
        }
    }

    private record Attrs(Map<String, String> values) {
        String take(String name) { return values.remove(name); }
        String require(String name) {
            String value = take(name);
            if (value == null) throw invalid("missing " + name);
            return value;
        }
        double number(String name, double fallback) {
            String value = take(name);
            return value == null ? fallback : scalar(value);
        }
        double size(String name, Double fallback) {
            double value = fallback == null ? scalar(require(name)) : number(name, fallback);
            if (value < 0) throw invalid("negative " + name);
            return value;
        }
        double opacity(String name, double fallback) {
            double value = number(name, fallback);
            if (!(value >= 0 && value <= 1)) throw invalid(name + " must be between 0 and 1");
            return value;
        }
        int color(String name, int fallback) {
            String value = take(name);
            if (value == null) return fallback;
            value = value.strip();
            if (value.equals("none")) return 0;
            return hexColor(value);
        }
    }

    private static int hexColor(String value) {
        if (!HEX_COLOR.matcher(value).matches()) throw invalid("expected a #RRGGBB color");
        return 0xff000000 | Integer.parseInt(value.substring(1), 16);
    }

    private static double scalar(String text) {
        String number = text.strip();
        if (!NUMBER.matcher(number).matches()) throw invalid("expected unitless number: " + text);
        return bounded(number);
    }

    private static double bounded(String token) {
        double n = Double.parseDouble(token);
        if (!Double.isFinite(n) || Math.abs(n) > 16384) throw invalid("number out of range: " + token);
        return n == 0 ? 0 : n;
    }

    private static final class Tokens {
        private final String text;
        private int index;
        private boolean afterNumber;
        Tokens(String text) { this.text = text; }
        private void whitespace() {
            while (index < text.length() && Character.isWhitespace(text.charAt(index))) index++;
        }
        char peek() {
            whitespace();
            return index == text.length() ? 0 : text.charAt(index);
        }
        char command() {
            char c = peek();
            if (!Character.isLetter(c)) throw invalid("expected path command at " + index);
            index++;
            afterNumber = false;
            return c;
        }
        double number() {
            whitespace();
            if (afterNumber && index < text.length() && text.charAt(index) == ',') { index++; whitespace(); }
            var match = NUMBER.matcher(text).region(index, text.length());
            if (!match.lookingAt()) throw invalid("expected number at " + index);
            index = match.end();
            afterNumber = true;
            return bounded(match.group());
        }
        Point point(double dx, double dy) { return new Point(number() + dx, number() + dy); }
        void end() { if (peek() != 0) throw invalid("unexpected input at " + index); }
    }

    static IllegalArgumentException invalid(String reason) { return new IllegalArgumentException(reason); }
    private SvgParser() {}
}
