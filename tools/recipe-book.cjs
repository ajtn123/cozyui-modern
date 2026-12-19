// SPDX-License-Identifier: GPL-3.0-only
'use strict';

const fs = require('node:fs');
const path = require('node:path');
const panel = require('./panel.js');

const out = path.resolve(__dirname, '../src/svg/assets/assets/cozyui_modern/svg/gui/overlay/recipe_book');
fs.mkdirSync(out, {recursive: true});
const header = '<!-- SPDX-License-Identifier: GPL-3.0-only -->\n<!-- Generated with tools/recipe-book.cjs. -->\n';
const write = (name, svg) => fs.writeFileSync(path.join(out, `${name}.svg`), header + svg + '\n');
const wrap = (w, h, layers) => `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 ${w} ${h}">\n${layers.join('\n')}\n</svg>`;
const shell = {outline: '#17181b', rimColor: '#a6a8ac', ledgeColor: '#777980', color: '#2a2b30'};
const subdued = {outline: '#202123', rimColor: '#97999e', ledgeColor: '#4d4e55', color: '#6b6c72'};
const available = {outline: '#24223d', rimColor: '#afaff2', ledgeColor: '#4a4683', color: '#7775bd'};
const plate = (name, width, height, palette, geometry = {}) => {
    write(name, panel.generate({width, height, margin: 0, radius: 4, border: 0.75, ledge: 1,
        ...palette, ...geometry}).svg);
};
plate('sidebar', 147, 166, shell, {radius: 8, border: 1.4, ledge: 2});
plate('search', 98, 18, {outline: '#101114', rimColor: '#68676c', color: '#211f22'}, {ledge: 0});
plate('search_focused', 98, 18, {outline: '#1a1830', rimColor: '#aeaded', color: '#292632'}, {ledge: 0});
plate('filter_off', 26, 18, {outline: '#2d1816', rimColor: '#cc756d', ledgeColor: '#55302c', color: '#432729'});
plate('filter_off_focus', 26, 18, {outline: '#ffe5dd', rimColor: '#ed9184', ledgeColor: '#683431', color: '#583030'});
plate('filter_on', 26, 18, {outline: '#1b2b1b', rimColor: '#8fc77d', ledgeColor: '#344d2c', color: '#2c4229'});
plate('filter_on_focus', 26, 18, {outline: '#ebffe2', rimColor: '#a7dc8e', ledgeColor: '#456339', color: '#365433'});
plate('page', 12, 17, subdued, {radius: 3.5});
plate('page_focus', 12, 17, {...available, outline: '#efedff'}, {radius: 3.5});

for (const selected of [false, true]) {
    const {outline, rimColor, color} = selected ? {...available, color: '#6766a3'} : subdued;
    const right = selected ? 34 : 32;
    const layer = (x, top, bottom, r, fill) => `  <path fill="${fill}" d="M ${right} ${top} H ${x+r} Q ${x} ${top} ${x} ${top+r} V ${bottom-r} Q ${x} ${bottom} ${x+r} ${bottom} H ${right} Z"/>`;
    write(selected ? 'tab_selected' : 'tab', wrap(35, 27, [layer(0, 1, 26, 5, outline),
        layer(1, 2, 24, 4, rimColor), layer(2, 3, 23, 3, color)]));
}

for (const [state, palette] of [['ready', available], ['missing', subdued]]) {
    const {outline, rimColor, ledgeColor, color} = palette;
    const rect = (x, y, w, h, r, fill) => `  <rect x="${x}" y="${y}" width="${w}" height="${h}" rx="${r}" fill="${fill}"/>`;
    for (const grouped of [false, true]) {
        const stack = grouped ? [rect(3, 3, 21, 21, 4, outline), rect(4, 4, 19, 19, 3, ledgeColor)] : [];
        const size = grouped ? 21 : 23;
        write(`slot_${state}${grouped ? '_group' : ''}`, wrap(25, 25, [...stack,
            rect(1, 1, size, size, 4, outline), rect(2, 2, size - 2, size - 2, 3, rimColor),
            rect(2.75, 2.75, size - 3.5, size - 3.5, 2.25, color)]));
    }
    plate(`choice_${state}`, 24, 24, palette, {radius: 3, ledge: 0});
    plate(`choice_${state}_focus`, 24, 24, {...palette, outline: '#f1efff'}, {radius: 3, ledge: 0});
}
plate('choices', 33, 33, shell, {radius: 5, border: 1, ledge: 1.25});
