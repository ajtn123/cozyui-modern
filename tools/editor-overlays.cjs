// SPDX-License-Identifier: GPL-3.0-only
'use strict';

const fs = require('node:fs');
const path = require('node:path');
const root = path.resolve(__dirname, '../src/svg/assets/assets/cozyui_modern/svg');
function write(name, width, height, body) {
    const file = path.join(root, `${name}.svg`);
    fs.mkdirSync(path.dirname(file), {recursive: true});
    fs.writeFileSync(file, `<!-- SPDX-License-Identifier: GPL-3.0-only -->
<!-- Generated with tools/editor-overlays.cjs. -->
<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 ${width} ${height}">
${body}
</svg>\n`);
}
const rect = (x,y,w,h,r,c) => `  <rect x="${x}" y="${y}" width="${w}" height="${h}" rx="${r}" fill="${c}"/>`;

// The 192-unit vanilla draw includes transparent space around the single page.
// Native edit/view text sits at x=36; the page-turn glyphs occupy y=157–170.
write('gui/screen/book/page', 192, 192, [
    rect(20, 2, 146, 177, 8, '#342434'),
    rect(21, 3, 144, 174, 7, '#795361'),
    rect(24, 5, 138, 169, 5.5, '#cbae93'),
    rect(25, 5, 135, 166, 5, '#fff2d8'),
    rect(27, 9, 2, 157, 1, '#e7cda8'),
    rect(155, 10, 2, 154, 1, '#f7e3bd'),
].join('\n'));

// Use native 4.5× artwork coordinates expressed in GUI units. The text and IME use a separate pose.
const woods = {
    oak: ['#a17d52', '#d5b582'], spruce: ['#806047', '#bf9e79'], birch: ['#a59873', '#ead9b0'],
    jungle: ['#ae775d', '#d8aa8a'], acacia: ['#a85f4a', '#e0a182'], dark_oak: ['#6b5049', '#ab8c76'],
    mangrove: ['#943f49', '#c88488'], cherry: ['#aa687c', '#e9abb9'], bamboo: ['#98834a', '#dfc981'],
    crimson: ['#813e5f', '#ce92ad'], warped: ['#426d6e', '#8ecac2'], pale_oak: ['#8b8292', '#d1c8d4'],
};
for (const [name, [rim, face]] of Object.entries(woods)) {
    write(`gui/screen/hanging_sign/${name}`, 72, 72, [
        rect(0, 0, 72, 8.5, 2.2, '#2c282d'), rect(1, 1, 70, 5.5, 1.2, rim),
        ...[9, 54].flatMap(x => [rect(x, 6, 9, 24, 1.8, '#343038'), rect(x + 2.5, 8.5, 4, 21.5, 1.5, '#88838c')]),
        rect(4.5, 27, 63, 45, 3, '#382f36'), rect(5.25, 27.75, 61.5, 43.5, 2.25, rim),
        rect(6, 28.5, 60, 41.5, 1.5, face),
    ].join('\n'));
}

// Single translucent layer per native fill: the fill's incoming alpha remains authoritative.
for (const [name, height, radius, color] of [
    ['chat/line', 9, 0, '#26212d'], ['chat/input', 12, 2, '#30273a'],
    ['scoreboard/header', 9, 0, '#503d63'], ['scoreboard/body', 45, 0, '#2b2536'],
    ['player_list/panel', 32, 3, '#282231'], ['player_list/row', 8, 1.25, '#75617f'],
    ['subtitles/backdrop', 10, 2.25, '#30273a'],
]) write(`hud/${name}`, 96, height, rect(0, 0, 96, height, radius, color));
