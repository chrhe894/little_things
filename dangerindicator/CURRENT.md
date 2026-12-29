# Danger Indicator: current work

## Focus

Milestones 0 to 6 are built. 0 and 1 (the skeleton and the bar) are tested. 2 to 6 (scoring engine, falling, light, mob perimeter, special mobs) are in play-testing. The bar follows the engine; `/dangerindicator set` holds a test value, `/dangerindicator explain` shows the factors, and the play log is written to latest.log.

## Status

| # | Milestone | Status |
|---|---|---|
| 0 | Skeleton: client-only subproject, launches | Done, tested |
| 1 | The bar: under the boss bars, length and color, test command, key to hide it, no number and no text | Done, tested |
| 2 | The engine: background, hazards and protection, health and hunger, readiness | Built, unit tested |
| 3 | Falling, and reading the game into the engine | Built, not tested in game |
| 4 | Light and darkness | Built, not tested in game |
| 5 | Mob perimeter | Built, not tested in game |
| 6 | Special mobs | Built, not tested in game |
| 7 | The Nether kit | Not started |
| 8 | Home and the hardcore profile | Not started |
| 9 | Sound awareness | Not started |
| 10 | Death recap in chat | Not started |
| 11 | Closed base | Not started |
| 12 | Settings, tuning and translations | Not started |

## Decisions

All decisions about the scoring are in the specification, [`../ideas/danger_indicator.md`](../ideas/danger_indicator.md). For the bar itself:

1. Package `io.github.chrhe894.dangerindicator`, mod ID `dangerindicator`, client-only, MIT licence.
2. The bar is 182 pixels wide and 5 high like a boss bar, drawn with plain rectangles (no number, no text), a black border, a dark empty part and a colored filled part. The fill length and the color both follow the danger.
3. Colors blend smoothly between green (1), yellow (35), orange (62) and red (90). From 90 up the bar pulses.
4. The displayed value follows the target: **up in half a second, down in one second**.
5. The bar is attached after the vanilla boss bar HUD element. Its position repeats the vanilla rule for boss bars (first bar at y 12, 19 pixels per bar, stop at one third of the screen height), and the number of boss bars is read with a small accessor mixin.
6. The default key to show or hide the bar is **J**, and it can be rebound under Controls, "Danger Indicator". Nothing else uses J in vanilla.
7. Until the scoring exists, the danger is set by the test command.

## How to test Milestones 0 and 1

Start with `./run.sh dangerindicator` (or with `--dev` for the survival world) in any world.

1. The game starts, and "Danger Indicator" is in the mod list. The log (`dangerindicator/run/logs/debug.log`) says "Danger Indicator loaded".
2. A thin green bar is under where a boss bar would be, centered at the top. It is almost empty, because the danger is the lowest value.
3. Run `/dangerindicator set 50`. The bar grows to about half in about half a second, and its color goes to orange.
4. `/dangerindicator set 100`: the bar fills, turns red and pulses.
5. `/dangerindicator set 10`: the bar shrinks over about one second and turns green again. Going down is visibly slower than going up.
6. `/dangerindicator clear` returns to the safest value. `/dangerindicator hide` and `/dangerindicator show` hide and show the bar.
   `/dangerindicator info` prints the number of boss bars, the bar position and the GUI height (with one boss bar: 1, 31).
7. Press **J**: the bar hides. Press J again: it shows. Check under Options, Controls that "Show or hide the danger bar" is listed under "Danger Indicator", and rebind it.
8. **Boss bars:** a boss bar needs a name when it is created, and it only shows after it is given to a player. The full commands are:

   ```
   /bossbar add test "Test boss"
   /bossbar set minecraft:test players @s
   ```

   The danger bar moves one step down. You can also change the bar: `/bossbar set minecraft:test color red`, `/bossbar set minecraft:test max 100` and `/bossbar set minecraft:test value 60`. Add a second one the same way (`/bossbar add test2 "Second"` and `/bossbar set minecraft:test2 players @s`): the danger bar moves down again. Remove them with `/bossbar remove minecraft:test` and `/bossbar remove minecraft:test2`: the danger bar moves back up. If the quoted name is rejected, use `{"text":"Test boss"}` instead. `/bossbar list` shows the bars that exist.
9. Press F1 to hide the HUD: the bar disappears with it. Open the chat or the inventory: the bar must not draw over them in a wrong way.
10. Try a small window and a large one: the bar stays centered. Check the log for errors.

