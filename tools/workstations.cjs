// SPDX-License-Identifier: GPL-3.0-only
'use strict';

const fs = require('node:fs');
const path = require('node:path');
const panel = require('./panel.js');
const slots = require('./slots.js');

const out = path.resolve(__dirname, '../src/svg/assets/assets/cozyui_modern/svg/gui/container');
const rect = (x, y, width, height, rx, fill) => `  <rect x="${x}" y="${y}" width="${width}" height="${height}" rx="${rx}" fill="${fill}"/>`;
function face(x, y, options) {
    const {group} = panel.generate({margin: 0, bottomMargin: 0, ...options});
    return group.replace('<g>', `  <g transform="translate(${x} ${y})">`).replace('\n</g>', '\n  </g>');
}
function write(name, width, height, ...layers) {
    const file = path.join(out, name + '.svg');
    fs.mkdirSync(path.dirname(file), {recursive: true});
    fs.writeFileSync(file, [
        '<!-- SPDX-License-Identifier: GPL-3.0-only -->',
        '<!-- Generated with tools/workstations.cjs using the panel and slot-grid generators. -->',
        `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 ${width} ${height}">`,
        ...layers, '</svg>', '',
    ].join('\n'));
}

const STANDARD_GRID_MARGIN = 3;
function standardGridFace(layout, {header = 0, ...colors}) {
    const border = 1, ledge = 2;
    // A standard 18-unit cell wraps a 16-unit item. Its rim is one more unit outside.
    const itemToFrame = (18 - slots.ITEM_SIZE) / 2 + 1 + STANDARD_GRID_MARGIN + 2 * border;
    const xs = layout.slots.map(slot => slot.x), ys = layout.slots.map(slot => slot.y);
    const x = Math.min(...xs) - itemToFrame;
    const y = Math.min(...ys) - itemToFrame - header;
    const right = Math.max(...xs) + slots.ITEM_SIZE + itemToFrame;
    const bottom = Math.max(...ys) + slots.ITEM_SIZE + itemToFrame + ledge;
    return {bottom, group: face(x, y, {...colors, width: right - x, height: bottom - y, radius: 7, border, ledge})};
}

const storageStyle = {rim: '#d7d9db', fill: '#939699', alternate: '#838689', divider: '#a7aaad', checkerboard: true};
// Workstations position this panel from the first main-inventory item slot at (8, 8).
const inventoryLayout = slots.layout('playerStorage');
const inventoryFace = standardGridFace(inventoryLayout, {color: '#b2b4b7', outline: '#151517', rimColor: '#d5d6d8'});
write('shared/player_inventory', inventoryLayout.width, inventoryFace.bottom,
    inventoryFace.group, slots.generate(inventoryLayout, storageStyle).group);

const anvilWellSize = 22;
const anvilWellLedge = 1.5;
const anvilWell = (x, result = false) => face(x, 44, {
    // Extend below the square face so the ledge does not consume any of the well.
    width: anvilWellSize, height: anvilWellSize + anvilWellLedge, radius: 5, border: 0.85, ledge: anvilWellLedge,
    color: result ? '#404956' : '#444c57', outline: '#171b23', rimColor: '#a5adb8', ledgeColor: '#343d4c',
});
write('anvil/workstation', 176, 76,
    face(1, 0, {width: 174, height: 76, margin: 0, radius: 7, ledge: 1.5,
        color: '#a6b0bd', outline: '#171b23', rimColor: '#c0c7d0', ledgeColor: '#616c7b'}),
    rect(35, 48, 107, 14, 2, '#616c7b'), anvilWell(24), anvilWell(73), anvilWell(131, true));
for (const [state, color, rimColor] of [['name', '#21262e', '#a9b3c1'], ['name_disabled', '#383f49', '#8994a2']]) {
    write(`anvil/${state}`, 110, 16, face(0, 0, {width: 110, height: 16, radius: 4,
        border: 0.75, ledge: 0, color, rimColor, outline: '#242932'}));
}

