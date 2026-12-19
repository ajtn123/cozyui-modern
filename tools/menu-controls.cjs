// SPDX-License-Identifier: GPL-3.0-only
'use strict';

const fs = require('node:fs');
const path = require('node:path');
const panel = require('./panel.js');
const root = path.resolve(__dirname, '../src/svg/assets/assets/cozyui_modern/svg/gui');
const header = '<!-- SPDX-License-Identifier: GPL-3.0-only -->\n<!-- Generated with tools/menu-controls.cjs. -->\n';
const dark = {outline: '#171619', rimColor: '#5c585a', ledgeColor: '#222022', color: '#312e30'};
const gray = {outline: '#1e1c21', rimColor: '#aaa6a6', ledgeColor: '#575458', color: '#7b7778'};
const purple = {outline: '#24203a', rimColor: '#b8b6ff', ledgeColor: '#51468c', color: '#7d74c4'};
function write(name, svg) {
    const p = path.join(root, `${name}.svg`);
    fs.mkdirSync(path.dirname(p), {recursive: true});
    fs.writeFileSync(p, header + svg + '\n');
}
function plate(name, width, height, colors, geometry) {
    write(name, panel.generate({width, height, margin: 0, radius: 4.5, border: .8, ledge: 1.5, ...colors, ...geometry}).svg);
}
plate('screen/social/panel', 236, 34, {outline: '#16171a', rimColor: '#aaadb4', ledgeColor: '#72747c', color: '#2a2b30'},
    {radius: 7, border: 1.4, ledge: 2});
plate('overlay/popup/background', 236, 34, {outline: '#16171a', rimColor: '#aaadb4', ledgeColor: '#72747c', color: '#2a2b30'},
    {radius: 7, border: 1.4, ledge: 2});
plate('screen/social/button', 20, 20, gray);
plate('screen/social/button_highlighted', 20, 20, purple);
plate('screen/social/report_disabled', 20, 20, dark);
plate('screen/dialog/warning_button', 20, 20, gray);
plate('screen/dialog/warning_button_highlighted', 20, 20, purple);
plate('screen/dialog/warning_button_disabled', 20, 20, dark);
plate('container/shared/slot', 18, 18, {outline: '#26242a', rimColor: '#827e88', color: '#53505a'},
    {radius: 3.5, border: .8, ledge: 0});
plate('widget/slider/track', 64, 20, dark);
plate('widget/slider/track_focused', 64, 20, {...dark, rimColor: '#aaa1e6'});
plate('widget/slider/handle', 8, 20, gray, {radius: 3, border: .55, ledge: 1.25});
plate('widget/slider/handle_highlighted', 8, 20, purple, {radius: 3, border: .55, ledge: 1.25});

// A beveled triangle is a button face in its own right. Parallel edge insets keep the
// rim the same thickness at the sides and point, even on the smaller reorder buttons.
const length = ([x, y]) => Math.hypot(x, y);
const cross = ([x, y], [u, v]) => x * v - y * u;
const sub = ([x, y], [u, v]) => [x - u, y - v];
const plus = ([x, y], [u, v]) => [x + u, y + v];
const scale = ([x, y], k) => [x * k, y * k];
function inset(points, amount) {
    const edges = points.map((p, i) => {
        const v = sub(points[(i + 1) % 3], p);
        return {p: plus(p, scale([-v[1], v[0]], amount / length(v))), v};
    });
    return edges.map((edge, i) => {
        const prev = edges[(i + 2) % 3];
        return plus(prev.p, scale(prev.v, cross(sub(edge.p, prev.p), edge.v) / cross(prev.v, edge.v)));
    });
}
function roundedTriangle(points, radius, down) {
    const fmt = ([x, y]) => `${x.toFixed(3)} ${(y + down).toFixed(3)}`;
    const toward = (p, q) => {
        const d = sub(q, p), len = length(d);
        return fmt(plus(p, scale(d, Math.min(radius, len / 3) / len)));
    };
    const corners = points.map((p, i) => `${i === 0 ? 'M' : 'L'} ${toward(p, points[(i + 2) % 3])}` +
        ` Q ${fmt(p)} ${toward(p, points[(i + 1) % 3])}`);
    return `${corners.join(' ')} Z`;
}
for (const direction of ['right','left','up','down']) {
    const vertical = direction === 'up' || direction === 'down';
    const [w, h] = vertical ? [12,13] : [16,22];
    const ledge = vertical ? 1.2 : 1.65;
    const border = vertical ? .6 : .75;
    const radius = vertical ? 1.75 : 2.65;
    const top = .25, bottom = h - ledge - .25, left = .25, right = w - .25;
    const middleY = (top + bottom) / 2;
    const points = {
        right: [[left,top],[right,middleY],[left,bottom]],
        left: [[right,top],[right,bottom],[left,middleY]],
        up: [[w/2,top],[right,bottom],[left,bottom]],
        down: [[left,top],[right,top],[w/2,bottom]],
    }[direction];
    for (const [suffix, palette] of [['',gray],['_highlighted',purple]]) {
        const path = (i, y, fill) => `  <path fill="${fill}" d="${roundedTriangle(inset(points, i), radius-i*.65, y)}"/>`;
        write(`widget/list_action/${direction}${suffix}`, `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 ${w} ${h}">\n` + [
            path(0,ledge,palette.outline), path(0,0,palette.outline), path(border,ledge,palette.ledgeColor),
            path(border,0,palette.rimColor), path(border*2,0,palette.color),
        ].join('\n') + '\n</svg>');
    }
}
