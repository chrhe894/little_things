# little_things

A collection of small Minecraft Java Edition mods for Fabric. Each mod is an independent Gradle subproject with its own mod ID, version and jar, so players can install only the ones they want.

All code is written and maintained with AI assistance. The product owner approves requirements and design decisions.

## Mods

| Folder | Mod | Side | Status |
|---|---|---|---|
| [`nordicberries/`](nordicberries/README.md) | Nordic Berries: blueberries, lingonberries, dyes, soups, world generation | Server and client | Feature complete, tested |
| [`quietpets/`](quietpets/README.md) | Quiet Pets: locally mute noisy tamed cats and wolves | Client only | Feature complete, multiplayer test deferred |
| [`potionbag/`](potionbag/README.md) | Potion Bag: leather bag with 16 potion slots, quick drink and quick throw | Server and client | Feature complete, being verified while playing (multiplayer test deferred) |

## Planned mods

These are not started. Each has a specification in [`ideas/`](ideas/).

| Idea | Side | Status |
|---|---|---|
| [Danger Indicator](ideas/danger_indicator.md): a bar under the boss bars that shows how dangerous the situation is, lowered by gear, light and preparation | Client only | Specified, ready for a first build (milestones 0 and 1) |
| [Standing Mirror](ideas/standing_mirror.md): a photo-booth style mirror that shows your reflection within 4 blocks, with blue lips after blueberries | Server and client | Specified, starts with a time-boxed rendering experiment |
| [Collection Albums](ideas/collection_albums.md): albums with cards for the mobs killed, food eaten and animals bred | Client, or server and client | Idea with research notes, scope not decided |
| Chest Sorting and other rough ideas, see [ideas.md](ideas/ideas.md) | | Rough ideas |

## Documentation convention

Each mod folder contains:

| File | Purpose |
|---|---|
| `README.md` | What the mod does, the approved requirements, and a "Suggestions and ideas" section |
| `CURRENT.md` | The milestone being worked on, its status, decisions made, and how to test it |
| `BACKLOG.md` | Planned and proposed work that is not started yet |

## Toolchain

Versions are pinned in [`gradle.properties`](gradle.properties). Do not upgrade them without approval.

| Component | Version |
|---|---|
| Minecraft | 26.4.1 |
| Java | 25 |
| Fabric Loader | 0.20.1 |
| Fabric API | 0.170.1+26.4.1 |
| Fabric Loom | 1.20.2 |
| Gradle | 9.9.4 (wrapper) |

Minecraft 26.x is unobfuscated, so there are no mappings. The Loom plugin ID is `net.fabricmc.fabric-loom`.

## Common tasks

Run from the repository root.

| Task | Command |
|---|---|
| Build all mods | `./gradlew build` |
| Start the dev client | `./run.sh` (Nordic Berries), `./run.sh quietpets` or `./run.sh potionbag` |
| Start the dev client in the survival test world | add `--dev`, for example `./run.sh potionbag --dev` |
| Regenerate placeholder textures | `node tools/generate_textures.js` |
| Regenerate placeholder mod icons | `node tools/generate_icons.js` |
| Regenerate the Potion Bag screen texture | `node tools/generate_gui.js` |

`run.sh` opens the world `test_world` directly if it exists in `<mod>/run/saves/`. With `--dev` it opens `surv_test_world` instead. Create `test_world` in creative mode and `surv_test_world` in survival mode once, by hand, and they open automatically from then on. If the world does not exist, the game starts at the title screen. The dev client uses an offline test account named `DevPlayer`, not a real Minecraft account. The fixed name keeps your player ID, and so your pets, the same between runs.

Built jars are in `<mod>/build/libs/`.

## Logs

Informational messages from the mods use the debug level. In the dev client they are written to `<mod>/run/logs/debug.log`, while the console and `latest.log` show info and above. Warnings and errors are shown normally.

## Layout

```
little_things/
  build.gradle, settings.gradle, gradle.properties   shared build configuration
  gradlew, gradlew.bat, gradle/                      Gradle wrapper
  run.sh                                             starts the dev client
  tools/                                             helper scripts
  ideas/                                             rough ideas for future mods
  nordicberries/                                     mod
  quietpets/                                         mod
  potionbag/                                         mod
```

A mod is added to the build by listing it in `settings.gradle` with `include '<folder>'`.

## Licence

MIT. See [`LICENSE`](LICENSE).