const beaconHeight = 134;
write('beacon/workstation', 230, beaconHeight,
    face(7, 98, {width: 216, height: beaconHeight - 98, radius: 7, color: '#bbb396', outline: '#222019', rimColor: '#ddd4b7'}),
    face(3, 0, {width: 224, height: 106, radius: 8, color: '#8abbb6', outline: '#172524', rimColor: '#c4e4e1'}),
    // An even margin gives two equal integer-width wells and the same gap between them.
    rect(9, 6, 103, 94, 4, '#d2e9e6'), rect(118, 6, 103, 94, 4, '#d2e9e6'),
    rect(10, 7, 101, 92, 3, '#263232'), rect(119, 7, 101, 92, 3, '#263232'),
    rect(134, 108, 20, 20, 4, '#e3dcc5'), rect(135, 109, 18, 18, 3, '#817b62'));

for (const [state, color, outline, rimColor, ledgeColor] of [
    ['normal', '#847b5d', '#181711', '#bcb392', '#554e39'],
    ['selected', '#c6a12a', '#fff7d5', '#ffe569', '#896a1b'],
    ['disabled', '#2f2a20', '#15130f', '#4d4634', '#242017'],
    ['highlighted', '#38ad90', '#132d27', '#99f6dc', '#1f775f'],
]) {
    write(`beacon/button_${state}`, 22, 22, face(0, 0, {width: 22, height: 22, radius: 5.5,
        border: 0.9, ledge: 1.75, color, outline, rimColor, ledgeColor}));
}

// Generate an independent 1×1 grid at each of the vanilla item origins.
const furnaceWells = [[56, 17], [56, 53], [116, 35]].map(([x, y]) =>
    slots.layout('custom', {width: 176, height: 76, x, y, columns: 1, rows: 1, pitch: 18}));
for (const [kind, color, rim, well, wellRim] of [
    ['furnace', '#b2b4b7', '#d6d7d9', '#656970', '#d7d9db'],
    ['blast_furnace', '#a8b3be', '#c9d4dc', '#424e5b', '#c7d0d9'],
    ['smoker', '#b9ac93', '#d9cdb4', '#584b3d', '#d7c8a9'],
]) {
    const wells = furnaceWells.map(layout => slots.generate(layout, {
        rim: wellRim, fill: well, alternate: well, divider: well, checkerboard: false, rimWidth: 1,
    }).group);
    write(`${kind}/workstation`, 176, 76,
        face(1, 0, {width: 174, height: 76, radius: 7, color, rimColor: rim, outline: '#191a1c'}), ...wells);
}

const brewingHeight = 81;
const brewingStyle = {rim: '#e8d9bf', fill: '#89715f', alternate: '#89715f', divider: '#89715f', checkerboard: false};
const brewingWells = [[17, 17], [79, 17], [56, 51], [79, 58], [102, 51]].map(([x, y]) =>
    slots.generate(slots.layout('custom', {width: 176, height: brewingHeight, x, y, columns: 1, rows: 1, pitch: 18}), brewingStyle).group);
const leftBottleCenter = 56 + 8; // Vanilla item X plus half the 16-unit item width.
const fuelY = 43; // Keep one clear row between the shadow and the bottle well.
const bubbles = [[5.5, 3, 1], [8, 8, 1.1], [3, 12, 1.35], [8.75, 16, 1.45], [4, 20, 1.65], [8, 25, 2.05]];
const brewingShadow = '#60473b';
const bubbleShapes = (color, offset = 0) => bubbles.map(([cx, cy, r]) =>
    `  <circle cx="${cx + offset}" cy="${cy + offset}" r="${r}" fill="${color}"/>`);
