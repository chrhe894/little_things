# Danger Indicator (specification)

Status: specification, fifth round. Health, hunger and the kit (weapon, bow, shield) are part of every situation. Not yet approved as a plan.

## Idea

A bar on the screen that tells the player how dangerous the situation is right now. Green is safe, red is danger, on a scale from 1 to 100. It is meant mainly for new players, who often walk into trouble without seeing it coming. It does not play the game for the player and does not show things the player could not see.

## Product owner requirements

- Placed **below any other indicator** such as the ender dragon health bar or the wither bar.
- Green means safe, red means danger. A scale of 1 to 100.
- About a dozen scenarios, at least these:
  1. Entering a dark cave with no or poor armor, and no bow.
  2. Entering the Nether without gold armor.
  3. Night time with mobs on the perimeter: how many, how close, which kinds.
  4. A creeper that has targeted the player.
  5. An aggravated enderman.
  6. Deep water with low air.
  7. Parkour at heights: a fall of more than 23 blocks, or any fall that would nearly kill the player.
  8. Near lava.
  9. Near the void.

## Product owner decisions (second round)

1. **Only what the player could see or hear.** No warning for mobs the player has no way of knowing about. Many mob **sounds** may raise the danger, because the player can hear them (see "Sound awareness").
2. **No number on the screen.** The 1 to 100 value is kept inside the mod. The balance is done by plain arithmetic on the numbers, not by showing them.
3. **No reason text while playing.** The reasons may be shown **after death**, as a short recap of what was dangerous.
4. The mod is mainly for the **beginning of a world** and as a help in **hardcore mode**. It should use the product owner's own hardcore rules (see "Hardcore rules and preparedness").

5. **Background danger, lowered by protection.** The bar starts from a basic background danger for the place and the time. Everything the player does to be safe lowers it: putting on armor, lighting up the area, entering the Nether with the right kit, and following the hardcore rules. The bar must **fall when the player does the right thing**, so the player learns how to be safe by watching the bar.
6. **The bar's length and color show the level.** There is still no number and no text.
7. Answers from the third round: sounds through walls count (yes), the death recap is a list in chat, the mod is client-only for now, and the name stays "Danger Indicator".

## What a client mod can know (verified in the 26.4.1 sources)

The mod can run **only on the client**, so it works on any server and needs no installation on the server. This is what the client really has:

| Information | Available | How |
|---|---|---|
| Own health, hunger, armor value, air supply, effects, inventory, held item | Yes | the local player |
| Blocks and light around the player | Yes, in loaded chunks | the client world, block light and sky light separately |
| Time of day, thunder, dimension | Yes | the client world |
| Nearby mobs, their type, position and distance | Yes, within the entity tracking range | entities the server has sent |
| A creeper that is about to blow up | Yes | the creeper's synced "swelling" direction and "ignited" flag |
| An aggravated enderman, and one that was stared at | Yes | the enderman's synced "creepy" and "stared at" flags |
| A mob that is attacking | Mostly | the shared "aggressive" flag of mobs (set when a mob attacks, for example raised arms) |
| How angry a warden is | Yes | the warden's synced client anger level |
| Whether a piglin accepts the player's armor | Yes | the item tag for piglin-safe armor (any piece of gold armor) |
| Fall damage rules | Yes | the player's safe fall distance and fall damage multiplier attributes |
| **Who a mob is targeting** | **No** | not synced. The aggressive flag and the mob's distance are the closest signs |

Vanilla places boss bars from the top of the screen: the first bar at y=12, each bar 19 pixels further down, and it stops at one third of the screen height. A bar can be attached directly after the vanilla boss bar with Fabric API. The number of boss bars is private in the game, so the mod needs a small mixin or access rule to read it.

## Display

- A bar like the boss bar, 182 pixels wide, **with no number and no text**. The **length** of the filled part and its **color** show the danger. A full bar is 100, an empty bar is 1. When the player puts on armor or lights up the area, the bar visibly shrinks and changes color, which is how the player learns.
- Position: directly under the last boss bar. It moves down when a boss bar appears.
- Colors: green (safe), then yellow (careful), orange (danger) and red (critical). The internal ranges are 1 to 24, 25 to 49, 50 to 74 and 75 to 100. At 90 and above the bar pulses.
- **Speed of change:** a new hazard raises the bar within about half a second, and an imminent one (a lit creeper fuse, a fatal fall) within one tick. A protection lowers it over about one second, so the player sees the cause and the effect together.
- The bar can be hidden with a key that can be rebound.
- A player who cannot tell colors apart can turn on a pattern: the bar gets small notches or a warning mark at the red end. A "show the number" setting exists for testing and for such players, and it is **off by default**.

