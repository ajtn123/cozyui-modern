// SPDX-License-Identifier: GPL-3.0-only
'use strict';

const fs = require('node:fs');
const path = require('node:path');

const root = path.resolve(__dirname, '../src/svg/assets/assets/cozyui_modern/svg');

// Keep element strings as authored, including indentation and attribute order.
function svg(width, height, ...lines) {
    return `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 ${width} ${height}">\n${lines.join('\n')}\n</svg>`;
}

function svgWriter(directory, attribution) {
    const header = `<!-- SPDX-License-Identifier: GPL-3.0-only -->\n<!-- ${attribution} -->\n`;
    return (name, source) => {
        const file = path.join(root, directory, `${name}.svg`);
        fs.mkdirSync(path.dirname(file), {recursive: true});
        fs.writeFileSync(file, header + source + '\n');
    };
}

module.exports = {svg, svgWriter};
