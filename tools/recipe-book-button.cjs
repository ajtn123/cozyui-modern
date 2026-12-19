// SPDX-License-Identifier: GPL-3.0-only
'use strict';

const fs = require('node:fs');
const path = require('node:path');
const panel = require('./panel.js');

const out = path.resolve(__dirname, '../src/svg/assets/assets/cozyui_modern/svg/gui/widget/recipe_book');
fs.mkdirSync(out, {recursive: true});
for (const [state, color, outline, rimColor, ledgeColor] of [
    ['normal', '#547360', '#192820', '#93ad9b', '#334c3c'],
    ['highlighted', '#679780', '#e6fff3', '#b4dcc8', '#406850'],
]) {
    const {svg} = panel.generate({width: 20, height: 19, margin: 0, bottomMargin: 0, radius: 4.5,
        border: 0.8, ledge: 1.5, color, outline, rimColor, ledgeColor});
    const source = '<!-- SPDX-License-Identifier: GPL-3.0-only -->\n' +
        '<!-- Generated with tools/recipe-book-button.cjs using the panel generator. -->\n';
    fs.writeFileSync(path.join(out, `${state}.svg`), source + svg + '\n');
}
