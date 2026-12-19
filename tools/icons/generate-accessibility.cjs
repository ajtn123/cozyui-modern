// SPDX-License-Identifier: GPL-3.0-only
'use strict';

const fs = require('node:fs');
const path = require('node:path');
const {DOMParser} = require('@xmldom/xmldom');
const C = require('clipper-lib');
const svgpath = require('svgpath');
const panel = require('../panel.js');

const SOURCE = 'https://github.com/tabler/tabler-icons/blob/v3.60.0/icons/outline/hand-stop.svg';
const SVG_NS = 'http://www.w3.org/2000/svg';
const GRID = 4096;
const FLATNESS = 0.035;
const SOURCE_SIZE = 24;
const GLYPH_SIZE = 12;
const OUT = path.resolve(__dirname, '../../src/svg/assets/assets/cozyui_modern/svg/gui/widget/accessibility');

function requireAttributes(node, allowed) {
    for (const attr of Array.from(node.attributes)) {
        if (!allowed.includes(attr.name)) throw new Error(`Unsupported ${node.localName} attribute: ${attr.name}`);
    }
}

function children(node) {
    return Array.from(node.childNodes).filter(child => {
        if (child.nodeType === 1) return true;
        if (child.nodeType === 8 || (child.nodeType === 3 && !child.data.trim())) return false;
        throw new Error('Expected only SVG elements, comments, and whitespace');
    });
}

function readStrokes(file) {
    const text = fs.readFileSync(file, 'utf8');
    if (/<!\s*(DOCTYPE|ENTITY)\b/i.test(text)) throw new Error('SVG document declarations are not allowed');
    const doc = new DOMParser({onError(_level, message) { throw new Error(message); }}).parseFromString(text, 'image/svg+xml');
    const root = doc.documentElement;
    if (root.namespaceURI !== SVG_NS || root.localName !== 'svg') throw new Error('Expected an SVG root');
    requireAttributes(root, ['xmlns', 'viewBox', 'width', 'height', 'class', 'fill', 'stroke', 'stroke-width', 'stroke-linecap', 'stroke-linejoin']);
    if (root.getAttribute('viewBox').trim().split(/\s+/).join(' ') !== '0 0 24 24' ||
            root.getAttribute('fill') !== 'none' || root.getAttribute('stroke') !== 'currentColor' ||
            root.getAttribute('stroke-linecap') !== 'round' || root.getAttribute('stroke-linejoin') !== 'round') {
        throw new Error('Expected a 24-unit Tabler outline icon with round caps and joins');
    }
    const width = Number(root.getAttribute('stroke-width'));
    if (!(width > 0 && width <= 4)) throw new Error('Expected a stroke width in (0, 4]');
    const paths = [];
    for (const node of children(root)) {
        if (node.namespaceURI !== SVG_NS || node.localName !== 'path' || children(node).length) {
            throw new Error('Expected flat SVG paths');
        }
        requireAttributes(node, ['d', 'fill', 'stroke']);
        if (node.getAttribute('stroke') === 'none' && node.getAttribute('fill') === 'none') continue;
        if (node.hasAttribute('stroke') || node.hasAttribute('fill')) throw new Error('Unexpected paint override');
        paths.push(...flatten(node.getAttribute('d')));
    }
    if (!paths.length) throw new Error('No outline paths in icon');
    return {width, paths};
}

function flatten(d) {
    const source = svgpath(d).abs().unshort().unarc();
    if (source.err) throw new Error(source.err);
    const contours = [];
    let points = [], last;
    const add = (x, y) => {
        last = [x, y];
        const X = Math.round(x * GRID), Y = Math.round(y * GRID), prev = points.at(-1);
        if (!prev || prev.X !== X || prev.Y !== Y) points.push({X, Y});
    };
    function finish(closed) {
        if (points.length > 1) contours.push({points, closed});
        points = [];
    }
    function distance(p, a, b) {
        const dx = b[0] - a[0], dy = b[1] - a[1], len2 = dx * dx + dy * dy;
        const u = len2 ? Math.max(0, Math.min(1, ((p[0] - a[0]) * dx + (p[1] - a[1]) * dy) / len2)) : 0;
        return Math.hypot(p[0] - a[0] - dx * u, p[1] - a[1] - dy * u);
    }
    function curve(poly, depth = 0) {
        const end = poly.at(-1);
        if (depth >= 12 || poly.slice(1, -1).every(p => distance(p, poly[0], end) <= FLATNESS)) {
            add(...end);
            return;
        }
        const left = [poly[0]], right = [end];
        while (poly.length > 1) {
            poly = poly.slice(1).map((p, i) => [(poly[i][0] + p[0]) / 2, (poly[i][1] + p[1]) / 2]);
            left.push(poly[0]);
            right.unshift(poly.at(-1));
        }
        curve(left, depth + 1);
        curve(right, depth + 1);
    }
    source.iterate(([op, ...args], _, x, y) => {
        switch (op.toUpperCase()) {
            case 'M': finish(false); add(...args); break;
            case 'L': add(...args); break;
            case 'H': add(args[0], y); break;
            case 'V': add(x, args[0]); break;
            case 'Q': curve([last, args.slice(0, 2), args.slice(2)]); break;
            case 'C': curve([last, args.slice(0, 2), args.slice(2, 4), args.slice(4)]); break;
            case 'Z': finish(true); break;
            default: throw new Error(`Unsupported path command ${op}`);
        }
    });
    finish(false);
    return contours;
}