## How the danger is calculated

The danger has three layers.

1. **Background danger (B).** The basic danger of the place and the time, before the player has done anything to be safe. Starting values (0 to 100): surface in daylight 5, surface at night 30, underground 25, deep dark 40, Nether 40, End 45, thunderstorm +5.
2. **Hazards (E).** The scenarios below. Each gives an **exposure** from 0 to 100: how dangerous it is for a player with no protection.
3. **Protection (P).** Everything the player has or has done that lowers a hazard: armor, weapon, light, a closed base, food, the right kit for a dimension. Each protection has a strength from 0 to 1 and lowers only the hazards it is related to.

For each hazard the remaining risk is `R = E x (1 - P) x V`, where P combines the protections that apply to that hazard (see the table "Protection") and V is the player's **vulnerability** from health and hunger (see "Health and hunger"). The final value combines the background and all remaining risks, so several moderate risks add up and never exceed 100:

`danger = 100 x (1 - (1 - B/100) x product of (1 - R_i/100))`

The background is also lowered by protection that applies to the whole place, for example a lit and closed base at night.

Two rules keep the bar honest and teachable:

- **Monotone:** a protection can only lower the bar and a new hazard can only raise it. The player never sees the bar rise because they did something safe.
- **Visible:** each step of protection must change the bar enough to be seen. A single piece of armor must be noticeable, and the full set must lower an armor-related hazard a lot.

Some situations are certain to hurt, and they keep a minimum even with protection: a creeper that is fusing within 5 blocks, a fall that will kill the player, and standing in lava. Protection can lower them, but not to zero (for example a diamond chestplate lowers the creeper explosion but the bar stays at 40 or more).

All numbers are starting points. They go in a settings file and are tuned by play-testing.

The values under "Starting risk" are the **exposure for an unprotected player**. Protection lowers them (see "Protection" after the table).

Everything the scoring uses must be something the player could see or hear. Mobs count when they are in the player's line of sight or very near (within 8 blocks), or when they are heard (see "Sound awareness"). Nothing is read from mobs behind walls that make no sound.

## Health and hunger (in every situation)

Health and hunger are not one scenario among many. They count in **every** situation, in two ways (decided by the product owner):

1. **Vulnerability V.** The less health the player has, the more any hazard matters, because there is less room for a mistake. V multiplies every remaining risk.
2. **A floor.** A player who is nearly dead is in danger whatever else is going on, so the bar never falls below a minimum when health or hunger is low.

### Health

- `h` is health plus absorption, divided by maximum health.
- `V_health = 1 + (1 - h) squared`. At full health V is 1, at half health 1.25, at a quarter health 1.56 and at one tenth 1.81.
- Floors on the danger: 8 health points (4 hearts) or lower: 50. 4 or lower: 75. 2 or lower: 90.

### Hunger

- `V_hunger = 1 + 0.3 x max(0, (8 - food) / 8)`, with food from 0 to 20. At 8 or more V is 1, and at 0 it is 1.3.
- Floors: food 6 or lower (the player can no longer sprint): 20. Food 2 or lower: 35. Food 0: 50, and 60 when the difficulty is Hard (starvation can then kill, and hardcore is Hard).
- Hunger also slows the healing of health, which is already in the health part.

The total vulnerability is `V = V_health x V_hunger`, and no remaining risk can go above 100.

## Readiness: weapon, bow and shield

Some protections matter in every situation, even when nothing is near. A player who has no weapon is not ready for anything, and the bar should say so (decided by the product owner):

- **Weapon.** Having a weapon lowers the danger by its gear score, as before. **Having no weapon at all is a high risk:** it adds a "not ready" risk of 35.
- **Bow with arrows.** A bow (or crossbow) with at least 16 arrows always counts as good protection (0.15). Not having it adds a "not ready" risk of 8.
- **Shield.** A shield in the off hand or the hotbar always counts as good protection (0.1). Not having it adds a "not ready" risk of 6.

The "not ready" risks are added together and scaled by the place, so that the first minutes of a new world in daylight are not red, while a night, a cave or the Nether is: the scale is 0.5 in daylight on the surface, 0.9 underground, and 1.0 at night and in the Nether and the End. It can be lowered only by getting the items, which is what the player is meant to learn.

