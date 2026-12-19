# CozyUI Modern

A client-side GUI and HUD mod for Minecraft 26.1.2 on NeoForge. Install [Modern UI](https://modrinth.com/mod/modern-ui) 3.13.0.5 and this mod on the client. No resource pack or server installation is needed.

## SVG artwork

CozyUI Modern keeps its SVG artwork under `assets/cozyui_modern/svg/`. Their paths and viewBox sizes are listed in the [vanilla artwork guide](docs/VANILLA_ART.md), which also reserves space for the rest of Minecraft's GUI and HUD. The rest is left for artists; reserved paths don't change rendering until they have a draw hook.

Resource packs can replace the demo files at the same paths; F3+T reloads them. The top-priority file is authoritative. When artwork is missing, invalid, or cannot be prepared, CozyUI Modern generally draws diagnostic text instead of that element, without trying a lower-priority SVG. Xaero’s minimap frame instead falls back to its native texture. The log includes the resource path on parse or preparation errors.

The artwork covers selected vanilla menus, container panels, and HUD elements, including the hotbar, offhand trays, XP and locator bars, and status meters. Ender chests and barrels use the styled three-row chest layout. Minecraft still controls layout, state, input, and tooltips, and draws item and status-effect icons.

For bundled art, follow the [SVG authoring and regeneration workflow](docs/VANILLA_ART.md#authoring-and-regenerating-svg-art). The panel and slot previews run directly in a browser. The Node.js generators are optional authoring tools, not Gradle or runtime dependencies.

[Pack-mod artwork](docs/PACK_MOD_ART.md) covers selected draw slots in the GTOCEuM builds of AppleSkin, Overflowing Bars, Jade, JEI, Xaero’s Minimap, and Xaero’s World Map. None of these mods is required.

### Authoring subset

- One `<svg xmlns="http://www.w3.org/2000/svg" viewBox="minX minY width height">` root. The `viewBox` origin maps to the destination's top-left at one SVG unit per GUI unit. Its width and height define the artboard in editors; the in-game destination determines clipping and never scales or centers the art. Nested `<g>` elements support inherited presentation attributes and `transform="translate(x [y])"` on groups and shapes.
- `<rect>` (`x`, `y`, `width`, `height`, optional equal `rx`/`ry` that fit both axes), `<circle>` (`cx`, `cy`, `r`), `<ellipse>` (`cx`, `cy`, `rx`, `ry`), and `<line>` (`x1`, `y1`, `x2`, `y2`). Lines use butt caps and support `stroke` and `stroke-width`. Other shapes accept solid `fill` (`#RRGGBB` or `none`) and no visible stroke.
- Filled shapes support `fill-opacity` from `0` (transparent) to `1` (opaque), inherited from the nearest `<g>` or `<svg>` if not set on the shape. Overlapping fills blend separately; group `opacity` and `stroke-opacity` are not supported.
- For fill animation, use `<animate attributeName="fill" values="#RRGGBB;…" dur="40s" calcMode="linear" repeatCount="indefinite"/>` per SVG. Put it inside a visible filled shape (like the [XP fill](src/svg/assets/assets/cozyui_modern/svg/hud/experience/fill.svg)) or before the visible shapes in a `<g>` that declares a solid fill (like the [hotbar selection](src/svg/assets/assets/cozyui_modern/svg/hud/hotbar/selection.svg)). Descendants of an animated group must inherit its fill; lines and explicit fill overrides are not supported inside that group. Fill opacity and static sibling layers are unchanged. Use 2–32 hex colors, a duration in seconds (0.001–3600), and repeat the first color at the end for a seamless loop. `calcMode` defaults to `linear`.
- For movement, put `<animateTransform attributeName="transform" type="translate" values="0 0;17 0;0 0" dur="1.65s" calcMode="linear" repeatCount="indefinite"/>` before the shapes in a `<g>` with no transform of its own. Use 2–32 evenly spaced `x y` offsets in SVG units (`y` defaults to zero). The group keeps its own colors and moves inside a fixed viewport; other groups stay still. An SVG may have one fill or translation animation, not both. Rotation, scale, custom key times, and other animation attributes are unsupported.
- `<path d="…">`: one simple closed contour; absolute `M`, `L`, `H`, `V`, `Q` and `Z` (or `z`). No holes, self-intersections, multiple contours or path strokes. Coordinates are unitless. CSS, gradients, text, images, external references and other SVG features are intentionally unsupported.
- In `src/svg/assets/`, the Gradle preprocessor also accepts filled `<polygon>` and `<polyline>` with `points`. It converts them to closed paths, promotes simple axis-aligned four-edge paths to `rect`, and promotes exact circles written as two absolute `A` semicircles to `circle`. Pack overrides use the **normalized** subset above, not these authoring conveniences.

`preprocessSvg` validates sources, preserves source comments, and writes normalized SVGs under `build/generated/cozyuiSvg/` before packaging. The same JDK StAX parser validates assets and runtime overrides, with DTDs and external entities disabled. Add a feature only when an asset needs it.

### Rendering and caching

Reloads resolve translation and inherited styles into flat draw commands, and publish a new resource snapshot. `SvgPicture.prepare(width, height, guiScale)` caches geometry by layout size and GUI scale. Prepare once when layout changes; keep the prepared object for repeated drawing and reacquire it after resource reload. The fixed HUD assets are warmed on reload and switch prepared geometry only when GUI scale changes. Position, tint and clipping are draw parameters, so XP progress and hover do not retessellate. An animated fill samples its color from elapsed real time since resource load; it does not change the clip width or rebuild geometry.

When a Modern UI `Canvas` is available, prepared SVGs use analytic Canvas primitives (ellipses are scaled circles) and `drawMesh` for paths. Curves are flattened at device-pixel tolerance; the triangles have an approximately one-device-pixel alpha fringe. Modern UI's Minecraft bridge does not expose a `Canvas` inside vanilla GUI extraction. There, the same SVG uses analytic shader quads and cached path triangles, batched in one `GuiElementRenderState` per picture through `MuiModApi`. This preserves Minecraft's sprite order and scissor without rasterizing vectors into an intermediate texture.

## Build and check

Use JDK 25 and run `./gradlew build` or `./gradlew.bat build`. The JAR is under `build/libs/`; Modern UI stays a separate runtime dependency. `testSvg` runs the headless parser, normalization and mesh checks. In a client, open a single and double chest, hover a slot with an item, and check the hotbar with an offhand item and partially filled XP bar. Change GUI scale and reload a resource pack with an obvious SVG color change. Try an invalid override too: the affected element should show an error rather than silently displaying the bundled demo.

## Credits and license

**In memory of Fogg05 (零雾〇五), creator of [CozyUI+](https://github.com/Fogg05/CozyUI-Plus).** His work inspired the look of CozyUI Modern. We mourn his passing and are grateful for what he shared with the Minecraft community. Rest in peace, Fogg05.

CozyUI Modern is an independent project and contains no CozyUI+ textures or fonts. Its code and original SVGs are licensed under [GPL-3.0-only](LICENSE). The Gradle wrapper retains its upstream license.

The 20 × 20 icon-only accessibility button pairs an SVG face with the MIT-licensed `hand-stop` glyph from [Tabler Icons Webfont 3.33.0](https://www.npmjs.com/package/@tabler/icons-webfont/v/3.33.0). The modified chat message badge uses Tabler’s `question-mark` glyph. The JAR includes a small TTF subset, not the full icon font. See [NOTICE.md](NOTICE.md) and the [Tabler webfont MIT license](src/main/resources/META-INF/licenses/tabler-icons-webfont-3.33.0.txt).
