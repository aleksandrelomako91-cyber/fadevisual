FADEVISUAL  -  Fabric mod for Minecraft 1.21.11
=================================================
Modules:  Fullbright | Target HUD | Target ESP | FPS Boost | Builder | Armor HUD | Potion timers | Keystrokes | China hat | Jump circles | Hit particles | Trail | Hands | Рядом | Pet | Kill effect | Fog | FPS Plus
Menu:     Right Shift (in a world). Cards = modules; LMB header = on/off, RMB header = fold, sliders, dropdowns, mouse wheel scrolls.
Config:   .minecraft/config/fadevisual.json

BUILD
  1) Java 21 + Gradle (or generate a fresh project at https://fabricmc.net/develop/template
     for 1.21.11, choose "Mojang mappings", then copy this project's src/ folder into it).
  2) In the project folder:   gradlew build      (or: gradle build)
  3) Result:  build/libs/fadevisual-1.0.0.jar

INSTALL (Legacy Launcher)
  - install Fabric Loader for 1.21.11 and launch that version once
  - put into .minecraft/mods :  fadevisual-1.0.0.jar  +  fabric-api-0.141.7+1.21.11.jar

NOTES
  - Target ESP is drawn in first person only (camera is projected onto the HUD).
  - Do not use cheats on servers where they are not allowed.
