# Pack-mod artwork for CozyUI Modern

This first pass targets the Minecraft 26.1.2 NeoForge builds pinned in GTOCEuM. The integrations are optional. The runtime hooks match known sprite IDs, exact atlas regions, or a named JEI navigation color. Xaero’s Minimap border is a plain texture replacement and needs no mixin. No CozyUI+ textures, fonts, or OptiGUI rules are bundled. Fogg05 (零雾〇五)’s CozyUI+ v1.11 is the visual reference.

| Mod in the pack | Version | Styled in this pass | Still native |
| --- | --- | --- | --- |
| AppleSkin | 3.0.9 for 26.1 | Saturation outline, exhaustion strip, tooltip hunger outline | Other food and recovery detail; AppleSkin still positions, clips, and fades the overlays |
| Overflowing Bars | 26.1.0 | Armor and overflow hearts, including mixed armor, half hearts, blinking, and Hardcore | Toughness and tiny row counts |
| Jade | 26.1.12 | Dark, Waila, and Create tooltip backdrops | Selected theme, opacity, foreground, progress, frames, and custom theme sprites |
| Just Enough Items | 29.54.0.123 | Recipe, ingredient, and bookmark panels; category tabs; supported slot, button, search, scrollbar, and page-arrow sprites. Catalyst slots and recipe-option buttons float without side backplates. Navigation title and page labels have no backdrop. | Recipe content, input, item stacks, and unlisted sprite draws |
| Xaero’s Minimap | 26.6.2 | Rounded corners on the square minimap border; styled round border; translucent and thin options | Terrain, compass, waypoints, other markers, and visibility, sizing and positioning rules |
| Xaero’s World Map | 1.47.2 | None | All World Map artwork and controls |

`node tools/pack-mods.cjs` regenerates the original SVGs under `compat/` in the mod’s SVG tree. Several hooks reuse existing CozyUI Modern meters, panels, or Tabler glyphs. Those hooks [reload and validate their SVGs](VANILLA_ART.md#authoring-and-regenerating-svg-art) like the vanilla replacements.

### Minimap border texture

Gradle’s `preprocessSvg` task bakes the 256×256 [source SVG](../src/svg/assets/assets/cozyui_modern/svg/compat/xaero/minimap_frame.svg) into a 1024×1024 PNG at `assets/xaerobetterpvp/gui/minimap_frame.png` in the JAR. Xaero loads it like its original frame, with the same UVs, sampler, mesh, and framebuffer. No rasterization happens in the client, and the source SVG is not bundled. To preview a source edit without rebuilding the JAR, copy the generated PNG from `build/generated/cozyuiSvg/` into a resource pack at that same `assets/` path and press F3+T.

An optional `AFTER` dependency puts CozyUI Modern after the minimap inside NeoForge’s **Mod Resources** group. Xaero is not required. To replace the CozyUI border, put a resource pack with that PNG path **above Mod Resources**. To restore Xaero’s original border without removing CozyUI Modern, use a resource pack with the original PNG at the same path.

Run `node --test tools/pack-mods.test.cjs` to check that regeneration reproduces the checked-in SVG sources. When updating a pack mod, verify the real draws rather than relying on the reference filenames. In particular, Overflowing Bars uses split HUD sprites, and JEI uses current `_v2` sprites through both nine-sliced atlas and whole-region draws. Unknown paths and partial sprites retain the original rendering.