function expand({width, paths}) {
    const offset = new C.ClipperOffset(2, GRID * FLATNESS);
    for (const {points, closed} of paths) offset.AddPath(points, C.JoinType.jtRound,
        closed ? C.EndType.etClosedLine : C.EndType.etOpenRound);
    const union = new C.Paths();
    offset.Execute(union, width * GRID / 2);
    return C.Clipper.CleanPolygons(union, GRID * 0.01).filter(points => points.length >= 3);
}

function clip(paths, [left, top, right, bottom]) {
    const clipping = new C.Clipper();
    clipping.AddPaths(paths, C.PolyType.ptSubject, true);
    clipping.AddPath([{X: left, Y: top}, {X: right, Y: top}, {X: right, Y: bottom}, {X: left, Y: bottom}], C.PolyType.ptClip, true);
    const tree = new C.PolyTree();
    clipping.Execute(C.ClipType.ctIntersection, tree, C.PolyFillType.pftNonZero, C.PolyFillType.pftNonZero);
    return C.Clipper.PolyTreeToPaths(tree);
}

function simplePieces(paths, box, depth = 0) {
    const clipped = clip(paths, box);
    const problem = clipped.find(points => !C.Clipper.Orientation(points)) ?? clipped.find(points => points.length > 112);
    if (!problem) return clipped;
    if (depth >= 12) throw new Error('Icon could not be decomposed into simple filled contours');
    const bounds = C.Clipper.GetBounds([problem]);
    const [left, top, right, bottom] = box;
    // Split through the hole (or long contour). A small overlap hides AA seams on the opaque glyph.
    // Both halves are clipped against the original union, so overlaps never cover a hole.
    const overlap = Math.round(GRID * 0.12);
    if (bounds.right - bounds.left >= bounds.bottom - bounds.top) {
        const x = Math.round((bounds.left + bounds.right) / 2);
        if (x - overlap <= left || x + overlap >= right) throw new Error('Degenerate icon split');
        return [...simplePieces(paths, [left, top, x + overlap, bottom], depth + 1),
            ...simplePieces(paths, [x - overlap, top, right, bottom], depth + 1)];
    }
    const y = Math.round((bounds.top + bounds.bottom) / 2);
    if (y - overlap <= top || y + overlap >= bottom) throw new Error('Degenerate icon split');
    return [...simplePieces(paths, [left, top, right, y + overlap], depth + 1),
        ...simplePieces(paths, [left, y - overlap, right, bottom], depth + 1)];
}

const pieces = simplePieces(expand(readStrokes(path.join(__dirname, 'hand-stop.svg'))), [0, 0, SOURCE_SIZE * GRID, SOURCE_SIZE * GRID]);
if (!pieces.length || pieces.length > 32) throw new Error('Unexpected icon geometry complexity');
const coordinate = n => Math.round(n * GLYPH_SIZE / (SOURCE_SIZE * GRID) * 1000) / 1000;
const glyph = [
    '<!-- SPDX-License-Identifier: MIT -->',
    '<!-- Tabler Icons v3.60.0, hand-stop outline. Copyright (c) 2020-2026 Paweł Kuna. -->',
    `<!-- Source: ${SOURCE}; strokes expanded, united, split, and mirrored for CozyUI Modern. -->`,
    `<svg xmlns="${SVG_NS}" viewBox="0 0 ${GLYPH_SIZE} ${GLYPH_SIZE}">`,
    ...pieces.map(points => `  <polygon fill="#ffffff" points="${points.map(({X, Y}) => `${coordinate(SOURCE_SIZE * GRID - X)},${coordinate(Y)}`).join(' ')}"/>`),
    '</svg>', '',
].join('\n');

fs.mkdirSync(OUT, {recursive: true});
fs.writeFileSync(path.join(__dirname, 'hand_stop.svg'), glyph);
for (const [state, color, outline] of [['normal', '#858183'], ['highlighted', '#7971c0', '#f5f3ff']]) {
    const {svg} = panel.generate({width: 20, height: 20, color, outline, margin: 0, bottomMargin: 0, radius: 5});
    fs.writeFileSync(path.join(OUT, `${state}.svg`), `<!-- SPDX-License-Identifier: GPL-3.0-only -->\n<!-- Generated with tools/icons/generate-accessibility.cjs using the panel generator. -->\n${svg}\n`);
}
console.log(`Generated two 20 × 20 faces and a ${GLYPH_SIZE} × ${GLYPH_SIZE} glyph with ${pieces.length} filled contours`);