## The engine (Milestone 2)
Plain classes in `src/main/java/.../engine`, with no Minecraft types: `WorldSnapshot` (the input), `DangerEngine` (the calculation), `GearScore`, `Material`, `Place`, `Protection`, `Vulnerability`, `Tuning` (all numbers) and `DangerResult` (the danger and the factors, for the death recap). It follows the formulas in the specification. Included: background by place (lowered by the armor score), dark cave, drowning, lava, void, health and hunger (multiplier and floors), and the "not ready" risks for weapon, bow with 16 arrows and shield.
Choices made while building it, to check while playing:
- The background is multiplied by `1 - armor protection`, so full netherite with Protection IV gives 1 in every place. Thunder adds 5 on the surface.
- Protection from several sources is combined and capped at 0.9. The dark cave uses armor, weapon (half), bow (0.15) and shield (0.1).
- Of Protection, Blast, Fire and Projectile on one piece, only the best counts (the special ones at 75 percent).
- The "not ready" risk is multiplied by the vulnerability like the other risks.
- A new world in daylight with no gear gives about 28, and the same with a full kit about 1.
Run the tests with `./gradlew :dangerindicator:test`. They are the way to check the numbers before they are connected to the game.
## Falling and the game side (Milestone 3)
`FallRisk` (engine, unit tested) compares the predicted fall damage with the health. The game side is in `snapshot/`: `SnapshotReader` fills the engine's input from the player and the world, `FallScanner` measures the 7 by 7 columns (3 blocks each way, 32 deep), `GearReader` reads armor, weapon and kit, `LavaScanner` and `VoidScanner` check lava and the empty column, and `DangerUpdater` runs the engine every 10 ticks and every tick in the air.
Details to check while playing:
- Water, hay, slime, cobweb, powder snow and climbable blocks (ladder, vine) cancel the fall. Feather Falling and Resistance lower the damage. Elytra, flying and slow falling give no fall risk.
- Creative mode is not special: the bar reacts as for a survival player, so you can test in `test_world`. Flying in creative gives no fall or void risk.
- Armor and tools are recognized from the item name (`iron_`, `diamond_`, `golden_`, ...). Copper and stone count as chain. A weapon counts only in the hotbar or the off hand; a bow and arrows anywhere in the inventory.
- "Underground" means no sky light and at least 6 blocks below the surface, so a house at night is the surface at night.
### How to test
1. `./run.sh dangerindicator --dev`, then open `surv_test_world`. In a plain daylight spot with no gear the bar should be a little above green (yellow starts at 35).
2. `/dangerindicator explain` prints the score and the biggest factors, for example `28: not_ready=24 background=5`. `/dangerindicator set 50` holds a value, `/dangerindicator clear` returns to automatic.
3. Gear: `/give @s iron_sword`, `/give @s bow`, `/give @s arrow 16`, `/give @s shield`. Each one lowers the bar. Put on iron armor piece by piece: the bar drops at every piece. With full netherite and Protection IV the bar is at the bottom.
4. `/time set night`: the bar rises. Dig down under a roof, or find a cave: the bar rises in a dark cave and drops with a torch (block light 7 or more) or armor.
5. Health and hunger: `/damage @s 12` and `/effect give @s hunger 30 10` raise it, with floors at 4, 2 and 1 hearts.
6. Falling: stand at the edge of a 25 block drop (full health): the bar is high. Step back more than 3 blocks: it drops. A water bucket in the hotbar lowers it, and water at the bottom removes it. At 10 health the limit is 13 blocks.
7. Lava within 3 blocks: orange. Next to it: red. Fire resistance removes it.
8. `/effect give @s water_breathing` off, then dive: the bar rises when the air is below 40 percent.
## Light and mobs (Milestones 4 and 5)
- **Light map** (`LightSampler`): every third column within 20 blocks, the nearest floor (a solid block with two free blocks above, from 3 up to 6 down), and its light with the night taken into account. Light 7 or lower is dark. The share of dark floors is renewed every second. Light protection is `0.6 x (1 - dark share)` and lowers the dark cave and the mob risk, so lighting up the area visibly lowers the bar.
- **Mob perimeter** (`MobScanner`, `MobPerimeter`): hostile mobs within 24 blocks that are in the line of sight or within 8 blocks. Weights: zombie 3, skeleton 5, spider 3, creeper 6, witch 6, phantom 5, other hostile 4. Closeness is `(1 - distance/24)` squared, aggressive mobs count 1.5 times, the sum is multiplied by 8 and capped at 80. Protection: armor, weapon (half), bow, shield and light, combined. A roof halves phantoms. Renewed every half second.
- Not counted yet: enderman, warden, piglins, hoglins, ghast (milestones 6 and 7), and bosses.
- Not done in these milestones: the lit surroundings of the home (milestone 8), the closed base (milestone 11), mobs heard but not seen (milestone 9).
### How to test
1. Night on the surface: `/time set night`, then `/summon zombie ~5 ~ ~` (and skeleton, spider, witch). Each mob raises the bar, closer raises it more. Check with `/dangerindicator explain` (factor `mobs`). Move behind a wall more than 8 blocks away: the mob stops counting.
2. Put on armor, hold a sword: the `mobs` factor drops. Place torches around: it drops further as the dark share falls (in a cave the effect is clearest).
3. In a dark cave, `explain` shows `dark_cave`. A torch beside you removes it (light 7 or more at your feet) and the torches around lower the rest.
4. A phantom: `/summon phantom ~ ~5 ~`. Stand under a roof and the risk halves.
5. If the bar is too jumpy or too calm, the numbers are in `engine/Tuning.java` (`MOB_SCALE`, `LIGHT_PROTECTION`, ...). Tell me what to change.
## Recently hurt (added after the first play test)
Health lost is added to a "recent damage" value (share of maximum health) that fades by 1 percent per tick, about 5 seconds. It gives a `hurt` risk of `recent damage x 50`, so an arrow of 3 hearts (6 of 20) adds about 15 for a moment, fading. Nothing lowers it, because armor has already reduced the damage. A hit also makes the check run at once. Test: let a skeleton shoot you, and run `/dangerindicator explain` right after.
Still open: the bar rising at a skeleton kill (reported once). If it happens again, run `/dangerindicator explain` at that moment.
## The play log
While tuning, the mod writes a line starting with `[danger]` to `dangerindicator/run/logs/latest.log` whenever the danger changes by 2 or more, and at least every 5 seconds. A line has the game time, danger, place, health, food, recent damage, dark share, fall exposure, sky and block light, the mobs counted (`zombie@5.2!` is a zombie at 5.2 blocks that is attacking; `F` a lit fuse, `C` an angry enderman, `D` a drawn bow, `x` no line of sight) and the six biggest factors. `/dangerindicator log off` stops it and `log on` starts it again. After a session, find the lines with `grep "\[danger\]" dangerindicator/run/logs/latest.log`. The file is replaced at the next start, so copy it if you want to keep it.
## Special mobs (Milestone 6)
Rules in `engine/SpecialMobs.java`, fed by `MobScanner` (it now looks out to 64 blocks, and uses the line of sight for mobs farther than 8 blocks).
- **Creeper.** Attacking, or within 6 blocks (the client cannot see who it targets), within 12 blocks: 40 to 60. Fuse lit (swelling or ignited) within 7 blocks: 90 to 100, and it keeps at least 40 with protection. Protection is blast protection only: half the chestplate material (diamond 0.35) plus 0.1 per Blast Protection level on the best piece (IV is +0.4).
- **Enderman.** Angry ("creepy" flag) within 24 blocks: 70 to 100. Stared at, within 64 blocks: 40. A carved pumpkin on the head stops the anger, so the bar stays low. Protection: armor, weapon, bow and shield.
- **Warden.** Within 32 blocks: 40, up to 95 at the highest anger. Armor lowers it at half strength.
- **Ranged attackers** (skeleton, stray, bogged, pillager, blaze). Within 32 blocks, with a clear line of sight, attacking or drawing the weapon: 60 close up, 20 at 32 blocks. Protection: armor, shield, weapon, bow.
- **Darkness effect:** adds 10.
- Ghasts and piglins come with the Nether kit (milestone 7).
### How to test
`/summon creeper ~4 ~ ~` (the bar jumps), put on a diamond chestplate and summon again (lower). `/summon enderman ~10 ~ ~` and look at its head (the bar rises, it is angry); with a carved pumpkin on your head it stays low. `/summon skeleton ~15 ~ ~` in the open at night (the bar rises when it draws), and stand behind a shield or a block (lower). `/summon warden ~15 ~ ~` (hard to test, use creative). Check each with `/dangerindicator explain`.
## Next step
Milestone 7 (the Nether kit): bow, gold armor, food, diamond armor in bastions and fortresses, and the bed risk.
