// SPDX-License-Identifier: GPL-3.0-only
'use strict';

const {svg, svgWriter} = require('./svg-output.cjs');
const panel = require('./panel.js');

const writeSvg = svgWriter('gui/container/gamemode_switcher', 'Generated with tools/gamemode-switcher.cjs using the panel generator.');

function face(x, y, options) {
    return panel.generate({margin: 0, ...options}).group.replace('<g>', `  <g transform="translate(${x} ${y})">`)
        .replace('\n</g>', '\n  </g>');
}

const write = (name, width, height, ...layers) => writeSvg(name, svg(width, height, ...layers));

write('panel', 125, 75,
    // Both layers are translucent so the world remains visible through the whole panel.
    '  <rect width="125" height="75" rx="7" fill="#61586c" fill-opacity="0.45"/>',
    '  <rect x="1" y="1" width="123" height="73" rx="6" fill="#211d29" fill-opacity="0.60"/>',
    '  <rect x="4" y="21" width="117" height="1" rx="0.5" fill="#a99bc5" fill-opacity="0.65"/>');

for (const [name, color, outline, rimColor, ledgeColor] of [
    ['slot', '#35323e', '#1a1821', '#5b5565', '#282530'],
    ['selection', '#48405f', '#1b1724', '#b6a4f3', '#3a3150'],
]) {
    write(name, 26, 26, face(0, 0, {width: 26, height: 26, radius: 5, ledge: 1, color, outline, rimColor, ledgeColor}));
}
