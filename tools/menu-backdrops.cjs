// SPDX-License-Identifier: GPL-3.0-only
'use strict';

const fs = require('node:fs');
const path = require('node:path');
const root = path.resolve(__dirname, '../src/svg/assets/assets/cozyui_modern/svg/gui/screen');
function write(name, width, height, art) {
    const file = path.join(root, `${name}.svg`);
    fs.mkdirSync(path.dirname(file), {recursive: true});
    fs.writeFileSync(file, `<!-- SPDX-License-Identifier: GPL-3.0-only -->
<!-- Generated with tools/menu-backdrops.cjs. -->
<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 ${width} ${height}">
${art}
</svg>\n`);
}
for (const [name, color, opacity] of [
    ['menu/background', '#3c445a', .25], ['menu/list_background', '#2c3242', .5],
    ['menu/tab_header', '#3c445a', .18], ['inworld/menu_background', '#393a3c', .25],
    ['inworld/list_background', '#1b1c23', .5],
]) write(name, 32, 32, `  <rect x="0" y="0" width="32" height="32" fill="${color}" fill-opacity="${opacity}"/>`);
