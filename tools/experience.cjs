// SPDX-License-Identifier: GPL-3.0-only
'use strict';

const {svg, svgWriter} = require('./svg-output.cjs');
const write = svgWriter('', 'Generated with tools/experience.cjs.');
const palette = '#8ce58b;#80dfb3;#7fdbea;#8ab7f0;#b2a4ee;#e3a4ca;#e8bb8c;#d0dd86;#8ce58b';

function writeBar(name, width, fill, animated = false) {
    const rect = `  <rect x="1" y="1" width="${width - 2}" height="3" rx="1.5" fill="${fill}"`;
    const body = animated ? `${rect}>
    <animate attributeName="fill" values="${palette}"
             dur="40s" calcMode="linear" repeatCount="indefinite"/>
  </rect>` : `${rect}/>`;
    write(name, svg(width, 5, body));
}

for (const [base, width] of [['hud/experience', 182], ['gui/container/merchant/experience', 102]]) {
    writeBar(`${base}/track`, width, '#565354');
    writeBar(`${base}/fill`, width, '#8ce58b', true);
}
writeBar('gui/container/merchant/experience/preview', 102, '#f1f0f3');
writeBar('hud/jump/track', 182, '#565354');
writeBar('hud/jump/charge', 182, '#9bcfff');
writeBar('hud/jump/cooldown', 182, '#8d7aaf');
