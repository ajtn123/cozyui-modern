// SPDX-License-Identifier: GPL-3.0-only
'use strict';

const fs = require('node:fs');
const path = require('node:path');
const out = path.resolve(__dirname, '../src/svg/assets/assets/cozyui_modern/svg');
const palette = '#8ce58b;#80dfb3;#7fdbea;#8ab7f0;#b2a4ee;#e3a4ca;#e8bb8c;#d0dd86;#8ce58b';

function writeBar(name, width, fill, animated = false) {
    const rect = `  <rect x="1" y="1" width="${width - 2}" height="3" rx="1.5" fill="${fill}"`;
    const body = animated ? `${rect}>
    <animate attributeName="fill" values="${palette}"
             dur="40s" calcMode="linear" repeatCount="indefinite"/>
  </rect>` : `${rect}/>`;
    const file = path.join(out, name + '.svg');
    fs.mkdirSync(path.dirname(file), {recursive: true});
    fs.writeFileSync(file, `<!-- SPDX-License-Identifier: GPL-3.0-only -->
<!-- Generated with tools/experience.cjs. -->
<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 ${width} 5">
${body}
</svg>
`);
}

for (const [base, width] of [['hud/experience', 182], ['gui/container/merchant/experience', 102]]) {
    writeBar(`${base}/track`, width, '#565354');
    writeBar(`${base}/fill`, width, '#8ce58b', true);
}
writeBar('gui/container/merchant/experience/preview', 102, '#f1f0f3');
writeBar('hud/jump/track', 182, '#565354');
writeBar('hud/jump/charge', 182, '#9bcfff');
writeBar('hud/jump/cooldown', 182, '#8d7aaf');
