# Danger Indicator: current work

## Focus

Milestones 0 to 6, 8 and 11 are built (7, the Nether kit, is left for later at the product owner's request). 0 and 1 are tested; the rest is in play-testing. `/dangerindicator explain`, `/dangerindicator home` and the play log in latest.log help with tuning.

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
| 8 | Home and the hardcore profile | Built, not tested in game |
| 9 | Sound awareness | Not started |
| 10 | Death recap in chat | Not started |
| 11 | Closed base | Built, not tested in game |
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
## Home and closed base (Milestones 8 and 11)
**Home** (`HomeTracker`). The client does not know the respawn point, so the mod follows it: when the server sends "Respawn point set" the home becomes the nearest bed or respawn anchor within 6 blocks of you (or your own position if none is found). When the game says the respawn block is gone (a small mixin on the game event), the bed is forgotten. With no bed, the world spawn is the home. The bed is saved per world in `config/dangerindicator_homes.json`, so it is remembered after a restart. A home counts in its own dimension only. Within 32 blocks of the home, the lit surroundings (dark share within 32 blocks) work like the light around you, and the better of the two counts.
**Closed base** (`ClosedBaseScanner`). From where you stand it spreads over every place a zombie could walk: one block up, any drop up to 32 blocks, not through walls, doors, fences, water or lava (150 places per tick). If it reaches 64 blocks away or a part of the world that is not loaded, the area is open. If it runs out of places, the area is closed. It starts again every 10 seconds, and after 2 seconds when you walk out of the measured area. A closed area removes up to 0.9 of the risk from mobs that walk, but only as much as the area is lit inside: 0.9 x (1 - dark share inside). Spiders, phantoms and blazes are in their own factor (`mobs_other`) that a base does not lower.
Approximations to check: stairs and slabs count as solid blocks and can make a base look closed when a mob could climb them; an open door counts as a wall in the same way a closed one does only when it has a collision box. `/dangerindicator home` prints the home and whether the base is closed.
### How to test
1. Sleep in a bed ("Respawn point set" appears). `/dangerindicator home` shows the bed position. Break the bed and respawn (`/kill`): it says the bed is gone and the home goes back to the world spawn.
2. Build a house with a 2 block wall and a door, light it inside, and stand in it at night with zombies outside (`/summon zombie` outside the wall, 10 blocks away, visible through a window). `/dangerindicator home` should say closed, and the `mobs` factor in `explain` drops by up to 90 percent. Open a gap in the wall: it should say no after a couple of seconds.
3. Put a spider (`/summon spider`) outside the wall: `mobs_other` is not lowered.
4. Stand near the bed with torches around it: with the surroundings lit, the `mobs` factor drops, also when you stand a bit away from the torches but within 32 blocks of the bed.
The play log now has `home=near(dark share)|far` and `closed=yes(dark share)|no` on every line.
The rules of the hardcore profile are all in the engine already (armor and weapon in caves, falls, light, closed base, creeper and blast protection). The Nether and bastion rules, the bed risk and food come with milestone 7.
## Changes after the second play test
- **Armor weighted by armor points.** Helmet 2, chestplate 6, leggings 5, boots 2 (out of 15), as iron armor in the game. The chestplate lowers the bar most. Full sets give the same score as before.
- **Hole in the roof** (`open_roof`). The closed base search also counts how much of the area can see the sky. At night on the surface, a closed base open to the sky adds up to 25 (the open share times 4, capped at 1: a 3 by 3 hole in a small house gives about 10). Armor, weapon, bow and shield lower it.
- **Dark ledges above** (`dark_above`, `DarkAboveScanner`). When you are 8 or more blocks below the land around (two of four points 12 blocks away), every third column within 12 blocks is checked straight up from 4 to 16 blocks: a dark block top with room for a mob counts as a dark ledge. Each adds 6, up to 35. Lighting the ledges or closing the shaft removes it. Works in caves and in ravines. Leaves and roofs on flat land do not count. The play log shows `ledges=N`.
- **Light and closed base lower the background** of the surface and underground (night 30 goes to about 3 in a lit, closed house). Low blocks (carpets, pressure plates, slabs) no longer count as walls in the closed base search.
## Next step
Milestone 7 (the Nether kit), then 9 (sound awareness), 10 (death recap) and 12 (settings).
