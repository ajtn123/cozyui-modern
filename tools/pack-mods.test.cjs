// SPDX-License-Identifier: GPL-3.0-only
'use strict';

const assert = require('node:assert/strict');
const {execFileSync} = require('node:child_process');
const fs = require('node:fs');
const os = require('node:os');
const path = require('node:path');
const test = require('node:test');

const assets = 'src/svg/assets/assets/cozyui_modern/svg/compat';
function readSvgs(root) {
    const dir = path.join(root, assets);
    return Object.fromEntries(fs.readdirSync(dir, {recursive: true}).filter(name => name.endsWith('.svg')).sort()
        .map(name => [name, fs.readFileSync(path.join(dir, name), 'utf8').replaceAll('\r\n', '\n')]));
}

test('the pack artwork generator reproduces the checked-in SVGs', () => {
    const temp = fs.mkdtempSync(path.join(os.tmpdir(), 'cozyui-pack-art-'));
    try {
        const tools = path.join(temp, 'tools');
        fs.mkdirSync(tools);
        for (const name of ['pack-mods.cjs', 'svg-output.cjs', 'panel.js']) {
            fs.copyFileSync(path.join(__dirname, name), path.join(tools, name));
        }
        execFileSync(process.execPath, [path.join(tools, 'pack-mods.cjs')]);
        assert.deepEqual(readSvgs(temp), readSvgs(path.join(__dirname, '..')));
    } finally {
        fs.rmSync(temp, {recursive: true, force: true});
    }
});
