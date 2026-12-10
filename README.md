# Trapping Utils

A client-side Fabric mod that shows HUD counters for trap entities and provides commands for spawning test entities.

## Features

- Counts nearby minecarts (TNT, hopper, chest, furnace and empty), snow golems and armor stands.
- Counts arrows and wind charges, with an optional arrow despawn timer.
- Optional powered-rail state indicator.
- HUD anchor selectable from six positions.
- In-game calculator.
- Optional fix for the oversized wind charge pick radius.
- Settings screen, also available through Mod Menu.

Keybinds are unbound by default. Set them in the vanilla controls menu.

## Commands

All commands require creative mode.

- `/tu tntcart <count>`
- `/tu snowgolem <count>`
- `/tu arrow line [count]`
- `/tu arrow point [randomness]`
- `/tu arrowlinespread [value]`
- `/tu snowgolem [value]`

## Requirements

- Minecraft 26.3
- Fabric Loader 0.20.1 or newer
- Fabric API
- Fabric Language Kotlin
- Java 25

Mod Menu is optional and only enables the settings screen integration.

## Build

```
./gradlew build
```

## License

Licensed under CC BY-NC-SA 4.0. See [LICENSE](LICENSE).

The mod may be included in non-commercial modpacks and used in monetized videos or streams with credit. Selling the mod, its source, or its assets is not permitted.
