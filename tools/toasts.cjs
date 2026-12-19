// SPDX-License-Identifier: GPL-3.0-only
'use strict';

const fs = require('node:fs');
const path = require('node:path');
const panel = require('./panel.js');
const out = path.resolve(__dirname, '../src/svg/assets/assets/cozyui_modern/svg/gui/overlay/toast');
fs.mkdirSync(out, {recursive: true});
const header = '<!-- SPDX-License-Identifier: GPL-3.0-only -->\n<!-- Generated with tools/toasts.cjs. -->\n';

const dark = {outline: '#18171b', rimColor: '#72717a', ledgeColor: '#44434a', color: '#2a292f'};
const light = {outline: '#2a282f', rimColor: '#eff0f4', ledgeColor: '#90929d', color: '#d3d5dd'};
const violet = {outline: '#201b30', rimColor: '#a49bd9', ledgeColor: '#544a76', color: '#36304f'};
for (const [name, palette] of Object.entries({advancement: dark, now_playing: dark, recipe: light, tutorial: light, system: violet})) {
    const svg = panel.generate({width: 160, height: 32, margin: 0, radius: 5, border: .9, ledge: .9, ...palette}).svg;
    fs.writeFileSync(path.join(out, `${name}.svg`), header + svg + '\n');
}

function icon(name, art) {
    fs.writeFileSync(path.join(out, `${name}.svg`), header + `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 20 20">\n${art.join('\n')}\n</svg>\n`);
}

const keys = [
    [7, 3, [[10, 4.4], [11.7, 6.9], [8.3, 6.9]]],
    [1, 10, [[2.5, 13], [5, 11.3], [5, 14.7]]],
    [7, 10, [[10, 14.6], [8.3, 12.1], [11.7, 12.1]]],
    [13, 10, [[17.5, 13], [15, 14.7], [15, 11.3]]],
];
function roundedArrow(points) {
    const toward = ([x, y], [u, v]) => {
        const t = .33 / Math.hypot(u - x, v - y);
        return `${(x + (u - x) * t).toFixed(3)} ${(y + (v - y) * t).toFixed(3)}`;
    };
    return points.map((p, i) => `${i === 0 ? 'M' : 'L'} ${toward(p, points[(i + 2) % 3])} Q ${p.join(' ')} ${toward(p, points[(i + 1) % 3])}`).join(' ') + ' Z';
}
// One T-shaped outline connects the four caps; their insets keep the individual keys readable.
icon('movement_keys', [
    '  <path fill="#414559" d="M 8.3 3 H 11.7 Q 13 3 13 4.3 V 9.4 Q 13 10 13.6 10 H 17.7 Q 19 10 19 11.3 V 14.7 Q 19 16 17.7 16 H 2.3 Q 1 16 1 14.7 V 11.3 Q 1 10 2.3 10 H 6.4 Q 7 10 7 9.4 V 4.3 Q 7 3 8.3 3 Z"/>',
    ...keys.flatMap(([x, y, arrow]) => [
        `  <rect x="${x + .55}" y="${y + .55}" width="4.9" height="${y === 3 ? 5.65 : 4.7}" rx=".75" fill="#f3f3fa"/>`,
        `  <path d="${roundedArrow(arrow)}" fill="#414559"/>`,
    ]),
]);

for (const [name, right] of [['mouse', '#f1f1f6'], ['right_click', '#9c8cec']]) {
    icon(name, [
        '  <rect x="4" y="1" width="12" height="18" rx="5.5" fill="#414559"/>',
        '  <path fill="#f1f1f6" d="M 5.1 10 H 14.9 V 13.1 Q 14.9 17.9 10 17.9 Q 5.1 17.9 5.1 13.1 Z"/>',
        '  <path fill="#f1f1f6" d="M 5.1 9 V 6 Q 5.1 2.3 9.5 2.1 V 9 Z"/>',
        `  <path fill="${right}" d="M 10.5 9 V 2.1 Q 14.9 2.3 14.9 6 V 9 Z"/>`,
        '  <rect x="9.15" y="4" width="1.7" height="3.2" rx=".7" fill="#414559"/>',
    ]);
}

icon('wooden_planks', [
    '  <rect x="1.5" y="3" width="17" height="14" rx="2.2" fill="#654733"/>',
    '  <rect x="2.5" y="4" width="15" height="12" rx="1.2" fill="#d3a66f"/>',
    '  <path d="M 2.5 7.45 H 11.2 V 4 H 12.1 V 7.45 H 17.5 V 8.35 H 7.8 V 11.65 H 17.5 V 12.55 H 12.9 V 16 H 12 V 12.55 H 2.5 V 11.65 H 6.9 V 8.35 H 2.5 Z" fill="#926641"/>',
]);