write('brewing_stand/workstation', 176, brewingHeight,
    face(1, 0, {width: 174, height: brewingHeight, radius: 7, color: '#c8af98', rimColor: '#e6d1bc',
        outline: '#251c18', ledgeColor: '#937664'}),
    // Cast the meter shadows once, behind both the idle shapes and the clipped active fills.
    rect(leftBottleCenter - 8, fuelY + 1, 18, 4, 2, brewingShadow),
    rect(leftBottleCenter - 9, fuelY, 18, 4, 2, '#89715f'),
    `  <g transform="translate(${leftBottleCenter - 6} 14)">`,
    ...bubbleShapes(brewingShadow, 1), ...bubbleShapes('#9b7c68'), '  </g>', ...brewingWells);
write('brewing_stand/fuel', 18, 4, rect(0, 0, 18, 4, 2, '#f4bc68'));
write('brewing_stand/bubbles', 12, 29, ...bubbleShapes('#fff2db'));

for (const [kind, inputX, resultX, faceColor, faceRim, gridRim, well, alternate, divider] of [
    ['crafting_table', 30, 124, '#b4b5b7', '#dadbdd', '#e0e0e2', '#888b8e', '#989b9e', '#aaadaf'],
    ['crafter', 26, 134, '#b99d99', '#dfc7c2', '#dbc2bc', '#887770', '#978480', '#ae9791'],
]) {
    const grid = slots.generate(slots.layout('custom', {width: 176, height: 76, x: inputX, y: 17, columns: 3, rows: 3, pitch: 18}),
        {rim: gridRim, fill: well, alternate, divider, checkerboard: true});
    const resultCenter = resultX + 8;
    write(`${kind}/workstation`, 176, 76,
        face(1, 0, {width: 174, height: 76, radius: 7, color: faceColor, rimColor: faceRim, outline: '#211c1c'}),
        grid.group, rect(resultCenter - 13, 30, 26, 26, 5, gridRim), rect(resultCenter - 12, 31, 24, 24, 4, well));
}
write('crafter/disabled_slot', 18, 18,
    rect(0, 0, 18, 18, 3, '#5d4847'), rect(1, 1, 16, 16, 2, '#3b2c2c'));

const dispenserLayout = slots.layout('custom', {width: 176, height: 166, x: 62, y: 17, columns: 3, rows: 3, pitch: 18});
const dispenserFace = standardGridFace(dispenserLayout, {header: 10, color: '#aaa38a', rimColor: '#d3cbb0',
    outline: '#25221b', ledgeColor: '#716b59'});
const dispenserGrid = slots.generate(dispenserLayout,
    {rim: '#d6cfb5', fill: '#686352', alternate: '#79745f', divider: '#8e886f', checkerboard: true});
write('dispenser/workstation', dispenserLayout.width, dispenserFace.bottom, dispenserFace.group, dispenserGrid.group);

const enchantChoice = {y: 14, width: 108, height: 19, rows: 3, topInset: 1}; // Vanilla choice stack with an art-only top inset.
const enchantBorder = 1, enchantLedge = 2;
const enchantingHeight = enchantChoice.y + enchantChoice.rows * enchantChoice.height + STANDARD_GRID_MARGIN
    + 2 * enchantBorder + enchantLedge;
const enchantSlots = slots.layout('custom', {width: 176, height: enchantingHeight, x: 15, y: 47, columns: 2, rows: 1, pitch: 20});
const enchantWell = slots.generate(enchantSlots, {rim: '#bdaeb8', fill: '#665963', alternate: '#665963',
    divider: '#bdaeb8', checkerboard: false, joinSpacedSlots: true});
write('enchanting_table/workstation', 176, enchantingHeight,
    face(1, 0, {width: 174, height: enchantingHeight, radius: 7, border: enchantBorder, ledge: enchantLedge,
        color: '#b7a0ab', outline: '#221a21', rimColor: '#d8c3cd', ledgeColor: '#7c6772'}), enchantWell.group);

