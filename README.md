# GamelifeUI 0.3.0
Paper 1.21.8 / Java 21, no GameUI dependency.
Build: mvn clean package. Install target/GamelifeUI-0.3.0.jar.
## In-game declarative screen
Startup and /glui reload compile screens/*.yml into dialog-engine/gamelifeui-screens.zip. Copy the new ZIP to the test client's resourcepacks and enable it. Disable previous shader test and legacy button packs. Run /glui open demo. This command now sends the compiled screen glyphs instead of translating YAML into vanilla ActionButtons. ESC closes the screen.
Static screens use a rasterized canvas with 9px bitmap cells and per-cell native text click events. It is an experimental font-backed renderer, not a working GameUI shader port. The actual client must verify glyph advances, row heights, click regions, GUI-scale clipping and texture reload. Hover is a tooltip only; per-element hover highlights and warning icon removal are not implemented. Text and artwork are static until recompilation and resource reload. The old open API for dynamic RPG dialogues remains native. No Maven or Minecraft client test was run.
