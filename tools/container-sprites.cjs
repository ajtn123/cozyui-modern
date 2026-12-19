// SPDX-License-Identifier: GPL-3.0-only
'use strict';

const fs = require('node:fs');
const path = require('node:path');
const panel = require('./panel.js');
const out = path.resolve(__dirname, '../src/svg/assets/assets/cozyui_modern/svg/gui/container');
const header = '<!-- SPDX-License-Identifier: GPL-3.0-only -->\n<!-- Generated with tools/container-sprites.cjs. -->\n';
const svg = (w, h, layers) => `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 ${w} ${h}">\n${layers.join('\n')}\n</svg>`;
function write(name, body) {
    const file = path.join(out, `${name}.svg`);
    fs.mkdirSync(path.dirname(file), {recursive: true});
    fs.writeFileSync(file, header + body + '\n');
}
const rect = (x, y, w, h, r, color) => `  <rect x="${x}" y="${y}" width="${w}" height="${h}" rx="${r}" fill="${color}"/>`;
// A unit of bleed keeps the antialias fringe inside the prepared viewport, so moving
// tooltips never need to snap these independent layers to an integer GUI scissor.
const padded = (body, w, h) => body.replace(`viewBox="0 0 ${w} ${h}"`, `viewBox="-1 -1 ${w + 2} ${h + 2}"`);
const plate = (name, width, height, paint, geometry = {}) => write(name, padded(panel.generate({width, height,
    margin: 0, radius: 4, border: .8, ledge: 1, ...paint, ...geometry}).svg, width, height));
plate('bundle/slot', 24, 24, {outline: '#232124', rimColor: '#737077', color: '#4d4950'}, {ledge: 0});
plate('bundle/slot_selected', 24, 24, {outline: '#24203b', rimColor: '#b0a7ef', color: '#62598e'}, {ledge: 0});
const bar = {width: 96, height: 13, rim: 1, innerRadius: .5};
const innerWidth = bar.width - 2 * bar.rim;
const interior = (x, color) => rect(x, bar.rim, innerWidth, bar.height - 2 * bar.rim, bar.innerRadius, color);
write('bundle/track', padded(svg(bar.width, bar.height, [
    rect(0, 0, bar.width, bar.height, bar.innerRadius + bar.rim, '#827795'),
    interior(bar.rim, '#39323e'),
]), bar.width, bar.height));
for (const [state, color] of [['fill', '#a497e3'], ['full', '#a85245']]) {
    // Use the same height and radius as the interior. A .5 radius also fits a one-unit fill.
    // Minecraft supplies the width and starts the fill one unit inside the track.
    write(`bundle/${state}`, padded(svg(innerWidth, bar.height, [interior(0, color)]), innerWidth, bar.height));
}

// Preserve the native map openings: 128 live pixels at scale .45, .34, or .226.
function sheet(size) {
    return [rect(0, 0, size, size, 4, '#3c302b'),
        rect(1, 1, size - 2, size - 2, 3, '#b9986c'),
        rect(2, 2, size - 4, size - 4, 2, '#e5cda1')];
}
write('cartography_table/preview_map', svg(66, 66, sheet(66)));
write('cartography_table/preview_copy', svg(50, 66, sheet(50)));
write('cartography_table/preview_scale', svg(66, 66, [...sheet(66),
    rect(16.5, 16.5, 32, 32, 2, '#927553'), rect(17.5, 17.5, 30, 30, 1, '#bca47d')]));