for (const [state, color, rimColor, ledgeColor] of [
    ['normal', '#465d5d', '#819e9b', '#354747'],
    ['disabled', '#3c373f', '#55505a', '#302c35'],
    ['highlighted', '#3a716b', '#84c7be', '#2c544f'],
]) {
    // Inset the top by one unit without moving the bottom or changing the click target.
    write(`enchanting_table/choice_${state}`, enchantChoice.width, enchantChoice.height,
        face(0, enchantChoice.topInset, {width: enchantChoice.width, height: enchantChoice.height - enchantChoice.topInset,
            radius: 4, border: 0.75, ledge: 0.5,
            color, rimColor, ledgeColor, outline: '#201b24'}));
}

const hopperLayout = slots.layout('custom', {width: 176, height: 133, x: 44, y: 20, columns: 5, rows: 1, pitch: 18});
const hopperFace = standardGridFace(hopperLayout, {header: 10, color: '#8d929d', rimColor: '#b8bec8',
    outline: '#202129', ledgeColor: '#5e636e'});
const hopperGrid = slots.generate(hopperLayout, {rim: '#c0c5cf', fill: '#3e424e', alternate: '#4d515c',
    divider: '#5a5e69', checkerboard: true});
write('hopper/workstation', hopperLayout.width, hopperFace.bottom, hopperFace.group, hopperGrid.group);

const smallWell = (height, x, y, style) => slots.generate(slots.layout('custom', {
    width: 176, height, x, y, columns: 1, rows: 1, pitch: 18,
}), style).group;
const grindstoneHeight = 76;
const grindstoneStyle = {rim: '#c5d7d5', fill: '#637775', alternate: '#637775', divider: '#637775', checkerboard: false};
write('grindstone/workstation', 176, grindstoneHeight,
    face(1, 0, {width: 174, height: grindstoneHeight, radius: 7, color: '#a2b5b4', rimColor: '#c7d8d7',
        outline: '#1b2728', ledgeColor: '#657776'}),
    smallWell(grindstoneHeight, 49, 19, grindstoneStyle), smallWell(grindstoneHeight, 49, 40, grindstoneStyle),
    rect(124, 29, 26, 26, 5, grindstoneStyle.rim), rect(125, 30, 24, 24, 4, '#546967'));

const loomHeight = 81;
const loomWood = '#ab9b83', loomRim = '#ddcdb3';
const loomStyle = {rim: loomRim, fill: '#766753', alternate: '#766753', divider: loomRim, checkerboard: false, rimWidth: 1};
const loomInputs = slots.generate(slots.layout('custom', {
    width: 176, height: loomHeight, x: 13, y: 26, columns: 2, rows: 1, pitch: 20,
}), {...loomStyle, joinSpacedSlots: true});
write('loom/workstation', 176, loomHeight,
    face(1, 0, {width: 174, height: loomHeight, radius: 7, color: loomWood, outline: '#261e17',
        rimColor: loomRim, ledgeColor: '#74614d'}),
    loomInputs.group, smallWell(loomHeight, 23, 45, loomStyle),
    rect(57, 10, 77, 62, 5, loomRim), rect(58, 11, 75, 60, 4, '#40362b'),
    rect(119, 13, 12, 56, 3, '#30271f'),
    rect(138, 5, 26, 46, 4, loomRim), rect(139, 6, 24, 44, 3, '#544838'),
    rect(141, 55, 20, 20, 4, loomRim), rect(142, 56, 18, 18, 3, loomStyle.fill));
for (const [name, color, rimColor] of [
    ['pattern', '#716451', '#91816b'],
    ['pattern_highlighted', '#a48b69', '#dfc297'],
    ['pattern_selected', '#ad792e', '#f2c773'],
]) {
    write(`loom/${name}`, 14, 14, face(0.5, 0.5, {width: 13, height: 13, radius: 2.5,
        border: 0.5, ledge: 0, color, rimColor, outline: '#32291f'}));
}
for (const [name, color, rimColor] of [
    ['scroller', '#9b876d', '#decaac'],
    ['scroller_disabled', '#5b4e40', '#786653'],
]) {
    write(`loom/${name}`, 12, 15, face(0, 0, {width: 12, height: 15, radius: 3,
        border: 0.75, ledge: 1.5, color, rimColor, outline: '#2a221b'}));
}

