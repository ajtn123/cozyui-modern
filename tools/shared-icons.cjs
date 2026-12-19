// SPDX-License-Identifier: GPL-3.0-only
'use strict';

const fs = require('node:fs');
const path = require('node:path');
const out = path.resolve(__dirname, '../src/svg/assets/assets/cozyui_modern/svg/gui/icon');
fs.mkdirSync(out, {recursive: true});

function write(name, w, h, art) {
    fs.writeFileSync(path.join(out, `${name}.svg`), `<!-- SPDX-License-Identifier: GPL-3.0-only -->
<!-- Generated with tools/shared-icons.cjs. -->
<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 ${w} ${h}">
${art}
</svg>
`);
}

write('new_realm_accents', 40, 20, `  <g fill="#201a21">
    <path d="M 4 5 L 7 6 L 8 3 L 9 6 L 12 7 L 9 8 L 8 11 L 7 8 L 4 7 Z"/>
    <path d="M 27 13 L 30 12 L 31 9 L 32 12 L 35 13 L 32 14 L 31 17 L 30 14 Z"/>
  </g>
  <g fill="#ffcb78">
    <path d="M 5 6.8 L 7.4 6.6 L 8 4.6 L 8.6 6.6 L 10.6 7 L 8.6 7.5 L 8 9.6 L 7.4 7.5 Z"/>
    <path d="M 28.4 13 L 30.4 12.5 L 31 10.4 L 31.6 12.5 L 33.6 13 L 31.6 13.5 L 31 15.6 L 30.4 13.5 Z"/>
  </g>`);
write('trial', 8, 8, `  <path fill="#000000" d="M 0.7 3.6 L 3.6 0.7 Q 4 0.3 4.4 0.7 L 7.3 3.6 Q 7.7 4 7.3 4.4 L 4.4 7.3 Q 4 7.7 3.6 7.3 L 0.7 4.4 Q 0.3 4 0.7 3.6 Z"/>
  <path fill="#65dcbf" d="M 1.8 4 L 4 1.8 L 6.2 4 L 4 6.2 Z">
    <animate attributeName="fill" dur="1s" calcMode="linear" repeatCount="indefinite" values="#65dcbf;#65dcbf;#65dcbf;#aef8e4;#65dcbf"/>
  </path>`);

write('notification_dot', 8, 8, `  <circle cx="4" cy="4" r="4" fill="#3c2027"/>
  <circle cx="4" cy="4" r="3.45" fill="#b53e3d"/>`);
