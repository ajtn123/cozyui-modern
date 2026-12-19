// SPDX-License-Identifier: GPL-3.0-only
'use strict';

const fs = require('node:fs');
const path = require('node:path');
const panel = require('./panel.js');
const out = path.resolve(__dirname, '../src/svg/assets/assets/cozyui_modern/svg/gui/widget/shared');
fs.mkdirSync(out, {recursive: true});
const header = '<!-- SPDX-License-Identifier: GPL-3.0-only -->\n<!-- Generated with tools/widgets.cjs. -->\n';
const write = (name, svg) => fs.writeFileSync(path.join(out, `${name}.svg`), header + svg + '\n');
const plate = (name, width, height, colors, geometry) => write(name, panel.generate({width, height, margin: 0,
    radius: 4.5, border: .85, ledge: 1.4, ...colors, ...geometry}).svg);
const gray = {outline: '#19181c', rimColor: '#aaa6ac', ledgeColor: '#545157', color: '#77747a'};
const violet = {outline: '#292345', rimColor: '#c5c0ff', ledgeColor: '#514787', color: '#7773c8'};
const muted = {outline: '#19181c', rimColor: '#5e5a60', ledgeColor: '#28262a', color: '#353237'};
plate('cross', 14, 14, gray, {radius: 3.5, ledge: 1});
plate('cross_highlighted', 14, 14, violet, {radius: 3.5, ledge: 1});
plate('lock', 20, 20, gray);
plate('lock_highlighted', 20, 20, violet);
plate('lock_disabled', 20, 20, muted);

plate('scroller', 6, 32, gray, {radius: 2, border: .65, ledge: 0});
plate('scroller_background', 6, 32, {outline: '#1c1a21', rimColor: '#504950', color: '#302c34'},
    {radius: 2, border: .65, ledge: 0});
const field = {outline: '#19171d', rimColor: '#696373', color: '#242128'};
plate('text_field', 200, 20, field, {radius: 3, border: .9, ledge: 0});
plate('text_field_highlighted', 200, 20, {...field, rimColor: '#bbb1f4'}, {radius: 3, border: .9, ledge: 0});
plate('preedit', 200, 19, {outline: '#26222c', rimColor: '#9a8cc7', color: '#eeeaf6'},
    {radius: 3, border: .8, ledge: 0});

for (const [name, rim, face] of [
    ['tab', '#615d68', '#302d35'],
    ['tab_highlighted', '#c1b9fa', '#47415d'],
    ['tab_selected', '#a29bac', '#37323c'],
    ['tab_selected_highlighted', '#e0d8ff', '#4e465e'],
]) {
    // Each layer has a rounded top and square sides where the tab meets the content area.
    write(name, `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 130 24">
  <rect x="0" y="0" width="130" height="24" rx="3" fill="#1c1a22"/>
  <rect x="0" y="5" width="130" height="19" fill="#1c1a22"/>
  <rect x="0.75" y="0.75" width="128.5" height="23.25" rx="2.25" fill="${rim}"/>
  <rect x="0.75" y="5" width="128.5" height="19" fill="${rim}"/>
  <rect x="1.65" y="1.65" width="126.7" height="22.35" rx="1.35" fill="${face}"/>
  <rect x="1.65" y="5" width="126.7" height="19" fill="${face}"/>
</svg>`);
}

// Only the border strips are drawn, so native world thumbnails remain completely visible in the opening.
write('slot_frame', `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 80 80">
  <rect x="0" y="0" width="80" height="80" rx="2.4" fill="#17161a"/>
  <rect x="0.65" y="0.65" width="78.7" height="78.7" rx="1.75" fill="#b5afb7"/>
  <rect x="1.65" y="1.65" width="76.7" height="76.7" rx="0.75" fill="#59545f"/>
</svg>`);
