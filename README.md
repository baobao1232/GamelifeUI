# GamelifeUI 0.2.0
Paper 1.21.8 / Java 21. No GameUI or RPG dependency. Build: mvn clean package.
Declarative screen API: Screen, Element, ScreenLoader, openScreen(owner,player,screen,callback).
Existing open/Choice API retained for RPGSkillMG.
Commands: /glui test, /glui open demo, /glui preview demo, /glui reload, /glui close.
Edit screens/demo.yml. Preview writes previews/demo.png on server. Assets in dialog-engine.
Preview supports pixel bounds, layer, image, text alignment, panels, text buttons, progress and simulated hover via ScreenPreview.render. Native in-game adapter renders text/choices only (native positions/hover); no shader or arbitrary screen-space hitboxes, no flicker-free update. Experimental legacy canvas remains opt-in. The offline renderer is not a Minecraft renderer. No Maven/client test performed.