const smithingHeight = 82;
const smithingRim = '#c9bedb';
const smithingInputs = slots.generate(slots.layout('custom', {
    width: 176, height: smithingHeight, x: 8, y: 48, columns: 3, rows: 1, pitch: 18,
}), {rim: smithingRim, fill: '#605673', alternate: '#6b607e', divider: '#7d718f', checkerboard: true});
write('smithing/workstation', 176, smithingHeight,
    face(1, 0, {width: 174, height: smithingHeight, radius: 7, color: '#a69ab7', outline: '#241d2f',
        rimColor: smithingRim, ledgeColor: '#716480'}),
    smithingInputs.group, rect(94, 44, 24, 24, 5, smithingRim), rect(95, 45, 22, 22, 4, '#514664'),
    rect(120, 12, 45, 65, 5, smithingRim), rect(121, 13, 43, 63, 4, '#393046'));

const stonecutterHeight = 80;
const stonecutterRim = '#c8d5dc';
const stonecutterStyle = {rim: stonecutterRim, fill: '#586b76', alternate: '#586b76', divider: '#586b76', checkerboard: false};
write('stonecutter/workstation', 176, stonecutterHeight,
    face(1, 0, {width: 174, height: stonecutterHeight, radius: 7, color: '#93a7b3', outline: '#202930',
        rimColor: stonecutterRim, ledgeColor: '#607581'}),
    smallWell(stonecutterHeight, 20, 33, stonecutterStyle),
    rect(138, 28, 26, 26, 5, stonecutterRim), rect(139, 29, 24, 24, 4, '#4a5c67'),
    rect(49, 12, 85, 61, 5, stonecutterRim), rect(50, 13, 83, 59, 4, '#34424b'),
    rect(119, 15, 12, 56, 3, '#28343c'));
for (const [name, color, rimColor] of [
    ['recipe', '#697e8b', '#8da3b0'],
    ['recipe_highlighted', '#537f96', '#a2cddd'],
    ['recipe_selected', '#306b86', '#84cbe3'],
]) {
    write(`stonecutter/${name}`, 16, 18, face(0.5, 0.5, {width: 15, height: 17, radius: 2.5,
        border: 0.5, ledge: 0, color, rimColor, outline: '#28343c'}));
}
for (const [name, color, rimColor] of [
    ['scroller', '#859ca9', '#c8d5dc'],
    ['scroller_disabled', '#46565f', '#657985'],
]) {
    write(`stonecutter/${name}`, 12, 15, face(0, 0, {width: 12, height: 15, radius: 3,
        border: 0.75, ledge: 1.5, color, rimColor, outline: '#25313a'}));
}

const cartographyStyle = {color: '#a4a9be', rimColor: '#cdd1df', outline: '#202331', ledgeColor: '#6c7287'};
const cartographyWell = (cx, cy, size, fill) => [
    rect(cx - size / 2, cy - size / 2, size, size, 4, '#ced2e1'),
    rect(cx - size / 2 + 1, cy - size / 2 + 1, size - 2, size - 2, 3, fill),
];
// Use the standard upper panel size. Its lower outline meets, but does not share, the inventory frame.
write('cartography_table/workstation', 176, 76,
    face(1, 0, {width: 174, height: 76, radius: 7, ...cartographyStyle}),
    ...cartographyWell(23, 23, 20, '#656c83'), ...cartographyWell(23, 60, 20, '#656c83'),
    ...cartographyWell(153, 47, 24, '#535b73'));

const creativeGrid = (x, y, columns, rows, style) => slots.generate(
    slots.layout('custom', {width: 195, height: 136, x, y, columns, rows, pitch: 18}), style).group;