## Scenario catalogue

| # | Scenario | How it is detected | Starting risk |
|---|---|---|---|
| 1 | **Dark cave** | sky light 0 at the player, block light 6 or lower, below the surface. How much is left after protection depends on the gear score (see "Gear score") | 45 for an unprotected player |
| 2 | **Nether** | dimension is the Nether. Piglins add danger unless a worn piece has the piglin-safe tag (gold). More when a piglin, brute or hoglin is within 24 blocks, or a ghast within 48 | the background of the Nether, up to 70 with mobs nearby |
| 3 | **Night with mobs around** | night, or light 7 or lower. Hostile mobs within 24 blocks: each has a type weight (zombie 3, skeleton 5, spider 3, creeper 6, witch 6, phantom 5), multiplied by closeness (1 minus distance over 24, squared) and a bonus when it is aggressive | sum of the weights, capped at 80 |
| 4 | **Creeper** | creeper within 12 blocks. Aggressive: 40 to 60 by distance. Swelling or ignited within 7 blocks: 90 to 100 | override |
| 5 | **Aggravated enderman** | an enderman within 24 blocks with the "creepy" flag: 70 to 100 by distance. Looking at an enderman's head within 64 blocks without a pumpkin: 40 as a warning | 40 to 100 |
| 6 | **Drowning** | head under water and air supply under 40 percent. Rises to 100 when the air runs out. Water breathing or conduit power lowers it to 0 | 0 to 100 |
| 7 | **Falling** | see below | 0 to 100 |
| 8 | **Lava** | lava within 3 blocks: 30. Within 1 block or standing in it: 90 or more. Fire resistance with plenty of time left removes it | 0 to 100 |
| 9 | **Void** | the column of blocks below the player is empty all the way down, or the player is under the lowest allowed height. Larger when falling | 0 to 100 |
| 10 | **Low health, hunger and bad effects** | see "Health and hunger". Bad effects (poison, wither, darkness) add a little on top | floors and vulnerability, not a fixed risk |
| 11 | **Ranged attackers** | skeletons, pillagers, blazes or ghasts within 32 blocks with a clear line of sight and the aggressive flag or a drawn bow | 20 to 60 |
| 12 | **Warden and deep dark** | a warden within 32 blocks: 40, and 95 at the highest anger level. Darkness effect present: +10 | 0 to 95 |
| 13 | **Raid, boss and omen** | a raid bar or Bad Omen is active: at least 50. Bosses are already shown by their own bar, so they only add a little | 0 to 60 |
| 14 | **Monster spawner nearby** | a spawner block within 8 blocks and the player in the dark | 30 |

### Falling in detail (scenario 7)

Only the **fall right next to the player** is checked. Mountains and slopes are not judged (decided by the product owner).

- **What is checked:** the 7 by 7 columns around the player (3 blocks in every direction). For each column the mod looks straight down from the player's height and finds the distance to the first solid block, up to **32 blocks**.
- **Predicted damage** is the distance minus the safe fall distance (3 blocks), times the fall damage multiplier. Feather falling and resistance lower it. Water, hay, slime, cobweb, powder snow and a ladder below cancel it.
- **Risk:** if the predicted damage is at least the player's health, the risk is 100 when the player is falling or standing within 2 blocks of that column, and 70 when it is 3 blocks away. If it would take the player within 4 hearts of death, the risk is 60.
- **The number 23, and the 30 blocks:** a fall of 23 blocks kills a player with full health (20 health). The mod compares with the player's real health, so the limit is lower when the player is hurt. The search depth of 32 blocks covers your 30 blocks, and a drop deeper than the search counts as fatal.
- When the player is already falling, the real fall distance so far is added to the distance still to go.
- **Cost:** at most 49 columns times 32 blocks is about 1,500 block lookups for one check. That is small, well under a millisecond. The check runs **every 10 ticks (half a second)**, and **every tick while the player is in the air**. A check only every 3 to 4 seconds would be too slow: a player can run off an edge and fall 20 blocks in that time, and the bar would warn too late. The real cost will be measured when it is built.

## Fairness and design rules

- **No x-ray.** Only what the player could see or hear counts. Mobs behind walls that make no sound are ignored.
- **No commands to the player.** The bar shows a color. After death the recap explains what was dangerous. It never says "run".
- **Easy to switch off.** Experienced players and servers that do not want overlays can hide it or limit it to the scenarios they choose.
- **Cheap.** Entities are scanned every 5 ticks, blocks only around the player, and the fall check at most a few dozen block lookups.

