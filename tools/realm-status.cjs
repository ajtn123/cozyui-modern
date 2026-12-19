// SPDX-License-Identifier: GPL-3.0-only
'use strict';

const fs = require('node:fs');
const path = require('node:path');
const out = path.resolve(__dirname, '../src/svg/assets/assets/cozyui_modern/svg/gui/screen/realms/status');
fs.mkdirSync(out, {recursive: true});

const colors = ['#ff7465', '#ffd573', '#8de2a8'];
const dim = ['#4c292d', '#494027', '#293d32'];
const wells = [6, 14, 22];
for (const [name, active] of Object.entries({closed: 0, expired: -1, expires_soon: 1, open: 2})) {
    const lamps = wells.map((y, i) => {
        const fill = i === active ? colors[i] : active === -1 ? '#353137' : dim[i];
        const circle = `  <circle cx="5" cy="${y}" r="2.55" fill="${fill}"`;
        if (i !== active || name !== 'expires_soon') return circle + '/>';
        return `${circle}>
    <animate attributeName="fill" dur="1s" calcMode="linear" repeatCount="indefinite" values="${fill};#66502c;${fill}"/>
  </circle>`;
    });
    fs.writeFileSync(path.join(out, `${name}.svg`), `<!-- SPDX-License-Identifier: GPL-3.0-only -->
<!-- Generated with tools/realm-status.cjs. -->
<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 10 28">
  <rect x="0" y="0" width="10" height="28" rx="3.2" fill="#17161a"/>
  <rect x="0.8" y="0.8" width="8.4" height="26.4" rx="2.4" fill="#77727e"/>
  <rect x="1.5" y="1.5" width="7" height="25" rx="1.9" fill="#2c2930"/>
  <g fill="#18171b">
${wells.map(y => `    <circle cx="5" cy="${y}" r="3.1"/>`).join('\n')}
  </g>
${lamps.join('\n')}
</svg>
`);
}