const creativeFace = face(1, 0, {width: 193, height: 136, radius: 7, color: '#b2b4b7', outline: '#151517', rimColor: '#d5d6d8'});
const creativeHotbarStyle = {...storageStyle, fill: storageStyle.alternate, alternate: storageStyle.fill};
const creativeHotbar = creativeGrid(9, 112, 9, 1, creativeHotbarStyle);
// The trash is two units farther from slot nine than the other native slot intervals.
const creativeHotbarWithTrash = slots.generate(slots.layout('custom', {
    width: 195, height: 136, x: 9, y: 112, columns: 10, rows: 1, pitch: 18,
    columnGaps: [...Array(8).fill(0), 2],
}), {...creativeHotbarStyle, joinSpacedSlots: true, divider: storageStyle.rim,
    cellFill: (_row, col) => col === 9 ? '#805f61' : undefined});
const equipmentStyle = {...storageStyle, fill: '#85898e', checkerboard: false, rimWidth: 0.5};
const armorTop = 6, armorBottom = 33;
const {rimWidth: equipmentRim} = equipmentStyle;
const portraitY = armorTop - 1 - equipmentRim;
const portraitHeight = armorBottom - armorTop + 18 + 2 * equipmentRim;
write('creative_inventory/tab_inventory', 195, 136,
    creativeFace,
    // Match the armor wells' top, bottom, and half-unit rim without moving the vanilla preview.
    rect(72, portraitY, 34, portraitHeight, 3 + equipmentRim, equipmentStyle.rim),
    rect(72 + equipmentRim, portraitY + equipmentRim, 34 - 2 * equipmentRim, portraitHeight - 2 * equipmentRim, 3, '#303338'),
    ...[[35, 20], [54, armorTop], [54, armorBottom], [108, armorTop], [108, armorBottom]].map(([x, y]) =>
        creativeGrid(x, y, 1, 1, equipmentStyle)),
    creativeGrid(9, 54, 9, 3, storageStyle), creativeHotbarWithTrash.group);

for (const search of [false, true]) {
    write(`creative_inventory/tab_${search ? 'item_search' : 'items'}`, 195, 136, creativeFace,
        // Extend the search recess behind the grid far enough to meet its rounded upper-right corner.
        ...(search ? [rect(79, 3, 92, 19, 4, storageStyle.rim), rect(80, 4, 90, 17, 3, '#575b61')] : []),
        creativeGrid(9, 18, 9, 5, storageStyle), creativeHotbar,
        rect(174, 16, 14, 114, 3, storageStyle.rim), rect(175, 17, 12, 112, 2, '#393a40'));
}
for (const [name, color, rimColor] of [
    ['scroller', '#858589', '#c9c8cc'], ['scroller_disabled', '#46454a', '#67666b'],
]) {
    write(`creative_inventory/${name}`, 12, 15,
        face(0, 0, {width: 12, height: 15, radius: 3, border: 0.75, ledge: 1.5,
            color, rimColor, outline: '#151517'}));
}

const survivalLayout = slots.layout('inventory');
write('inventory/panel', survivalLayout.width, survivalLayout.height,
    face(1, 0, {width: 174, height: survivalLayout.height, radius: 7, color: '#b2b4b7', outline: '#151517', rimColor: '#d5d6d8'}),
    rect(25, 6, 51, 74, 4, storageStyle.rim), rect(26, 7, 49, 72, 3, '#303338'),
    slots.generate(survivalLayout, storageStyle).group);

const horseHeight = 78;
write('horse/panel', 176, horseHeight,
    face(1, 0, {width: 174, height: horseHeight, radius: 7, color: '#b2b4b7', outline: '#151517', rimColor: '#d5d6d8'}),
    rect(25, 16, 54, 56, 4, storageStyle.rim), rect(26, 17, 52, 54, 3, '#303338'),
    rect(78, 16, 92, 56, 4, storageStyle.rim), rect(79, 17, 90, 54, 3, '#3c3f45'));

write('nautilus/panel', 176, horseHeight,
    face(1, 0, {width: 174, height: horseHeight, radius: 7, color: '#abbebc', outline: '#151517', rimColor: '#d8e6e3'}),
    rect(27, 16, 50, 56, 4, '#657773'), rect(28, 17, 48, 54, 3, '#293b3e'));