## Phantoms

Phantoms are not ignored, and they get no special rule either:

- They count like other hostile mobs when they are **seen or heard**. They make sounds, so the sound awareness also covers them.
- A closed base does not protect against them, because they fly. A roof above the player does: they dive from above.
- The mod does not read how long the player has gone without sleep, so it does not warn about phantoms before they appear.

## Sound awareness

A player hears monsters long before seeing them: the groan of a zombie, the rattle of a skeleton, the hiss of a spider or the sizzle of a creeper. The mod can use that, as a real player would:

- The client already receives every sound with its place and its sound event. Quiet Pets uses the same hook (the game's sound manager) and has proven that it works in 26.4.1.
- Sounds are sorted by their event name (for example `entity.zombie.ambient`, `entity.skeleton.ambient`, `entity.creeper.primed`) into hostile mob sounds.
- The mod keeps a short memory (about 10 seconds): every hostile sound adds a little, more if it is close and more for dangerous kinds. Several sounds from several places mean "many monsters around".
- Result: a risk of 15 to 50 for "many monsters heard", and a higher one for a **creeper fuse heard nearby**, with no need to see it.
- The mod does not show where the sounds come from and does not count unseen mobs that are silent.

## Death recap

- The mod keeps a short history of the strongest reasons of the last minute (a few entries per second are enough).
- When the player dies, a list of the factors that led to the death is written **in chat** (decided by the product owner). For example "Long fall below the edge", "Creeper close, fuse lit", "Dark cave and no armor".
- The list names both the hazards and the **missing protection** that would have lowered them ("no armor", "no light around the base"), so the recap teaches the same lesson as the bar.
- In hardcore mode this is the main way to learn from the death.

## Gear score

Armor and weapons use one scale, so that the same idea works in every dimension (decided by the product owner):

- **Full iron armor** is the first threshold in the Overworld.
- **Full diamond armor** is the threshold in the Nether and the End.
- **Full netherite armor with Protection IV on every piece** gives no background risk at all.
- Weapons use the same scale: a sword, and what is on it.

### How the score is made

Each worn armor piece gets a value from its **material** and its **protection enchantment**, and the gear score is the average of the four pieces (an empty slot counts 0). The same is done for the weapon.

| Material | Value |
|---|---|
| none | 0 |
| leather | 0.15 |
| gold | 0.20 (gold is special in the Nether, see the piglin rule) |
| chain | 0.30 |
| iron | 0.45 |
| diamond | 0.70 |
| netherite | 0.85 |

Protection IV on a piece adds 0.15, so netherite with Protection IV is 1.00. The levels in between add a share, so every level is a visible step: Protection I adds 0.04, II adds 0.08, III adds 0.11 and IV adds 0.15. Blast, fire and projectile protection count as 75 percent of the same level (decided). Thorns, Unbreaking and Mending are ignored (decided). A weapon works the same way: the material of the sword or axe, and Sharpness V adds 0.15.

### From score to protection

The needed score depends on the place: **0.45** in the Overworld (full iron), **0.70** in the Nether and the End (full diamond). The protection from gear is:

- from 0 up to the needed score, it rises straight from 0 to 0.6, so reaching the threshold removes 60 percent of the related danger;
- from the needed score up to 1.0, it rises from 0.6 to 1.0, so full netherite with Protection IV removes all of it.

A single piece changes the score by about a quarter of its value, so each piece the player puts on visibly lowers the bar.

## Protection (what lowers the danger)

| Protection | How it is detected | Lowers | Starting strength |
|---|---|---|---|
| Armor | the gear score of the worn pieces (see above) | melee mobs, creepers, ranged mobs, dark cave, Nether mobs | 0 to 1 by the gear score |
| Weapon | the gear score of the best sword or axe in the hotbar or hand | mobs close by | 0 to 1 by the weapon score, counts half as much as armor |
| Bow with arrows | a bow or crossbow and at least 16 arrows in the inventory | everything: mobs at a distance, skeletons, ghasts, and in general | 0.15, **in every situation** |
| Shield | a shield in the off hand or the hotbar | ranged and melee | 0.1, **in every situation** |
| Light | the share of dark spots (light level 7 or lower) among the floor places within 20 blocks of the player. Fewer dark places mean more protection | night mobs, dark cave | up to 0.6 |
| Lit surroundings of the home | the same measure within 32 blocks of the home | night mobs at home | up to 0.6 |
| Closed base | the walkable area around the player is closed (a rim of 2 blocks or a gap) within 64 blocks. See "Closed base" below | night mobs on the ground (not spiders, phantoms or endermen) | up to 0.9 |
| Roof | a solid block above the player within a few blocks | phantoms | 0.5 |
| Food | the hunger bar, and food in the inventory | starvation, a long trip | up to 0.3 |
| Water below | water, a hay bale, slime or a similar landing below | falling | removes the fall hazard |
| Water bucket in the hotbar | the item | falling | 0.5 |
| Gold armor | any worn piece with the piglin-safe tag | piglins | removes the piglin hazard |
| Blast protection | the explosion protection of the worn armor, mainly the chestplate | creeper explosion | a diamond chestplate about 0.35, more with blast protection |
| Fire resistance and resistance | the effects | lava, fire, damage | by the time left |

When several protections apply to one hazard they combine like the hazards do: `P = 1 - product of (1 - strength)`, capped at 0.9 (gear can reach 1.0 only through the gear score).

## Your hardcore rules as protection (first set)

The product owner's rules were written as prohibitions ("do not enter without ..."). The model turns each of them into a **hazard that exists by default and a protection that removes it**. A player who has done the right thing sees the bar go down.

| Rule | Hazard | Protection | Detection | Notes |
|---|---|---|---|---|
| Do not go into caves without armor or a good weapon | dark cave | gear score of the armor and the weapon | below the surface and dark | simple |
| Avoid falls over 23 blocks without water below | falling | water below, feather falling, water bucket | the drop within 3 blocks of the player | simple. Mountains and slopes are not judged |
| Everything within 20 blocks of the bed is lit | night mobs at home | lit surroundings of the home | the dark share around the home | see "Home" below |
| A house lowers the risk, especially at night. No dark areas within 32 blocks | night mobs | light and lit surroundings | the dark share of the floor places within 32 blocks | no special "house" detection is needed |
| A rim of 2 blocks or a gap around the base within 64 blocks | night mobs on the ground | closed base | see "Closed base" below | the hardest to detect |
| A diamond chestplate lowers the creeper explosion | creeper | blast protection | armor | simple |
| Nether: not without a bow | ghasts, skeletons | ranged weapon | the inventory | simple |
| Nether: not without gold armor | piglins | gold armor | the piglin-safe tag | simple |
| Nether and End: full diamond armor is the threshold, full netherite with Protection IV removes the background risk | the dimension | gear score | see "Gear score" | decided |
| Nether: not without food | starvation | food | the hunger bar and the inventory | simple |
| Bastion or fortress: not without diamond armor | the structure | gear score (diamond or better) | the structure is recognized by its blocks within about 24 blocks: nether bricks for a fortress, blackstone for a bastion | approximate |
| A placed bed is a high risk (in the Nether and the End) | the bed explodes when used | none | a bed block within 3 blocks in those dimensions | a spike to 70 or more |
| The End | to be decided | | | "I'll do a checklist later" |

### Home

The client knows the **world's spawn point** (it is sent when the player joins), but **not the player's own respawn point**. That one stays on the server. What the client does get is two signals that make it possible to follow the respawn point:

- When the player sets a respawn point with a bed (or a respawn anchor), the server sends the message "Respawn point set". The mod can listen to messages with Fabric API and, when it sees this one, take the position of the bed the player used (the nearest bed within a few blocks).
- When the respawn bed is missing or blocked, the game sends the event "no respawn block available". The mod then forgets the bed.

So the mod can keep a **home** that follows the real respawn bed, with the world spawn as a fallback when nothing is known (for example in a world that was started before the mod was installed, until the player sleeps once). The two points can be compared, and the home is used only for the lit-surroundings protection. In hardcore mode the respawn point does not matter after death, but the home is still the place that needs to be lit.

### Closed base

The rule says mobs must not be able to walk into the base area: a rim 2 blocks high, or a gap, within 64 blocks. A way to measure it:

- Starting from the home (or the player), find every place a zombie could walk to, moving one block at a time with a step of at most 1 block up and any distance down, and not across water or lava. If this area stops before the 64 block radius, the base is closed.
- It is done slowly in the background over many ticks and cached. The result is **updated every 10 seconds**, or sooner when the player has moved far from the area that was measured. About 200 columns are searched per tick, so a full search of several thousand columns takes a few seconds and never makes a frame slow. A search of 64 blocks radius covers up to several thousand columns, so it must not run all at once.
- Spiders climb walls, phantoms fly and endermen teleport, so a rim does not stop them and a closed base does not protect against them. Creepers, zombies and skeletons are stopped.
- A cheaper approximation: walk a ring at a chosen radius and count the places where the ground is within 1 block of the ground inside. If there are none, the base is closed.
- This is the most expensive part of the mod and is built last.

## Technical outline

- A new client-only mod `dangerindicator` in this repository.
- HUD element attached after `VanillaHudElements.BOSS_BAR` with Fabric API's HUD registry.
- A small mixin to read the number of boss bars.
- A scoring engine with three parts: the background, the hazards and the protections. All of them are plain classes that read a snapshot of the world (so they can be tested without the game running), one class per scenario, a settings file for all weights, and the HUD that only draws the result.

## Proposed milestones

0. **Skeleton**, client-only, launches.
1. **The bar:** drawn under the boss bars, length and color, with a fake value from a command, pulse and a key to hide it. No number and no text.
2. **The engine:** background, hazards and protection in plain classes that can be tested without the game. Health and hunger (vulnerability and floors), the readiness check for weapon, bow and shield, drowning, lava, void, and the gear score of armor and weapon.
3. **Falling:** the edge and landing check, water below, feather falling.
4. **Light and darkness:** a sampled map of dark places (the cave, the night, the lit base), and the "house" effect.
5. **Mob perimeter:** night and mob weights and closeness, lowered by armor and light.
6. **Special mobs:** creeper (with blast protection), enderman, warden and ranged attackers.
7. **The Nether kit:** bow, gold armor, food, diamond armor in bastions and fortresses, and the bed risk.
8. **Home** (following the "Respawn point set" message, with the world spawn as a fallback) and the **hardcore profile** with the product owner's rules.
9. **Sound awareness:** hostile mob sounds raise the danger.
10. **Death recap** in chat: the strongest reasons of the last minute.
11. **Closed base:** the walkable area check and the cheaper ring check.
12. **Settings, tuning and translations.** Play-test with the commands below.

### Test commands

`/summon creeper ~ ~ ~` (and `/summon enderman`, `/summon warden`, `/summon skeleton`), `/time set night`, `/gamemode survival`, `/tp` to a high place, `/effect give @s poison`, and `/setblock` for lava. The settings file lets the tester set the thresholds lower so the rare cases can be reached quickly.

## Answered questions

- **Hardcore rules:** given by the product owner, see "Your hardcore rules as protection".
- **Death recap:** a list of the factors that led to the death, in chat.
- **Sounds through walls:** yes.
- **Client only:** yes, for now.
- **Name:** "Danger Indicator" stays.
- **Home:** follow the real respawn bed through the "Respawn point set" message, with the world spawn as a fallback.
- **Good armor and weapons:** one scale. Full iron is the threshold in the Overworld, full diamond in the Nether and the End, and full netherite with Protection IV removes the background risk.
- **Mountains:** not judged. Only the fall within 3 blocks of the player counts.
- **Closed base:** protects only against ground mobs. It is updated every 10 seconds.
- **Phantoms:** counted when seen or heard, not stopped by a closed base, lowered by a roof.
- **Health and hunger:** always included. Low health and low hunger make every hazard count more and set a floor under the bar.
- **Fall limit:** compare the predicted damage with the player's current health.
- **Protection enchantments:** Blast, Fire and Projectile count 75 percent of Protection, with a visible step between each level. Thorns, Unbreaking and Mending are ignored.
- **Weapon, bow and shield:** always count. No weapon at all is a high risk, and a missing bow or shield adds a smaller one.

## Open questions

1. **The "not ready" risks:** weapon 35, bow with arrows 8 and shield 6, scaled by the place (0.5 in daylight on the surface, 1.0 at night and in the Nether). Are those the right sizes? In a brand new world the bar will start around 17 in daylight and drop when the player makes a sword.
2. **Arrows:** is 16 arrows the right amount for "has a bow"?
3. **Hunger floors:** is it right that hunger 0 sets a floor of 50, and 60 on Hard?
4. **The End:** the checklist comes later. The model has room for it.

## Risks and effort

- Medium effort. The bar and the scoring are simple. The tuning is the real work, because a meter that is always yellow or always red is useless.
- The detection of "mob has targeted me" is only approximate on the client.
- Boss bar placement relies on a private game field and can need a fix when the game changes.
- Some servers do not allow overlays that show game information. This is a setting and a note in the mod description.
