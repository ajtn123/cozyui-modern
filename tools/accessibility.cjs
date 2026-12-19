// SPDX-License-Identifier: GPL-3.0-only
'use strict';

const fs = require('node:fs');
const path = require('node:path');
const panel = require('./panel.js');

const out = path.resolve(__dirname, '../src/svg/assets/assets/cozyui_modern/svg/gui/widget/accessibility');
fs.mkdirSync(out, {recursive: true});
for (const [state, color, outline] of [['normal', '#858183'], ['highlighted', '#7971c0', '#f5f3ff']]) {
    const {svg} = panel.generate({width: 20, height: 20, color, outline, margin: 0, bottomMargin: 0, radius: 5});
    const source = '<!-- SPDX-License-Identifier: GPL-3.0-only -->\n' +
        '<!-- Generated with tools/accessibility.cjs using the panel generator. -->\n';
    fs.writeFileSync(path.join(out, `${state}.svg`), source + svg + '\n');
}