const mountEquipmentStyle = {...storageStyle, fill: '#909499', alternate: '#85898e'};
for (const [name, rows] of [['equipment_single', 1], ['equipment_pair', 2]]) {
    const height = rows * 18 + 2;
    const layout = slots.layout('custom', {width: 20, height, x: 2, y: 2, columns: 1, rows, pitch: 18});
    write(`horse/${name}`, layout.width, height, slots.generate(layout, mountEquipmentStyle).group);
}
for (let columns = 1; columns <= 5; columns++) {
    const width = columns * 18 + 2;
    const layout = slots.layout('custom', {width, height: 56, x: 2, y: 2, columns, rows: 3, pitch: 18});
    write(`horse/storage_${columns}`, width, layout.height, slots.generate(layout, storageStyle).group);
}

// Shulkers tint the grayscale source at runtime. Bake the neutral tint into chest art so chest overrides use their authored colors.
for (const [name, rows] of [['shulker_box/workstation', 3], ['chest/three_rows', 3], ['chest/six_rows', 6]]) {
    const shade = value => '#' + (name.startsWith('chest/') ? [0xc7, 0xc9, 0xcc] : [255, 255, 255])
        .map(tint => Math.floor(value * tint / 255).toString(16).padStart(2, '0')).join('');
    const layout = slots.layout('custom', {width: 176, height: 114 + rows * 18, x: 8, y: 18, columns: 9, rows, pitch: 18});
    const pane = standardGridFace(layout, {header: 10, color: shade(0xe5), rimColor: shade(0xf5),
        outline: shade(0x19), ledgeColor: shade(0x9a)});
    const grid = slots.generate(layout, {rim: shade(0xee), fill: shade(0xb8), alternate: shade(0xa4),
        divider: shade(0xc4), checkerboard: true});
    write(name, layout.width, pane.bottom, pane.group, grid.group);
}

// The 276×166 merchant screen has a narrow offer list and a 176-unit right column.
// Item origins are (136,37), (162,37), (220,37); the first player slot is (108,84).
const merchantWell = {rim: '#dadcde', fill: '#777c83', alternate: '#777c83', divider: '#a0a4aa', checkerboard: false};
const merchantCosts = slots.layout('custom', {width: 276, height: 166, x: 136, y: 37, columns: 2, rows: 1, pitch: 18, columnGaps: [8]});
const merchantResult = slots.layout('custom', {width: 276, height: 166, x: 220, y: 37, columns: 1, rows: 1, pitch: 18});
write('merchant/workstation', 276, 166,
    face(101, 1, {width: 174, height: 78, radius: 7, color: '#b2b4b7', rimColor: '#d5d6d8', outline: '#151517'}),
    slots.generate(merchantCosts, {...merchantWell, joinSpacedSlots: true}).group,
    slots.generate(merchantResult, merchantWell).group,
    face(1, 1, {width: 103, height: 165, radius: 7, color: '#b2b4b7', rimColor: '#d5d6d8', outline: '#151517'}),
    rect(3, 17, 99, 142, 4, '#35383d'), rect(94, 18, 6, 140, 2, '#23262b'));
for (const [state, color, rim] of [['offer', '#555a62', '#858a91'], ['offer_highlighted', '#636e7d', '#c2d5ef']]) {
    write(`merchant/${state}`, 88, 20,
        face(0, 0.5, {width: 88, height: 19, radius: 3, border: 0.75, ledge: 1,
            color, rimColor: rim, outline: '#2a2e34', ledgeColor: '#3b4149'}));
}
for (const [state, color, rim] of [['scroller', '#a2a6ad', '#d5d8dd'], ['scroller_disabled', '#474b51', '#646870']]) {
    write(`merchant/${state}`, 6, 27,
        face(0, 0, {width: 6, height: 27, radius: 2, border: 0.75, ledge: 0,
            color, rimColor: rim, outline: '#23262b'}));
}
