# Vanilla artwork slots for CozyUI Modern

Artists work under `src/svg/assets/assets/cozyui_modern/svg/`. A resource pack uses the same layout starting at `assets/cozyui_modern/svg/`. See the [README](../README.md#authoring-subset) for the supported SVG subset. Use original or appropriately licensed artwork, and keep per-file attribution and license notices.

## Active slots

These slots already have a draw hook. Replace or override the listed file to preview new artwork without a code change. Use the viewBoxes below to match the in-game clip rectangle: one SVG unit equals one Minecraft GUI unit, not one monitor pixel. The viewBox origin is anchored at the top-left of the draw slot. Art is not scaled or centered to fit, and anything outside the slot is clipped.

| Path relative to `svg/` | ViewBox | Placement |
| --- | --- | --- |
| `gui/container/chest/three_rows.svg` | `0 0 176 79` | Three-row upper panel for chests, barrels, and Ender Chests, above the shared player inventory |
| `gui/container/shulker_box/workstation.svg` | `0 0 176 79` | Three-row Shulker Box panel; the grayscale art is tinted separately from the player inventory |
| `gui/container/chest/six_rows.svg` | `0 0 176 133` | Six-row upper chest panel above the shared player inventory |
| `gui/container/shared/player_inventory.svg` | `0 0 176 91` | Reusable three-row player storage grid and hotbar for workstation screens |
| `gui/container/merchant/workstation.svg` | `0 0 276 166` | Left trade list and upper-right transaction panel for villagers and wandering traders |
| `gui/container/merchant/offer{,_highlighted}.svg` | `0 0 88 20` | Native offer button faces, including hover and keyboard focus |
| `gui/container/merchant/scroller{,_disabled}.svg` | `0 0 6 27` | Scroll thumbs placed by the native trade list |
| `gui/widget/list_action/{left,right}{,_highlighted}.svg` | `0 0 16 22` | Select, unselect, or join controls on pack and server icons |
| `gui/widget/list_action/{up,down}{,_highlighted}.svg` | `0 0 12 13` | Reorder controls on pack and server icons |
| `gui/container/nautilus/panel.svg` | `0 0 176 78` | Nautilus upper panel with the native model opening and reused mount equipment wells |
| `gui/screen/book/page.svg` | `0 0 192 192` | Page artwork shared by reading, writing, and signing |
| `gui/screen/hanging_sign/<wood>.svg` | `0 0 72 72` | All twelve vanilla hanging-sign editor backdrops, with distinct wood palettes |
| `hud/chat/{line,input}.svg` | `0 0 96 9` / `0 0 96 12` templates | Chat message rows, queue/prompt bars, and chat input backdrop |
| `hud/scoreboard/{header,body}.svg` | `0 0 96 9` / `0 0 96 45` templates | Scoreboard title and score backdrops |
| `hud/player_list/{panel,row}.svg` | `0 0 96 32` / `0 0 96 8` templates | Player-list header, footer, list sheet, and individual entry backdrops |
| `hud/subtitles/backdrop.svg` | `0 0 96 10` template | Rounded sound-subtitle backdrops at the native size |
| `gui/widget/shared/{cross,cross_highlighted}.svg` | `0 0 14 14` | Realms close-button faces with a Tabler X |
| `gui/widget/shared/lock{,_disabled,_highlighted}.svg` | `0 0 20 20` | Difficulty lock faces shared between open and closed lock glyphs |
| `gui/widget/shared/{scroller,scroller_background}.svg` | `0 0 6 32` template | Scrollbar thumb and track at native positions and heights |
| `gui/widget/shared/text_field{,_highlighted}.svg` | `0 0 200 20` template | Unfocused and focused text fields |
| `gui/widget/shared/preedit.svg` | `0 0 200 19` template | Light composition panel behind Minecraft’s dark IME text |
| `gui/widget/shared/tab{,_highlighted,_selected,_selected_highlighted}.svg` | `0 0 130 24` template | Native screen tabs, with only top and side strips drawn when selected |
| `gui/widget/shared/slot_frame.svg` | `0 0 80 80` template | Realms world-slot border with a transparent thumbnail opening |
| `gui/screen/world_list/{join,marked_join}{,_highlighted}.svg` | `0 0 32 32` | World thumbnail play controls; marked versions leave room for the separate status layer |
| `gui/screen/world_list/{notice,error_highlighted,warning_highlighted}.svg` | `0 0 32 32` | Neutral, coral, or gold status mark drawn separately from the play control |
| `gui/screen/statistics/header.svg` | `0 0 18 18` | Statistics column button face; hover or focus still uses the shared slot |
| `gui/widget/slider/track{,_focused}.svg` | `0 0 64 20` template | Slider tracks with fixed corner radii |
| `gui/widget/slider/handle{,_highlighted}.svg` | `0 0 8 20` template | Native moving slider handle |
| `gui/screen/social/panel.svg` | `0 0 236 34` template | Resizable Social Interactions frame |
| `gui/screen/social/{button,button_highlighted,report_disabled}.svg` | `0 0 20 20` | Social Interactions report and show/hide chat button faces |
| `gui/screen/dialog/warning_button{,_highlighted,_disabled}.svg` | `0 0 20 20` | Dialog warning button faces |
| `gui/widget/list_separator/{solid,soft}.svg` | `0 0 32 1` template | One-unit, full-width header and footer lines before entering a world |
| `gui/widget/list_separator/inworld.svg` | `0 0 32 2` template | Rounded in-world list separators with six-unit horizontal margins |
| `gui/screen/menu/{background,list_background,tab_header}.svg` | `0 0 32 32` templates | Translucent menu, scrolling list, and tab-header tints |
| `gui/screen/inworld/{menu_background,list_background}.svg` | `0 0 32 32` templates | Shared in-world tint and an independent list tint when no shared backdrop covers the list |
| `gui/container/merchant/experience/{track,fill,preview}.svg` | `0 0 102 5` | Rounded track, animated current XP and pale projected XP, clipped to vanilla intervals |
| `gui/container/{crafter,crafting_table}/workstation.svg` | `0 0 176 76` | Separate 3 × 3 crafting faces and result wells over the shared player inventory |
| `gui/container/crafter/disabled_slot.svg` | `0 0 18 18` | Dark face for each disabled Crafter input slot |
| `gui/container/cartography_table/workstation.svg` | `0 0 176 76` | Standard-size upper face with its own outline above the shared inventory |
| `gui/container/cartography_table/preview_{map,scale}.svg` | `0 0 66 66` | Parchment frames behind the native map layers |
| `gui/container/cartography_table/preview_copy.svg` | `0 0 50 66` | Single sheet in each layer of the stacked map preview |
| `gui/container/bundle/{slot,slot_selected}.svg` | `-1 -1 26 26` | Bundle tooltip wells with a uniform rim and no foreground overlay |
| `gui/container/bundle/track.svg` | `-1 -1 98 15` | Bundle fullness track |
| `gui/container/bundle/{fill,full}.svg` | `-1 -1 96 15` template | Bundle fullness fill prepared at the native width |
| `gui/container/dispenser/workstation.svg` | `0 0 176 78` | Centered 3 × 3 upper panel shared by the Dispenser and Dropper |
| `gui/container/grindstone/workstation.svg` | `0 0 176 76` | Two input wells and a result well above the shared inventory |
| `gui/container/hopper/workstation.svg` | `0 0 176 45` | Compact centered five-slot grid and title space |
| `gui/container/loom/workstation.svg` | `0 0 176 81` | Input wells, pattern grid and track, banner preview, and result well |
| `gui/container/loom/pattern{,_highlighted,_selected}.svg` | `0 0 14 14` | Pattern button faces beneath vanilla previews |
| `gui/container/loom/scroller{,_disabled}.svg` | `0 0 12 15` | Scroll thumb in active and inactive states |
| `gui/container/smithing/workstation.svg` | `0 0 176 82` | Template/base/addition row, result well, and armor-stand recess |
| `gui/container/stonecutter/workstation.svg` | `0 0 176 80` | Input and output wells with a recessed recipe grid and scroll track |
| `gui/container/stonecutter/recipe{,_highlighted,_selected}.svg` | `0 0 16 18` | Recipe button faces beneath vanilla item previews |
| `gui/container/stonecutter/scroller{,_disabled}.svg` | `0 0 12 15` | Active and inactive thumbs at the vanilla scroll position |
| `gui/container/enchanting_table/workstation.svg` | `0 0 176 78` | Flat upper face with joined input wells and separate choice buttons |
| `gui/container/enchanting_table/choice_{normal,disabled,highlighted}.svg` | `0 0 108 19` | Enchantment choice faces; the native hitboxes and tier icons are unchanged |
| `gui/container/gamemode_switcher/panel.svg` | `0 0 125 75` | Translucent debug game mode switcher frame with an inset divider |
| `gui/container/gamemode_switcher/{slot,selection}.svg` | `0 0 26 26` | Normal and selected mode faces beneath the vanilla item icons |
| `gui/container/inventory/effect_background{,_ambient}.svg` | `0 0 32 32` template | Inventory effect cards, preserving fixed corners at vanilla’s compact or label-sized widths |
| `gui/container/inventory/panel.svg` | `0 0 176 166` | Integrated Survival Inventory: crafting, equipment, model recess, storage, and hotbar |
| `gui/container/horse/panel.svg` | `0 0 176 78` | Horse-family panel with a mount recess and space for chest storage |
| `gui/container/horse/equipment_{single,pair}.svg` | `0 0 20 20` or `0 0 20 38` | One visible equipment well or a joined saddle and armor column |
| `gui/container/horse/storage_{1…5}.svg` | `0 0 (18 × columns + 2) 56` | Three-row checkerboard sized to the vanilla mount’s chest capacity |
| `gui/container/creative_inventory/tab_inventory.svg` | `0 0 195 136` | Integrated player inventory, equipment and model wells, and trash-slot face on the Creative Inventory’s player tab |
| `gui/container/creative_inventory/tab_{items,item_search}.svg` | `0 0 195 136` | Creative item grids, hotbar, scroll track, and search-field recess when applicable |
| `gui/container/creative_inventory/tab_{top,bottom}_{selected,unselected}.svg` | `0 0 26 32` | Creative tab faces docked four units behind the frame |
| `gui/container/creative_inventory/scroller{,_disabled}.svg` | `0 0 12 15` | Creative scroll thumb, using the current vanilla scroll position |
| `gui/container/{furnace,blast_furnace,smoker}/workstation.svg` | `0 0 176 76` | Upper panels for all three vanilla cooking screens, above the shared player inventory |
| `gui/container/brewing_stand/workstation.svg` | `0 0 176 81` | Brewing panel and five slot wells above the shared inventory; no hint chart |
| `gui/container/brewing_stand/fuel.svg` | `0 0 18 4` | Fuel gauge fill |
| `gui/container/brewing_stand/bubbles.svg` | `0 0 12 29` | Lit bubbles clipped by Minecraft’s animation |
| `gui/container/anvil/workstation.svg` | `0 0 176 76` | Anvil panel above the shared player inventory |
| `gui/container/anvil/{name,name_disabled}.svg` | `0 0 110 16` | Anvil rename field face; text and editing remain vanilla |
| `gui/container/beacon/workstation.svg` | `0 0 230 134` | Beacon power panels and payment area above the shared player inventory |
| `gui/container/beacon/button_{normal,selected,disabled,highlighted}.svg` | `0 0 22 22` | Beacon button faces; the confirm and cancel marks use Tabler |
| `gui/container/shared/slot.svg` | `0 0 18 18` | Shared slot well for Stats, flat-world setup, and mount inventory draws using the vanilla slot sprite |
| `gui/container/shared/slot_hover.svg` | `0 0 20 20` | Shared hover art behind the item in container screens |
| `hud/hotbar/background.svg` | `0 0 182 22` | Main player hotbar backdrop |
| `hud/hotbar/selection.svg` | `0 0 24 23` | Animated-color outline around the selected hotbar item |
| `hud/hotbar/offhand_{left,right}.svg` | `0 0 29 24` | Mirrored offhand trays at the vanilla item anchors |
| `hud/locator/track.svg` | `0 0 182 5` | Locator bar track |
| `hud/locator/arrow_{up,down}.svg` | `0 0 7 5` | Locator elevation markers |
| `hud/locator/{dot_0,dot_1,dot_2,dot_3,bowtie}.svg` | `0 0 9 9` | Built-in waypoint markers, tinted by vanilla |
| `hud/experience/track.svg` | `0 0 182 5` | Track when vanilla shows the experience bar |
| `hud/experience/fill.svg` | `0 0 182 5` | Full-width fill with a 40-second color cycle; Minecraft's current XP clips it from the right |
| `hud/jump/{track,charge,cooldown}.svg` | `0 0 182 5` | Mounted jump bar, clipped and switched by Minecraft |
| `hud/crosshair/reticle.svg` | `0 0 15 15` | Rounded first-person crosshair; white is an inversion mask |
| `hud/crosshair/attack_{track,fill}.svg` | `0 0 16 4` | Inverting, left-to-right attack charge under the crosshair |
| `hud/crosshair/attack_ready.svg` | `0 0 16 16` | Fully charged marker under the crosshair |
| `hud/attack_indicator/hotbar_{track,fill}.svg` | `0 0 18 18` | Vertical attack meter beside the hotbar; native progress clips the fill from the bottom |
| `hud/vitals/{heart,heart_hardcore,armor,food,air,air_empty,air_burst}.svg` | `0 0 9 9` | Geometric HUD meter pips, tinted and clipped according to the native sprite state |
| `gui/widget/connection/{level,pending}_{1…5}.svg` | `0 0 10 8` | Connection strengths and the native pending animation frames |
| `hud/boss_bar/track.svg` | `0 0 182 5` | Shared boss-bar track with independent rim and center opacity |
| `hud/boss_bar/fill_{pink,blue,red,green,yellow,purple,white}.svg` | `0 0 182 5` | Boss health fill, clipped to Minecraft's current progress |
| `hud/boss_bar/notches_{6,10,12,20}.svg` | `0 0 182 5` | Dividers drawn once over the track and fill for the corresponding segmented styles |
| `hud/effects/{normal,ambient}.svg` | `0 0 24 24` | Effect badges under vanilla HUD icons |
| `hud/chat/modified_tag.svg` | `0 0 9 9` | Badge behind the question mark for a modified chat message |
| `gui/widget/checkbox/{normal,highlighted,selected}.svg` | `0 0 17 17` | Flat checkbox faces; focused states share the highlighted face |
| `gui/widget/recipe_book/{normal,highlighted}.svg` | `0 0 20 19` | Shared recipe-book toggle face with a ledge below the native hitbox, highlighted on hover or focus |
| `gui/overlay/recipe_book/sidebar.svg` | `0 0 147 166` | Recipe sidebar at the native panel origin |
| `gui/overlay/recipe_book/search{,_focused}.svg` | `0 0 98 18` | Search well and space for the magnifier, drawn behind the native edit box text |
| `gui/overlay/recipe_book/filter_{off,on}{,_focus}.svg` | `0 0 26 18` | Craftable filter, aligned with the search well without changing the native 26 × 16 hitbox |
| `gui/overlay/recipe_book/page{,_focus}.svg` | `0 0 12 17` | Shared face for the previous and next page controls |
| `gui/overlay/recipe_book/tab{,_selected}.svg` | `0 0 35 27` | Left-docked category tab faces drawn behind the sidebar, with native item icons |
| `gui/overlay/recipe_book/slot_{ready,missing}{,_group}.svg` | `0 0 25 25` | Recipe tile faces, including stacked wells for groups |
| `gui/overlay/recipe_book/choice_{ready,missing}{,_focus}.svg` | `0 0 24 24` | Recipe group popup choice faces |
| `gui/overlay/recipe_book/choices.svg` | `0 0 33 33` template | Resizable group popup frame |
| `gui/widget/accessibility/{normal,highlighted}.svg` | `0 0 20 20` | Enabled icon-only accessibility button face, selected by hover or keyboard focus |
| `gui/screen/advancements/frame.svg` | `0 0 252 140` | Solid window panel and bezel beneath the vanilla graph |
| `gui/screen/advancements/map/*.svg` | `0 0 48 48` | Five repeating map tiles behind the advancement graph |
| `gui/screen/advancements/tab_{above,below}[_selected].svg` | `0 0 28 32` | Top and bottom tab backgrounds |
| `gui/screen/advancements/tab_{left,right}[_selected].svg` | `0 0 32 28` | Left and right tab backgrounds |
| `gui/screen/advancements/widget/{task,goal,challenge}_{obtained,unobtained}.svg` | `0 0 26 26` | Graph and hover-card item frames; Minecraft draws the items above them |
| `gui/screen/advancements/widget/{card,bar_obtained,bar_unobtained}.svg` | `0 0 200 26` in the bundled SVGs | Dynamic hover-card and progress-bar templates; fixed insets and corner radii |

## Authoring and regenerating SVG art

1. **Find the source.** If an SVG starts with `Generated with tools/…` or `Generated by tools/…`, edit the named script, not its output. Edit an SVG without a generator marker directly. A resource-pack override is independent of the bundled generator.
2. **Regenerate only the affected family.** From the mod directory, for example:

   ```sh
   node tools/gamemode-switcher.cjs
   git diff -- src/svg/assets/
   ```

   The scripts use Node.js built-ins only. They overwrite the named files under `src/svg/assets/assets/cozyui_modern/svg/` and work independently of the current directory. Keep generator changes and any resulting SVG changes together. Running an unchanged generator should produce no diff.
3. **Validate before previewing.** Run `./gradlew preprocessSvg` (or `./gradlew.bat preprocessSvg` on Windows) to check the authoring subset. Rebuild and relaunch to test bundled changes, or put the normalized SVGs in a resource pack and use F3+T. Check Auto GUI Scale and scale 3 in a maximized window; verify the art still lines up with native items and controls. Active slots report missing or bad SVGs rather than falling back. Untouched vanilla elements are not treated as missing.

### Browser previews and shared tools

- Open [the panel generator](../tools/panel.html) directly in a browser to preview borders and a bottom ledge, copy an SVG `<g>`, or download a full SVG. The chest presets provide frames only. For the actual bundled chest panels and the separate shared player inventory, edit and run `tools/workstations.cjs`.
- Open [the slot-grid generator](../tools/slots.html) for the Survival Inventory, shared player storage, three- and six-row chest layouts, or a custom grid. The export contains just the wells, not the backing frame or the optional 16 × 16 item guides. Custom X and Y refer to the **item** origin, not the top-left of the well. For example, the top chest item starts at `(8, 18)`, inside the 18-unit cell starting at `(7, 17)`. A single well’s rim is independent of pitch; gaps between separate wells can constrain their rims.
- Reuse `panel.js` and `slots.js` for geometry shared by the browser previews and Node generators. For a Node generator, `svg(width, height, ...lines)` in [`svg-output.cjs`](../tools/svg-output.cjs) wraps a zero-origin SVG, and `svgWriter(directory, attribution)` writes a complete SVG with its license and generator comment. Keep dimensions, palettes, and state choices in the individual generator. Run `node --test tools/slots.test.cjs` after changing the slot geometry.

Run `node tools/boss-bars.cjs` to regenerate the boss-bar SVGs. The track uses a slot-specific two-rectangle template: a 182 × 5 outer rectangle and a centered 180 × 3 inner rectangle. The shader uses the rectangles' colors, radii and `fill-opacity` independently, as disjoint regions of a single draw. A browser reading the source as ordinary SVG will blend the center over the rim instead. Minecraft still selects the color and segment style, interpolates progress, and controls the label and bar stacking. NeoForge's boss-overlay customization event still runs before the bar is drawn.

### Shared inventory, anvil, and beacon

For new grid-backed workstation panels, use the generator’s three-GUI-unit default from the slot rims to the flat face edge. The borders and bottom ledge are added outside that margin; reserve title space separately.

`node tools/workstations.cjs` generates the workstation panels and their shared player inventory panel. The shared artboard is 176 × 91: the first storage item is at `(8, 8)` and the first hotbar item is at `(8, 66)`, with normal 18-unit spacing. `ContainerArt.drawPlayerInventory` takes the menu’s first storage slot and aligns the artboard to it. The artboard lands at `(0, 76)` in 176 × 166 workstations and `(28, 129)` in the 230 × 219 beacon. It contains no “Inventory” text; the vanilla inventory label is suppressed in these screens, and the beacon already omits it. Three- and six-row chests also use this shared panel, anchored at `(0, 77)` or `(0, 131)`.

The anvil’s hammer, plus, and arrow and the beacon’s pyramid marks use the Tabler font. The anvil keeps its title, edit box behavior, cost, and invalid-result logic; a standalone red Tabler X replaces the invalid-result sprite. The beacon workstation draws in front of the shared inventory frame. It uses four SVG button faces and Tabler check and X icons for confirm and cancel. It keeps its power/payment controls, effect icons, and accepted-item previews. No hook changes slots, input, or menu rules.

### Custom icon sizes

Use `TablerGlyph.drawCentered` and select a `TablerGlyph.Size` by role. These sizes describe the longest side of the glyph’s visible outline in GUI units, not the text advance, the shadow, or the underlying button or hitbox. The glyph’s proportions stay intact; groups such as the workstation arrow/X pair share a center and a size. Vanilla icons keep their existing dimensions.

| Size | GUI units | Examples |
| --- | ---: | --- |
| `BADGE` | 4 | Modified chat message question mark |
| `COMPACT` | 8 | Report message selection tick |
| `STANDARD` | 10 | Trash, checkbox, crafting arrows, and workstation plus/X |
| `LARGE` | 12 | Accessibility, Beacon buttons and tiers, furnace flame |
| `PROGRESS` | 16 | Brewing and furnace progress arrows |
| `DISPLAY` | 24 | Anvil hammer |

### Grindstone, Hopper, and Loom

`node tools/workstations.cjs` generates all three panels. The Grindstone uses the shared Tabler arrow and red X at the same center; the X appears only when vanilla signals an invalid result. The Hopper retains its menu title, centered over the compact five-slot grid with three units of flat face around the grid plus separate title space. The Loom joins the banner and dye wells, with a separate pattern-item well and one-unit rims on all three, and gives the pattern grid, scrollbar, and live banner preview their own recesses. It keeps all native item and banner previews, scroll and click targets, and tooltips. The layer-limit error uses the same Tabler X as the Grindstone. All three reuse the label-free shared player inventory without moving slots.

### Smithing Table and Stonecutter

`node tools/workstations.cjs` generates these panels. The Smithing Table joins the three input slots in one well and uses the shared Tabler hammer, arrow and error X. The animated empty-slot hints, armor-stand preview, and onboarding tooltips still use Minecraft’s positioning and state. The Stonecutter has a recessed picker with normal, highlighted and selected recipe faces and two scroll-thumb states. Minecraft still renders each recipe item, tracks hover and selection, and handles scrolling, crafting and transfers. Both use the label-free shared player inventory.

### Game Mode Switcher

`node tools/gamemode-switcher.cjs` generates the translucent panel, inset divider below the title, and both slot states. The selected face replaces the normal face beneath the item icon. Minecraft still draws the mode names, key hint, and all four item icons, and handles keyboard cycling, mouse selection, and permission checks.

### Chests and Shulker Boxes

Three- and six-row chests use the same upper layout as Shulker Boxes, sized to fit their own grids, with an independent neutral player inventory below. Chest art bakes in the neutral palette, so resource-pack overrides use their authored colors. The vanilla chest title, items, and CozyUI Modern slot highlight are unchanged.

`node tools/workstations.cjs` generates one grayscale upper panel for undyed boxes and all dye variants. The vanilla menu-open packet has no block position or dye. CozyUI Modern associates a normal, locally predicted box interaction with the immediately opened screen, discards unused predictions on acknowledgment, and uses neutral art for opens without a known color. The player inventory never takes the dye tint. Titles and all menu behavior are still Minecraft’s.

CozyUI+ uses OptiFine-format Custom GUI rules under `assets/minecraft/optifine/gui/container/`, which its `INFO.txt` documents as supported by OptiGUI. The rules select PNGs for individual Shulker dyes, Ender Chests, Dispensers, and Droppers, plus a generic chest rule. CozyUI Modern’s Shulker hook does not load those rules or depend on OptiGUI.

### Survival and Horse Inventory

`node tools/workstations.cjs` generates the integrated Survival Inventory face from the survival slot-grid preset, with a dark recess behind the existing player preview and a Tabler crafting arrow. Armor, offhand, the crafting label, effects, and both wide and narrow recipe-book behavior stay vanilla. The status-effect backgrounds are separate art slots, not part of the inventory panel.

Horse-family screens reuse the label-free player inventory. The upper panel uses vanilla’s saddle and armor availability to show one or both wells, and vanilla’s chest column count to draw zero to five columns of storage. Item icons and the mouse-following mount preview remain vanilla. Nautilus uses its own cool-toned 176 × 78 upper panel without a chest well, the same conditional saddle/armor wells, and the shared label-free player inventory. The model well is narrowed by two GUI units per side, including the preview clip, without changing the model center or scale. The saddle and Nautilus armor silhouettes and the live model remain native.

### Status effects

`node tools/effects.cjs` generates the regular warm-gray and ambient purple backgrounds. Inventory cards use the same resizable rectangle template as Advancement cards: the width comes from Minecraft and the corners and insets stay fixed. The HUD badges are fixed at 24 × 24. Both hooks only replace the background; Minecraft and NeoForge still control effect icons, HUD expiry flashing, labels, durations, tooltips, stacking and compact layout.

### Creative Inventory

`node tools/workstations.cjs` generates the three native 195 × 136 panels. The player tab has five wells for armor and offhand and a dark recess behind the vanilla player preview whose half-unit rim aligns with the armor wells. The trash slot at `(173, 112)` uses a Tabler `trash-x` (`U+EF88`) above a muted red face that shares the hotbar’s one-unit rim and has a divider against the last hotbar slot. Item and search tabs share a 9 × 5 checkerboard grid, hotbar, and scroll track. The search recess extends behind the grid’s upper-right corner so their outlines meet without a gap.

`node tools/creative-tabs.cjs` generates four faces with the same contour generator as Advancement tabs. All seven vanilla columns share them; selected tabs reach two units farther out. The selected face is drawn behind the panel, like the unselected faces. NeoForge’s page switch buttons use shadowed Tabler chevrons centered by their visible ink on the flat face, one unit above the button midpoint to clear the bottom ledge. The buttons keep their original bounds, callbacks, focus behavior, and narration labels. Minecraft retains the tab item icons, positions, tooltips, scroll behavior, search input, equipment markers, trash interaction, and mouse-following player preview. Unrecognized background textures keep their vanilla drawing path.

### Furnace, blast furnace, and smoker

All three vanilla cooking screens share a layout and use separate neutral gray, blue-gray, and warm-toned SVG panels. Each has one outer frame and three individual 1 × 1 slot wells with a one-unit rim, no nested panels, and no connecting bar. The Tabler flame brightens from the bottom as fuel remains and the arrow brightens from the left as cooking progresses. The hook uses Minecraft’s existing sprite clip rectangles; neither glyph slides or scales during progress. The recipe-book toggle keeps its vanilla position and behavior; slot items and the screen title remain vanilla.

### Crafter and Crafting Table

Both use a single upper face with a 3 × 3 checkerboard input grid and a rimmed result well at their respective vanilla coordinates. The Crafting Table uses a neutral gray panel and a white Tabler `arrow-right`. The Crafter uses a warm metal panel, a dark overlay only on disabled slots, and the same Tabler arrow in charcoal when unpowered and red when powered. The Crafter still uses Minecraft’s slot toggles, cursor, tooltip, and synced redstone state. The Crafting Table retains its recipe-book toggle, sidebar, placement, and crafting behavior.

### Dispenser and Dropper

Both blocks use Minecraft’s same generic 3 × 3 screen and `container/dispenser.png`. `node tools/workstations.cjs` generates a centered olive-gray face with a checkerboard grid at the native nine slots and a label-free player inventory below. The upper face overlaps the inventory frame by one unit. The grid has the standard three-unit clearance on the sides and below it, with extra space for the title above. The two-unit ledge is added below the margin. The default block title or custom name carried over from the placed item stays centered. Slot positions, item transfer, and redstone behavior are unchanged.

### Enchanting Table

`node tools/workstations.cjs` places the book, joined item and lapis wells, and enchantment choices directly on the upper frame without inner panels. The input wells share a rim and a center divider. The flat face ends three units below the last choice, excluding the rim and ledge. The upper frame overlaps the top of the label-free shared inventory. Each choice keeps the full native click rectangle, with state-specific SVG art inset one unit from the top and matching text colors. Tabler `number-1`, `number-2`, and `number-3` replace the tier sprites in their original 16 × 16 draw slots. Minecraft still draws the animated book, randomized rune labels, and level costs, and handles tooltips, eligibility, and applying the enchantment.

### Cartography Table

One standard-size upper face holds the inputs, map preview, and result. It ends at `y = 76`, just above the shared inventory frame, with no connecting strip. The SVG parchment frames and live map pixels are uniformly inset together to fit the upper face. The plain, scaled, and duplicate sheets retain Minecraft’s native map openings and layering. The lock state draws only a shadowed Tabler lock over the live map, without a backing. Tabler `plus`, `arrow-right`, and `x` replace the workstation symbols; the arrow switches to the red X only when Minecraft reports an invalid operation. Slot positions and map processing remain vanilla.

### Brewing stand

The brewing stand reuses the shared player inventory panel at `(0, 76)` without an inventory label. The upper face overlaps the shared frame to leave room for the middle bottle well. `node tools/workstations.cjs` builds the warm upper panel, its five 1×1 slot wells, and the fuel and bubble layers. The SVG fuel bar and bubbles are centered over the left bottle slot; the brew arrow is an unstretched Tabler `arrow-down` centered between the ingredient and middle bottle slots. There are no connecting lines. Each indicator has one fixed shadow offset one unit down and right, behind both the idle art and the active fill. Minecraft still supplies the fuel, brew progress and bubble clips, item and empty-slot sprites, and all menu behavior. The CozyUI+ brewing hint chart is intentionally omitted.

### Merchant trading

Villagers and wandering traders share one layout generated by `node tools/workstations.cjs`: the offers and scroll track on the left, and two joined cost wells plus a separate result well above the shared inventory at `(100, 76)` on the right. The inventory label is omitted; the native merchant and trades labels stay. The transaction panel and offer rows share compact, shadowed Tabler `arrow-right` and `x` glyphs of the same colors. The arrows and Xs in the transaction panel sit directly on its face, with no backing plate. The offer rows use a shadowed Tabler `minus` for the price strike-through. Trade selection, scrolling, prices, item tooltips, and the restock hint remain vanilla. `node tools/experience.cjs` generates both player and merchant XP art with the same rounded three-unit shape and 40-second current-XP color cycle. The native merchant displays it only when appropriate and supplies separate clip intervals for current and projected XP; the preview remains pale and static.

### Menu backdrops and separators

`node tools/menu-backdrops.cjs` generates the flat translucent menu, list, and tab-header surfaces. Out-of-world screens keep the native panorama and use a blue-gray menu tint at 25%, a darker list tint at 50%, and a light tab-header tint at 18%. In-world menus keep one uniform 25% backdrop. An in-world list skips its separate tint only when the shared backdrop covers the whole list in the same frame; otherwise it uses its own tint. Blur, layout, scissor, and scrollbars stay native.

Scrolling lists, tab gaps, and the direct footers in Create New World, Statistics, and Realms Configuration share the separator rules. Outside a world, the header and footer are square, one unit high, and use their original outer-edge alignment. In-world separators are rounded, two units high, and inset six units. Tab-gap segments end at the actual screen edge. The translucent palette takes its cues from CozyUI+ by Fogg05 (零雾〇五); its PNGs are not bundled.

### World loading

The SVGs under [`gui/screen/world_loading/`](../src/svg/assets/assets/cozyui_modern/svg/gui/screen/world_loading/) style the frame around the live chunk grid and the “Reading world data”, “Preparing Resources”, “Preparing for world creation”, and “Saving world” message boxes. The grid still draws Minecraft’s native two-unit cells at the original positions. The loading screen gives known chunk statuses a muted palette; untracked cells reveal the board underneath. Adjacent cells of the same color within each column share one draw rectangle. A one-chunk grid gets enough padding to retain the same rounded corners. The debug chunk overlay retains its native colors and rendering. The terrain progress bar has its own `world_loading/{track,fill}.svg` artwork. It matches the HUD experience bar’s three-unit face, one-unit insets, and rounded ends, but uses a static lavender fill. The loading screen keeps its native 200-unit width and clips the fill at Minecraft’s smoothed, rounded progress width. The bar only appears when the game reports progress. The message boxes keep their native bounds, focus and narration. This does not affect the panorama, portal backgrounds, or the Mojang Studios splash.

### Legacy HUD and information sprites

`node tools/hud-meters.cjs` generates the art for the current HUD and connection slots rather than rebuilding `icons.png` or `info_icon.png`. Vanilla selects the heart, armor, food, air, mount, and connection states. The same geometric pip is drawn with different tints for full, empty, half, and status-effect variants; the half mask keeps the original fill direction. Custom mod heart sprite IDs are not intercepted. The player list reuses the same health and connection visuals. The 20-unit Realms information badge uses only the shadowed Tabler `info-circle`, with no background; an unavailable connection uses Tabler `x`. The rounded crosshair and under-crosshair attack meter use Minecraft’s inversion blend. The filled and unfilled sections are clipped to disjoint intervals so no pixel is inverted twice. The hotbar attack meter uses a vertical capsule that fills upward without stretching. Minecraft still controls both attack-indicator options, readiness, the active side of the hotbar, and whether the crosshair is visible. `node tools/experience.cjs` also generates the mounted jump track, interval-clipped charge, and cooldown face.

## Reserved space for the rest of vanilla

Use one subdirectory per vanilla surface, with separate filenames for layers such as `background.svg`, `frame.svg`, `track.svg`, or `fill.svg`. Prefer the vanilla menu or sprite ID where it describes the surface; otherwise use the vanilla screen class name in `snake_case`, without the final `Screen`. Append a layout or state suffix only when it needs distinct artwork. The rule applies to any vanilla screen or HUD element, not only the examples below.

| Reserved path | Scope and examples |
| --- | --- |
| `gui/container/<menu>/<layer>.svg` | Other chest variants and inventory menus |
| `gui/screen/<screen>/<layer>.svg` | Title, pause, world selection and creation, multiplayer, server edit, settings, resource and data packs, accessibility, chat input, sign and book editors, advancements, stats, credits, death, loading, confirmation, and other screens |
| `gui/widget/<widget>/<layer>.svg` | Shared buttons, tabs, sliders, scrollbars, text fields, lists, and reusable frames |
| `gui/overlay/<overlay>/<layer>.svg` | GUI overlays such as item tooltips, recipe book, notifications, and screen-local popups |
| `hud/<element>/<layer>.svg` | Hotbar, experience, vehicle jump and locator bars, spectator HUD, status bars and effect backdrops, boss bars, scoreboard, chat, player list, subtitles, and other in-game overlays |

Reserved paths are for contributions, not active mappings. **Dropping in a file for a reserved slot does not replace a vanilla draw by itself.** For a new slot, include the intended screen or HUD element, size and alignment, and which vanilla draws should stay in front of or behind the art. That defines where the draw hook will go. Icons already baked into textures, including icons inside a larger GUI texture, stay textured.

If an artwork needs an SVG feature that the README doesn't list, flag it for review. Don't assume the SVG renderer accepts arbitrary exports from a drawing tool.

### Hotbar selection, offhand, and locator bar

`node tools/hud-slots.cjs` generates the hotbar’s transparent-center selection rim and both translucent offhand trays. All three visible frames are 20 × 20, matching one hotbar slot’s pitch and the main tray’s visible height. Their top and bottom edges align with the tray while retaining the native sprite canvases and item anchors. The selection rim animates a uniform color over 40 seconds directly in `selection.svg`; the dark edge remains static. Item placement, handedness, and attack-indicator behavior are unchanged. It also generates the locator track, both elevation arrows, the four distance markers, and the bowtie. Minecraft still controls the active contextual bar, waypoint tint and style, distance switching, placement, and elevation; custom waypoint sprites are not intercepted.

### Modified chat message badge

`chat_tags.png` was the old atlas for what is now `minecraft:icon/chat_modified`. CozyUI Modern draws a 9 × 9 SVG badge and Tabler’s `question-mark` (`U+EC9D`) at that sprite’s vanilla position. The chat scale, tag indicator strip, hitbox, tooltip, and hover-only visibility still come from Minecraft. Other tags are unchanged.

### Chat report checkmark

The report picker draws Tabler’s `check` (`U+EA5E`) in green with no background, centered in the native 9 × 8 slot. This replaces the `icon/checkmark` draw in the **Select Chat Messages** screen without changing which messages can be selected, how they are toggled, or how reports are built.

### Recipe-book toggle

`node tools/recipe-book-button.cjs` generates the two 20 × 19 faces. The ledge extends the artwork one unit below the vanilla 20 × 18 button. The active toggle draws only the green book pixels from the live vanilla sprite, at their original position over the CozyUI Modern face. The vanilla face pixels are not drawn, and Minecraft supplies the icon texture from its existing sprite atlas. The same art is used by furnaces, crafting tables, and the survival inventory. The hook matches only the recipe-book toggle sprites and size; it does not change the sidebar, screen layout, button hitbox, or recipe-book state.

### Recipe-book sidebar

Minecraft 26.1.2 still uses `textures/gui/recipe_book.png` for the 147 × 166 sidebar panel and its baked-in magnifier, and uses individual `recipe_book/*` sprites for the remaining controls. `node tools/recipe-book.cjs` generates the replacement SVGs under `gui/overlay/recipe_book/`: the dark panel, search well, category tabs, page arrows' faces, filter faces, recipe tiles, and grouped recipe popup. Search, page arrows, and the craftable filter use Tabler icons; categories, recipes, and ingredient previews retain Minecraft's item stacks. Available recipes use purple wells, missing-ingredient recipes use gray wells, and stacked wells distinguish groups. The popup frame changes size without stretching the corner radii.

The hooks preserve the vanilla edit box, focus and text placement, filter state, recipe selection, item previews, page controls, tooltips, and narrow-screen layout. The reference is CozyUI+ by Fogg05 (零雾〇五); no reference PNGs are packaged.

### Checkbox

`node tools/checkbox.cjs` generates three 17 × 17 rounded panels with equal margins on all sides and no bottom ledge. The checked state adds the Tabler `check` glyph (`U+EA5E`): green on the green selected panel and white on the focused purple panel. The same purple face is used for both focused states. The hook changes only the checkbox sprite draw, not Minecraft’s labels, focus rules, value changes, hitbox, tooltips, or narration.

### Accessibility-button example

[`gui/widget/accessibility/`](../src/svg/assets/assets/cozyui_modern/svg/gui/widget/accessibility/) contains two 20 × 20 SVG faces, `normal.svg` and `highlighted.svg`. The enabled icon-only button draws Tabler's `hand-stop` (`U+EC2E`) over the face with the `cozyui_modern:tabler_icons` font. It uses the shared 12-unit `LARGE` size, centered above the 2-unit ledge, with a text drop shadow like the CozyUI+ reference. The GUI pose sets the size because Modern UI doesn't use the TTF provider's size and shift settings. Disabled and labeled variants keep their vanilla button faces and use the same Tabler glyph. Minecraft still owns button placement, state, input, and narration; the font character is used only for drawing.

To regenerate the faces, run `node tools/accessibility.cjs` from the mod directory. To regenerate the checked-in TTF subset, download the pinned [`tabler-icons.ttf`](https://cdn.jsdelivr.net/npm/@tabler/icons-webfont@3.33.0/dist/fonts/tabler-icons.ttf), install `fonttools==4.63.0`, and run `python tools/icons/subset-tabler.py path/to/tabler-icons.ttf`. Add glyphs to the subset only when a UI element uses them. While batching font changes, regenerate the local TTF before previewing new glyphs. The normal Gradle build doesn't need Node, Python, or the full font. Keep the [Tabler attribution and MIT license](../NOTICE.md) with the glyph.

### Advancements tabs

Run `node tools/advancement-tabs.cjs` from the mod directory to regenerate the eight backgrounds without extra dependencies. Each side shares one SVG per state regardless of slot position. Both states extend four GUI units under the frame; the selected tab reaches two units farther outward without changing its hitbox. The bottom and side tabs have a two-unit ledge along their physical bottom edge. Minecraft keeps its tab placement, item icons, click targets, and tooltips.

Run `node tools/advancements-frame.cjs` to regenerate the 252 × 140 solid window panel. It covers the tab backgrounds on all four sides, keeping the corners and bottom ledge continuous. Minecraft draws the graph once, on top of the panel, clipped to `(9, 18)` through `(243, 131)`. The panel needs no transparent cutout. Titles and item icons remain at their vanilla positions.

Run `node tools/advancement-widgets.cjs` to regenerate the six item frames, the dark description card and the orange/cyan title bars. The task square, regular flat-top challenge octagon and regular flat-top goal hexagon are all 22 GUI units tall in the 26 × 26 slot, with rounded corners and one-GUI-unit border layers. The three card templates accept only 1–16 static rectangles inside their viewBox. Their left/right/top/bottom insets and corner radii stay in GUI units; only the lengths of the straight sides change to fit the layout Minecraft calculates. The two progress colors draw the same full-width layout clipped at Minecraft's split, so there are no rounded corners in the middle. Minecraft still owns item icons, text, graph connections, hitboxes, progress and tooltip placement.

### Advancement map tiles

Edit the five 48 × 48 SVGs in [`gui/screen/advancements/map/`](../src/svg/assets/assets/cozyui_modern/svg/gui/screen/advancements/map/). Keep the base opaque and the motifs low-contrast so graph lines and item badges stay legible. Each SVG repeats at its authored size, anchored to Minecraft’s integer scroll offsets, within the native 234 × 113 graph clip. Only the five original vanilla background texture identifiers are mapped; other identifiers still use Minecraft’s native texture draw. Custom tabs that explicitly reuse one of those five built-in textures inherit its CozyUI treatment.

### Book and hanging-sign editors

`node tools/editor-overlays.cjs` generates the warm page shared by the book reader, writable book editor, and signing screen. It replaces just the 192 × 192 draw of the old book texture. Titles, wrapping, page-turn controls, editing, and book interactions stay native. Lecterns use the same reader. The 12 hanging-sign editor variants share a rounded face and the native board and chain silhouette, with a distinct palette for each wood. The artwork uses the final 72 × 72 GUI-unit dimensions while leaving the text pose, selection, caret, IME, face selection, and save path untouched. Standing signs and unknown/modded hanging-sign wood textures keep their original draws.

### HUD and overlay backdrops

The same generator produces translucent backdrop templates for chat, scoreboard, player list, and subtitles. Minecraft still chooses each rectangle’s size, position, and alpha. Chat message lines meet without rounded seams, with a separate rounded input background. Tags, inline icons, scrollbar, and command suggestions are unchanged. The scoreboard uses distinct header and body colors. The player list keeps its header/footer layout, row gaps, player skins, scores, and ping marks. Subtitle rows preserve the shared width, direction arrows, timing, and fade. Zero configured alpha is respected wherever vanilla applies it; the native player-list sheet still has its fixed backing alpha even if the option-controlled row alpha is zero.

### Default widget buttons

`node tools/buttons.cjs` generates the three `widget/button*` replacements and the highlight layers under `gui/widget/button/`. Normal is gray, disabled is charcoal, and highlighted is lavender, with fixed corner radii, insets, and ledges at the widget’s native dimensions. A shared reload clock synchronizes the 1.65-second fill loop in `focus_rim.svg` with the `animateTransform type="translate"` loop in `focus_pointer.svg`. One rounded triangle is mirrored at the other end; both paths are cached and move without retessellation. Triangles are limited to default centered labels with space on both sides, and are omitted on icon buttons or when text would overlap them. Partially transparent buttons use a single rounded face so stacked bevels do not compound Minecraft’s fade alpha.

The `AbstractButton.extractDefaultSprite` hook uses Minecraft’s selected sprite, including focus and highlight overrides. It leaves labels, scrolling text, pressed actions, hitboxes, tooltips, narration, and separately drawn icons untouched. The animated focus effect takes its cues from CozyUI+ by Fogg05 (零雾〇五); no reference texture is bundled.

### Shared widget sprites

All 33 `sprites/widget/*` identifiers in Java Edition 26.1.2 are covered: three default button faces, four checkbox states, four slider states, and the 22 replacements below. `node tools/widgets.cjs` regenerates the SVGs under [`gui/widget/shared/`](../src/svg/assets/assets/cozyui_modern/svg/gui/widget/shared/). Only exact vanilla identifiers on the whole-sprite GUI draw path are replaced; custom sprites and atlas slices are untouched.

- Two Realms close states and six difficulty lock states use gray, violet, and charcoal faces, with shadowed Tabler `x`, `lock`, and `lock-open` glyphs. Four book-page states use Tabler `arrow-back-up` and `arrow-forward-up`, in brown or coral over the native page, with no backing.
- The scrollbar thumb, track, and text fields keep their native dimensions and use fixed-radius SVG edges. A separate light IME composition panel leaves vanilla’s black text, focused-clause underline, and caret readable. Text, selection, placement, candidate-window positioning, scrolling, and input are still handled by Minecraft.
- Four tabs keep their native labels and selected underline. Selected tabs leave the center open for Minecraft’s own background. The Realms slot frame draws only over the native border at 40, 60, or 80 units and retains Minecraft’s inactive tint and thumbnail shading. Neither frame paints over the native content opening.

CozyUI+ by Fogg05 (零雾〇五) is the visual reference, not a bundled asset source. The four page-arrow sprites and IME panel have no counterpart in the reference’s split widget directory. Its `realms_button` and `realms_button_highlighted` have no matching identifier in the target game.

### List actions, sliders, and Social Interactions

Run `node tools/menu-controls.cjs` to regenerate these faces. `resource_packs.png` and `server_selection.png` are legacy sheets; their current `transferable_list/*` and `server_list/*` arrow sprites share beveled SVG triangles. Horizontal controls use 16 × 22 faces and reorder controls use 12 × 13 faces, placed inside the native 32 × 32 icon overlays. Minecraft still draws the pack/server icon and chooses which commands to show or highlight. Connection indicators use their own native position, independent of the icon overlay.

The `widget/slider*` sprites use resizable tracks and 8-unit handles with fixed-radius edges. Values, motion, keyboard focus, input, label alignment, and alpha are still vanilla. `social_interactions/background` uses a dark resizable panel with a two-unit ledge, and the screen-local search icon uses the existing Tabler magnifier. The 20 × 20 report and chat-visibility controls use SVG faces with shadowed Tabler glyphs, including the disabled report face. Player rows, skins, search input, moderation logic, and status text are unchanged. The draft-report badge uses the shared icon described below. CozyUI+ by Fogg05 (零雾〇五) was the visual reference; none of its PNGs are bundled.

### Dialog warning button

`node tools/menu-controls.cjs` regenerates all three `sprites/dialog/warning_button*` replacements. The 20 × 20 faces are gray, purple on hover or keyboard focus, and dark when disabled. They use a shadowed Tabler `alert-triangle` with a muted gold tint when disabled. Minecraft still owns the warning tooltip, narration, and the confirmation screen’s Back and Disconnect actions. The rest of the dialog is unchanged. CozyUI+ by Fogg05 (零雾〇五) was the visual reference; its PNGs are not bundled.

### World Selection and Statistics

`node tools/world-stats.cjs` regenerates the artwork for all eight `sprites/world_list/*` states and the `statistics/header` face. Normal play triangles have a short horizontal slide authored in SVG; hovered triangles are stationary with a pale rim. Marked play triangles sit six GUI units to the right of their ordinary counterparts, clear of the separate neutral, coral error, or gold warning mark. The plays and marks stay inside their native 32 × 32 thumbnail. Minecraft still draws the thumbnail and dimmer, decides which layers to show, and handles cursor changes, tooltips, backup prompts, and opening worlds. The four play states and the warning palette take their cues from CozyUI+ by Fogg05 (零雾〇五), whose PNGs are not bundled.

All nine `sprites/statistics/*` identifiers are styled. The six 18 × 18 item columns use shadowed Tabler glyphs: `pick` (mined), `hammer-off` (broken), `hammer` (crafted), `hand-click` (used), and `arrow-up-to-arc`/`arrow-down-to-arc` (picked up/dropped). The adjacent sort chevrons do not add a backing; the active sort column, ascending/descending state, return to unsorted order, tooltips, header hitboxes, counters, and table item rendering stay native. Header hover/focus keeps using `container/slot` with its existing shared artwork. The reference has no split `statistics/*` sprites.

### Toast artwork

All 12 `sprites/toast/*` paths are styled. Advancement and now-playing panels stay dark, recipe and tutorial panels stay light for the native dark text, and system toasts use a violet face with a gold warning mark. `node tools/toasts.cjs` generates the SVG panels and the connected tutorial key cluster with rounded arrowheads, mouse, right-click mouse, and planks. The tree, green recipe book, and social tutorial icons use Tabler glyphs. Recipe and advancement item stacks and the now-playing note's native tint are retained.

Resizable toast panels use fixed-radius insets. Minecraft still controls text wrapping, the tutorial progress bar, item cycling, the toast queue, sounds, slide-in/out, and timing. CozyUI+ by Fogg05 (零雾〇五) was the visual reference for the five panels; its PNGs are linked, not bundled.

### Spectator menu icons

All five `sprites/spectator/*` paths use ink-centered Tabler glyphs in the native 16 × 16 slots: a slashed circle to close, chevrons for paging, and blue `user` and lavender `users` for the teleport categories. The shared draw hook preserves Minecraft's brightness tint for disabled actions and the menu's fade alpha. The spectator tray and selection share the regular hotbar and its 20 × 20 transparent-center selection rim. Both take Minecraft’s native fade alpha and vertical slide; shortcut hints, player heads, team colors, and navigation are unchanged.

### Multiplayer server list

All 18 `sprites/server_list/*` paths are styled: six join/reorder states, five ping levels, five pending frames, and two error states. The 10 × 8 connection bars use the SVGs generated by `node tools/hud-meters.cjs`. `incompatible` and `unreachable` share a coral Tabler X, as in the CozyUI+ reference; Minecraft still gives them distinct text and tooltips. The client still selects ping thresholds and animation frames and handles all joining and reordering.

### Shared `sprites/icon/*` artwork

The shared icon draw hook matches complete vanilla GUI sprites at their native dimensions. Language and music controls use Tabler `language` and `music`; the now-playing toast retains Minecraft’s animated note tint. Report drafts use `mail-down`, invites use `mail`, news uses `news`, and unseen notifications use `alert-circle`. Realms website and trailer links use `external-link` and `device-tv-old` with distinct normal and highlighted colors. New Realm uses a shadowed Tabler `world` with SVG sparkles, and the trial marker uses an SVG diamond with a one-second color pulse. Realms service-quality indicators reuse the styled player-list pings. Existing accessibility, chat, search, checkmark, and info replacements are retained. No invitations, links, reports, or Realms services are changed.

`node tools/shared-icons.cjs` generates `gui/icon/{new_realm_accents,trial}.svg`, at 40 × 20 and 8 × 8 respectively. The diamond’s fill animation is authored directly in `trial.svg`. CozyUI+ by Fogg05 (零雾〇五) was the visual reference; its PNGs are not bundled.

### Realms notification counters

All six `sprites/notification/*` paths use the same red dot in the native 8 × 8 badge area, with no number or ellipsis. Minecraft still decides when the indicator is shown, including hiding it for zero counts and disabled buttons. The original position, controls, and Realms services are unchanged.

`node tools/shared-icons.cjs` generates `gui/icon/notification_dot.svg`. CozyUI+ by Fogg05 (零雾〇五) was the visual reference; its PNGs are not bundled.

### Pending invites, Realms players, and popup backgrounds

- `sprites/pending_invite/*` (four paths) use shadowed Tabler check and X marks in the original 18 × 18 icon bounds, with lighter colors for hover and keyboard focus. Button backgrounds and labels are still native.
- `sprites/player_list/*` (three paths) use a muted crown for members, a gold crown for current operators, and a coral X for removal, all in the original 8 × 7 sprite bounds.
- `sprites/popup/background` is shared by Minecraft's generic `PopupScreen` and the Realms Add Realm popup. `node tools/menu-controls.cjs` generates the rounded `gui/overlay/popup/background.svg` template. It keeps the same insets and corner radii at each native layout size. Background dimming, text, imagery, and controls are unchanged.
- CozyUI+ by Fogg05 (零雾〇五) is the visual reference. Its `sprites/pause_menu/bug.png` is reference-only: 26.1.2 uses a text-only Report Bugs button in the Feedback screen. No reference PNG is bundled.

### Realms status lights

The four `sprites/realm_status/*` paths retain the native 10 × 28 placement and tooltip target. The shared three-lamp design uses red at the top for a closed Realm, green at the bottom for an open Realm, and an amber center lamp for an owned Realm nearing expiration. Only that amber fill animates, on a one-second loop. Expired Realms show three unlit lamps. Minecraft still selects the state and supplies the tooltip.

`node tools/realm-status.cjs` generates `gui/screen/realms/status/*.svg`. The reference is CozyUI+ by Fogg05 (零雾〇五); no reference PNG is bundled.

### Friends List (not in 26.1.2)

The CozyUI+ reference includes 16 `sprites/friends/*` PNGs, but Minecraft 26.1.2 has neither these sprites nor the Friends List UI. Java Edition introduced the [Friends List in 26.2](https://www.minecraft.net/en-us/article/minecraft-java-edition-26-2); its [visibility controls arrived in 26.4](https://www.minecraft.net/en-us/article/minecraft-java-edition-26-4). Leave this group reference-only until the pack targets a version that draws it. These are not the 26.1.2 Social Interactions sprites, which are covered separately.

### Shared slot sprites

`node tools/menu-controls.cjs` generates the 18 × 18 replacement for `container/slot`. It styles the wells behind Stats and flat-world setup icons and any mount equipment wells still drawn through the shared sprite. The container hover uses one 20 × 20 face behind the item in place of `container/slot_highlight_back`; `container/slot_highlight_front` is skipped so the item itself is not tinted. Minecraft retains hover eligibility, item rendering, and input. The shared art does not touch the item silhouettes under `container/slot/*` or the separate bundle tooltip.

### Bundle tooltips and empty-slot hints

The default `sprites/tooltip/background` and `frame` are intentionally not replaced. With the pack’s enhanced rounded tooltips enabled, Modern UI draws the outer frame. Leaving these sprites alone preserves Minecraft’s fallback for clients using vanilla tooltip rendering.

`node tools/container-sprites.cjs` regenerates the bundle tooltip faces and Cartography preview frames. The bundle tooltip draws a 96 × 13 track with a one-unit rim on all four sides. The fill spans the entire 11-unit interior height and uses Minecraft’s fullness width (0–94) without a screen-space clip. At full capacity the warm fill covers the entire interior. Its selected slot uses a purple well. Both wells have a uniform rim, with no ledge or foreground overlay. Each piece of bundle art has one unit of transparent padding for its antialias fringe. The outside frame of the tooltip remains under Modern UI’s control. Minecraft still owns the item grid, stacking counts, overflow and selected-item labels, scroll selection, and tooltip placement. Empty-slot item silhouettes (`container/slot/*`) remain vanilla across workstations and inventories so they continue to match their items.
