# Pack-mod artwork for CozyUI Modern

This first pass targets the Minecraft 26.1.2 NeoForge builds pinned in GTOCEuM. The integrations are optional. They match known sprite IDs, exact atlas regions, or a named JEI navigation color. A separate optional mixin swaps only Xaero’s Minimap frame texture. No CozyUI+ textures, fonts, or OptiGUI rules are bundled. Fogg05 (零雾〇五)’s CozyUI+ v1.11 is the visual reference.

| Mod in the pack | Version | Styled in this pass | Still native |
| --- | --- | --- | --- |
| AppleSkin | 3.0.9 for 26.1 | Saturation outline, exhaustion strip, tooltip hunger outline | Other food and recovery detail; AppleSkin still positions, clips, and fades the overlays |
| Overflowing Bars | 26.1.0 | Armor and overflow hearts, including mixed armor, half hearts, blinking, and Hardcore | Toughness and tiny row counts |
| Jade | 26.1.12 | Dark, Waila, and Create tooltip backdrops | Selected theme, opacity, foreground, progress, frames, and custom theme sprites |
| Just Enough Items | 29.54.0.123 | Recipe, ingredient, and bookmark panels; category tabs; supported slot, button, search, scrollbar, and page-arrow sprites. Catalyst slots and recipe-option buttons float without side backplates. Navigation title and page labels have no backdrop. | Recipe content, input, item stacks, and unlisted sprite draws |
| Xaero’s Minimap | 26.6.2 | Rounded corners on the square minimap border; styled round border; translucent and thin options | Terrain, compass, waypoints, other markers, and visibility, sizing and positioning rules |
| Xaero’s World Map | 1.47.2 | None | All World Map artwork and controls |

`node tools/pack-mods.cjs` regenerates the original SVGs under `compat/` in the mod’s SVG tree. Several hooks reuse existing CozyUI Modern meters, panels, or Tabler glyphs. When Xaero’s Minimap is installed, resource preparation rasterizes the dedicated frame atlas in memory at 1024×1024 from a 256×256 vector SVG of straight rails and Bézier corner bands. Reload uploads the texture even while the map is hidden; no rasterization happens during drawing. The denser texture keeps Xaero’s normalized UVs, sampler, mesh, and framebuffer unchanged. Missing or invalid atlas art falls back to Xaero’s frame. The artwork [reloads and validates](VANILLA_ART.md#authoring-and-regenerating-svg-art) like the vanilla replacements.

Run `node --test tools/pack-mods.test.cjs` to check that regeneration reproduces the bundled SVG sources. When updating a pack mod, verify the real draws rather than relying on the reference filenames. In particular, Overflowing Bars uses split HUD sprites, and JEI uses current `_v2` sprites through both nine-sliced atlas and whole-region draws. Unknown paths and partial sprites retain the original rendering.
