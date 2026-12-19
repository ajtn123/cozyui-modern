# Pack-mod artwork for CozyUI Modern

This first pass targets the Minecraft 26.1.2 NeoForge builds pinned in GTOCEuM. All six mods are optional to CozyUI Modern: the hooks match known sprite IDs or exact atlas regions without linking to their classes. No CozyUI+ textures, fonts, or OptiGUI rules are bundled. Fogg05 (零雾〇五)’s CozyUI+ v1.11 is the visual reference.

| Mod in the pack | Version | Styled in this pass | Still native |
| --- | --- | --- | --- |
| AppleSkin | 3.0.9 for 26.1 | Saturation outline, exhaustion strip, tooltip hunger outline | Other food and recovery detail; AppleSkin still positions, clips, and fades the overlays |
| Overflowing Bars | 26.1.0 | Armor and overflow hearts, including mixed armor, half hearts, blinking, and Hardcore | Toughness and tiny row counts |
| Jade | 26.1.12 | Dark, Waila, and Create tooltip backdrops | Selected theme, opacity, foreground, progress, frames, and custom theme sprites |
| Just Enough Items | 29.54.0.123 | Recipe, ingredient, and bookmark panels; supported slot, button, search, scrollbar, and page-arrow sprites | Recipe content, input, item stacks, and unlisted sprite draws |
| Xaero’s Minimap | 26.6.2 | The death waypoint glyph drawn through the GUI atlas, keeping Xaero’s separate foreground and shadow draws | Live map frame, terrain, and markers rendered through the minimap framebuffer |
| Xaero’s World Map | 1.47.2 | Zoom-in and zoom-out glyphs, preserving their hover offset and tint | Map content, other atlas icons, and effects |

`node tools/pack-mods.cjs` regenerates the original SVGs under `compat/` in the mod’s SVG tree. Several hooks reuse existing CozyUI Modern meters, panels, or Tabler glyphs. The Minimap death waypoint uses Tabler’s `skull` (`U+F292`); the World Map zoom controls reuse `plus` and `minus`. The artwork [reloads and validates](VANILLA_ART.md#authoring-and-regenerating-svg-art) like the vanilla replacements.

When updating a pack mod, verify the real draws rather than relying on the reference filenames. In particular, Overflowing Bars uses split HUD sprites, and JEI uses current `_v2` sprites through both nine-sliced atlas and whole-region draws. Unknown paths and partial sprites retain the original rendering.
