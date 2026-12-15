# GamelifeUI 0.4.0
Paper 1.21.8 / Java 21, no GameUI dependency.
Build: mvn clean package. Install target/GamelifeUI-0.4.0.jar.
## In-game declarative screen
Startup and /glui reload compile screens/*.yml into dialog-engine/GamelifeUI.zip. Copy the new ZIP to the test client's resourcepacks and enable it. Disable previous shader test and legacy button packs. Run /glui open demo. This command now sends the compiled screen glyphs instead of translating YAML into vanilla ActionButtons. ESC closes the screen.
Static screens use a rasterized canvas with 9px bitmap cells and per-cell native text click events. It is an experimental font-backed renderer, not a working GameUI shader port. The actual client must verify glyph advances, row heights, click regions, GUI-scale clipping and texture reload. Hover tooltips are disabled to avoid covering the button text. The demo closes on successful action instead of leaving a focused text widget. The vanilla warning button and focus outline remain intact while a screen is open; per-element hover highlights are not implemented. Text and artwork are static until recompilation and resource reload. The old open API for dynamic RPG dialogues remains native. No Maven or Minecraft client test was run.

## Resource pack filename
Only one generated ZIP: `plugins/GamelifeUI/dialog-engine/GamelifeUI.zip`. All active screen and bitmap assets are bundled together; each startup/reload replaces that file. Old generated ZIPs are cleaned up after successful compilation. The failed shader experiment is no longer generated or exposed by command. PNG assets are preserved. On the client, replace the same ZIP and reload resources; remove older differently named packs once.

## Menu manager 0.4.0
Commands: /glui create ID [blank|dialog|grid|list|profile], list, edit ID, set ID ELEMENT FIELD VALUE, add ID ELEMENT TYPE, remove ID ELEMENT, duplicate ID OLD NEW, bind ID ELEMENT TYPE [VALUE], clone OLD NEW, rename OLD NEW, delete ID confirm, publish, open ID. All commands require gamelifeui.admin. Editor is command-based in-game, not a graphical drag/drop editor. Example: /glui create shop grid; /glui create quest dialog; /glui bind shop slot1 OPEN_MENU quest; /glui bind quest talk BACK; /glui publish. Replace GamelifeUI.zip and reload client resources, then /glui open shop. Action types OPEN_MENU BACK CLOSE MESSAGE PLAYER_COMMAND CONSOLE_COMMAND API_EVENT. Console actions disabled by default and admin-only; API_EVENT fires MenuActionEvent. Rename does not rewrite other menu links. Static visual changes still require pack reload. No runtime/build verification in this environment.

## 1.0 roadmap implementation — preview, not final release
- Nested equal-cell ROW/COLUMN/GRID/CONTAINER layouts: /glui open flow-demo after pack reload. Layout files use layout instead of elements; existing command editor edits absolute elements only.
- Dynamic mode: /glui dynamic profile, with native buttons and runtime placeholders. No pack reload for this mode. It is explicitly separate from the canvas; no dynamic arbitrary XY rendering.
- Offline Studio: open plugins/GamelifeUI/studio/index.html locally; drag elements, edit fields, export YAML to screens and publish. JSON project import/export; no direct server write, no PNG image preview.
- Still missing: shader focus fix, direct canvas hover, inputs/slider/dropdown/switch, inventory slots/binding and dynamic custom-position renderer. Warning control is preserved. No build or client verification. No third-party code copied.

## Canvas runtime labels
Text elements containing placeholders are now baked without their text, and rendered with reusable fixed-width glyphs on the original canvas when opened. /glui open live-profile demonstrates player, level and health; REFRESH redraws without publishing. Initial pack update is required. Coordinates are snapped inward to 9px cells; Latin/Vietnamese glyph range, no dynamic arbitrary assets, no live hover. Client validation is required for glyph alignment and advance. The /glui dynamic command has been removed; legacy Java APIs remain for compatibility. No build/client verification performed.

## Studio 2
Open plugins/GamelifeUI/studio/index.html in desktop Edge or Chrome. Multi-page projects, drag/resize, layer order, grid snap, zoom, undo/redo, PNG import, actions and interactive browser preview. Christmas template includes three linked pages with selected tab appearance and example progress bars; rewards use API_EVENT, not actual reward logic. Choose the local plugins/GamelifeUI folder to save YAML and imported PNG assets directly through the browser File System Access API. Existing same-name files are overwritten only after confirmation. This is not a remote server connection. Save project JSON separately. Run /glui publish and replace GamelifeUI.zip after visual changes. Browser hover is preview-only. Studio HTML is refreshed on startup; menu/project files are not replaced.

### Studio template library
Search and preview 12 template families: Christmas, Profile, Shop, Quests, Inventory, Skills, Crafting, Leaderboard, Guild, Battle Pass, Teleport, Settings. Templates create editable canvas pages, with existing actions and automatic internal link remapping on duplicate import. Save directly to the plugin folder as before. Item names, currency, stats, progress and settings are illustrative unless backed by existing placeholders or external plugin API_EVENT handlers. No native renderer added.

## Canvas navigation performance
Published menu definitions are cached, contiguous glyph cells with identical action IDs are sent in compact component runs, and clicks already on the primary thread dispatch immediately. No pack rebuild or new pack format is needed for this update. YAML changes require /glui publish before opening. Set debug-click-timing: true in config.yml and reload to log server queue and handler duration in milliseconds. This does not measure client rendering/network delay. Canvas hover remains unsupported; no native button fallback was added. No Minecraft client test or Maven build performed.

### Hover authoring (Studio only)
Elements now support NONE, BORDER, BACKGROUND, SCALE, GLOW, TEXT, LIFT with color, strength (1–5), duration (0–1000 ms). Preview and test button use browser pointer events. JSON and YAML preserve hover settings. Minecraft canvas still does not render these states; no tooltip or native widgets were introduced. Browser/client testing remains outstanding.
