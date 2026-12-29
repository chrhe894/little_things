# Potion Bag: current work

## Focus

Milestones 0 to 5 and 7 are done and tested. Milestones 6 (brushing loot) and 8 (tooltip grid and polish) are built and waiting for tests. Milestone 9 (multiplayer test) is deferred.

## Status

| # | Milestone | Status |
|---|---|---|
| 0 | Skeleton: subproject, empty mod launches | Done, tested |
| 1 | Item, storage component, recipe, creative tab, placeholder texture | Done, tested |
| 2 | Insert and take out potions by clicking in the inventory | Done, tested |
| 3 | Quick drink and quick throw (keys V and B, shared 3 second cooldown) | Done, tested |
| 4 | 16-slot screen for rearranging | Done, tested |
| 5 | Milk potion: effect, potion, translations, brewing recipes | Done, tested |
| 6 | Brushing loot: milk potion as a rare find (chances in [BACKLOG.md](BACKLOG.md)) | Built, not tested |
| 7 | Drinking delay for quick drink (about 1.6 seconds, with the drinking sound) | Done, tested |
| 8 | Tooltip grid, mod icon, translation check, balance notes | Built, not tested |
| 9 | Multiplayer test and balance | Deferred until requested |

## Approved decisions

1. Separate mod `potionbag` in this repository, mod ID `potionbag`, package `io.github.chrhe894.potionbag`.
2. Name: Potion Bag.
3. 16 slots, 16 potions per slot, first slot is used by quick drink (skipping slots that do not hold a suitable potion).
4. Instant quick drink with a shared 3 second cooldown. Drink and throw share the cooldown.
5. Splash and lingering potions can be stored. A separate quick-throw key uses them.
6. Default keys V (drink) and B (throw), rebindable.
7. Recipe: 5 leather and 3 gold ingots.
8. The 16-slot screen (Milestone 4) is included.
9. The mod needs both client and server.
10. Until the 16-slot screen exists, potions are taken out of the **last** slot, so the first slot (used by quick drink) stays stable. This is my choice, tell me if you want something else.
11. Tipped arrows are not accepted. Drinkable, splash and lingering potions are.
12. Milestone 4 is done before Milestone 3, so the player can arrange the first slot first.
13. The screen opens with a right-click while holding the bag (main hand or offhand).
14. The grid works like a chest with a "held pile" on the cursor: left-click picks up a whole pile, right-click picks up one potion, the mouse wheel over a pile moves one potion at a time, shift-click moves one potion into the inventory. Decided with the product owner. The wheel works only inside the bag screen.
15. With a pile held, clicking an empty inventory slot puts one potion there, and clicking any potion bag in the inventory puts the held potions into that bag (as far as they fit). Other clicks on the inventory do nothing while a pile is held, so the pile never floats along with another item.
16. Quick keys: V drinks, B throws. Both use the first suitable pile (the first drinkable pile, or the first splash or lingering pile), take one potion out of the bag, and share one cooldown of 3 seconds. The bag used is, in this order: the bag in the selected hotbar slot, the bag in the offhand, then the first bag anywhere in the main inventory. So with several bags, hold the one you want. With a single bag it works from anywhere in the inventory. (A stricter rule, "the bag must be the selected one", is possible if wanted.)
17. The quick keys always take the potion out of the bag, also in creative mode (vanilla creative mode would keep the potion). This makes the bag easy to test. In creative mode no empty bottle is given. In survival the empty glass bottle goes to the inventory.
18. When no suitable potion is in the bag, a short message shows in the action bar. Without a bag, the keys do nothing.

### Decisions for the milk potion and the drinking delay

19. The **milk potion** belongs to the Potion Bag mod. It is a real potion with an instant effect that removes all effects, good and bad, like a milk bucket. It exists as a drinkable, a splash and a lingering potion, so it works with the bag, V and B without special code.
20. It is **brewed** from an Awkward Potion and a Milk Bucket (splash with gunpowder, lingering with dragon's breath, as for other potions), and found **rarely when brushing** suspicious sand and gravel. No chest loot and no villager trade.
21. **Quick drink gets a drinking delay**, option B: about 1.6 seconds (the vanilla drinking time) with the drinking sound. The potion is used at the end. Taking damage cancels it. There is no first-person animation, because the potion is not in the hand. Quick throw stays instant.
22. Approved by the product owner, tunable: the cooldown starts when drinking starts and is removed again if the drink is cancelled. The brushing chances are listed in [BACKLOG.md](BACKLOG.md).
23. A drink that is cancelled does not use up the potion.
24. The drinking sound is vanilla's own: it repeats every 4 ticks after the first fifth of the drink, as when drinking a potion in the hand, and is played again at the end. The drink time is the potion's own (1.6 seconds). Potions have no drinking particles in vanilla, so there are none. The cooldown starts when the drink starts and is removed if the drink is cancelled by damage. The potion stays in the bag until the drink is finished. A second press of V while drinking is ignored.
25. The milk effect plays a sound when it clears effects: the zombie villager "converted" sound (the finished cure), at volume 0.8, only when at least one effect was removed. Vanilla has no such sound. It is a single constant in `MilkMobEffect` and easy to change.
26. Brushing loot: the milk potion (drinkable) is one extra entry in the existing pool of six vanilla brushing tables, not a separate pool, because a brushing table yields one item and the game uses only the first and logs a warning if there are more. Each entry also has a chance check of its own, so the final chances match the approved ones (desert well 8%, desert pyramid 6%, trail ruins rare 10%, trail ruins common 4%, ocean ruins 4%). Only the vanilla tables are changed.
27. The bag recipe appears in the recipe book when the player has a **brewing stand** in the inventory, **or** a milk potion (drinkable, splash or lingering), whichever happens first (a vanilla-style recipe unlock). The milk potion is the other way in, because it can be found while brushing before a brewing stand exists. This does not lock crafting: anyone who knows the recipe can still craft the bag, as with all vanilla recipes. A game rule (limited crafting) would lock it, but is off by default. Dragon's breath is a normal stackable item in vanilla, not a potion, so the bag does not accept it.
28. The bag's tooltip has a summary line, then "Quick drink: ..." and "Quick throw: ..." lines naming the potions the keys would use, then a grid of the piles with their counts (4 columns, like the screen). The old text line for every pile is gone because the grid shows the contents. An empty bag shows only the summary.
29. The mod icon (a bag with two bottles on purple) is a placeholder made by `tools/generate_icons.js`. Replace `assets/potionbag/icon.png` with your own art at any time.

## Technical notes

- Contents are the data component `potionbag:contents`, a list of up to 16 vanilla item templates, each with a count from 1 to 16. Defined in `PotionBagContents`.
- The tooltip comes from the component (`TooltipProvider`, registered with Fabric API's `ItemComponentTooltipProviderRegistry`), since the item method for tooltips is deprecated in 26.4.1.
- The creative tab entry is in Food & Drinks.
- The menu (`PotionBagMenu`) only contains the player's inventory. The 16 bag cells are drawn by the screen and changed with small packets (`BagActionPayload`: left click, right click, wheel up, wheel down, quick take, each with a cell number). The server does every change and sends the result back (`BagContentsPayload`: contents and the held pile). This avoids real stacks of 16 potions, which vanilla slots cannot hold.
- The pile rules (pick up, put down, merge, swap, take one, place one) are in `BagPiles`, a small class without any game or screen code.
- The held pile exists only while the screen is open. When the screen closes it goes back into the bag, and whatever does not fit goes to the inventory or is dropped.
- The bag keeps its piles in a compact list. Putting a pile on an empty cell places it after the last pile, not exactly on that cell. To move a pile to the first slot, pick it up and left-click the first pile: they swap.
- The bag is found through the inventory slot it was opened from. That slot is locked while the screen is open. The screen closes if the slot no longer holds a bag.
- `ItemStackTemplate.create()` refuses counts above the item's stack size (potions: 1) and returns an empty stack with a warning. Always use `PotionBagContents.potionOf(slot)` (one potion) or `displayStack(slot)` (screen only, count set in memory) instead of calling `create()` on a slot. This was the cause of potions "disappearing" and missing counts when a slot held 2 or more potions.
- **Sounds from the server:** vanilla's `Player.playSound` plays to everyone except the player, because the player's own game plays it locally. Code that only runs on the server must not use it for sounds the player should hear. `BagSounds` has helpers for this (`playToAll`, and `playToPlayerOnly` for the part vanilla plays only to other players). The bag screen sounds and the drinking sound use them.
- The texture `textures/gui/potion_bag.png` is generated by `tools/generate_gui.js`.

## Tested

### Item, storage and recipe (Milestones 0 and 1)

- Milestones 0 and 1: the bag item, crafting and the stored contents work. A bag can be given with a command (the length limit for chat is 256 characters, so the short form is needed):

  `/give @s potionbag:potion_bag[potionbag:contents=[{id:potion,count:5,components:{potion_contents:{potion:healing}}},{id:splash_potion,count:3,components:{potion_contents:{potion:swiftness}}}]]`

### 16-slot screen (Milestone 4)

Milestone 4 (the screen) passed all its tests: opening, picking up and putting down piles, merge and swap, one potion at a time, the mouse wheel, shift-click, closing with a held pile, the offhand, and putting held potions into the inventory or into another bag.

The product owner finds the compact order (piles shift when one is picked up) a little unusual. It should make sense once the quick keys are in use, and may be revisited (see [BACKLOG.md](BACKLOG.md)).

### Quick drink and quick throw (Milestone 3)

Milestone 3 (quick drink and quick throw) passed its tests in survival mode, including the bag choice with several bags and the creative mode fix.

### Milk potion (Milestone 5)

Brewing the milk potion (including the lingering one), throwing a lingering milk potion, and curing weakness with it all work. The milk sound plays when effects are cleared.

### Drinking delay and sounds (Milestone 7)

The drinking delay with the vanilla drinking sound works, and so do the sounds in the bag screen.

## How to test the recipe unlock

Use a new survival world (or run `/advancement revoke @s everything` and `/recipe take @s *` in a world where you have the recipe). Open the recipe book: the Potion Bag must not be listed. Pick up or craft a brewing stand (`/give @s brewing_stand`): the recipe unlocks, with the usual toast and a new entry in the recipe book. Repeat in another new world with a milk potion instead (`/give @s potion[potion_contents={potion:"potionbag:milk"}]`, also with `splash_potion` and `lingering_potion`): it must unlock too, without a brewing stand. Also check that the bag can still be crafted by placing the pattern by hand.

## How to test Milestone 8

Start with `./run.sh potionbag --dev` or `./run.sh potionbag`, with a bag that holds several piles of different potions (drinkable, splash and lingering, some with counts above 1).

1. Hover the bag in your inventory. The tooltip shows the summary, a "Quick drink:" line, a "Quick throw:" line (only if the bag holds such a potion) and below them a grid with the potions and their counts. The grid grows by rows: 1 to 4.
2. Hover an **empty** bag: only the summary line, no grid.
3. Open the bag screen and swap two piles so a different drinkable pile is first. The tooltip's "Quick drink:" line must now name that potion. Same for "Quick throw:".
4. Check the grid in other places that show item tooltips, for example in the creative inventory and with the bag in a chest.
5. Look for untranslated text (a line like `item.potionbag...`) in the tooltip, under Options, Controls ("Potion Bag" category), and in the action bar messages ("No drinkable potion in the bag", "Drinking interrupted").
6. The mod icon shows in a mod list such as Mod Menu if you have one installed. It does not show in the plain game.
7. Check the log (`potionbag/run/logs/latest.log`) for errors about the tooltip.

## Balance notes (player versus player)

These are observations for the product owner to decide on, not changes.

- **Speed:** a drink takes 1.6 seconds, like vanilla, and any damage cancels it. A throw is instant. Both share a 3 second cooldown. So the bag saves inventory management and switching, not drinking time.
- **Throwing is the stronger key:** an instant throw of a splash potion every 3 seconds is faster than switching to the potion by hand. If that is too strong in fights, options are a longer cooldown for throws, or a short wind-up like the drink.
- **Milk:** a splash or lingering milk potion strips an enemy's buffs, and drinking one removes your own. It is the intended counter to buff stacking, and it can also be carried in the bag.
- **Capacity:** 256 potions is a lot, but they must be brewed first. The recipe needs gold and leather and appears after a brewing stand or a milk potion.
- **Open point:** the cooldown is a constant (60 ticks) in `QuickUse`. A server setting for it is in the backlog.

## How to test Milestone 6

Brushing needs a **brush** (`/give @s brush`) and suspicious sand or gravel. The milk potion is a rare find, so test it with many blocks.

1. Make brushable blocks that use a vanilla brushing table (the data key is `LootTable`; the command is untested, tell me if it is rejected):

   `/setblock ~ ~ ~ minecraft:suspicious_sand{LootTable:"minecraft:archaeology/desert_well"}`

   Brush it with the brush (hold right-click on the block). One item comes out. Do it many times: a Potion of Milk should come out about 8 times in 100.
2. For many blocks at once you can try `/fill ~ ~ ~ ~9 ~ ~9 minecraft:suspicious_sand{LootTable:"minecraft:archaeology/desert_well"}` (100 blocks). If `/fill` rejects the data, use `/setblock` repeatedly.
3. The other tables: `archaeology/desert_pyramid` (6%), `archaeology/trail_ruins_rare` (10%), `archaeology/trail_ruins_common` (4%), `archaeology/ocean_ruin_warm` and `archaeology/ocean_ruin_cold` (4% each). The vanilla items (sherds and so on) must still appear.
4. The log (`potionbag/run/logs/latest.log`) must **not** contain "Expected max 1 loot from loot table". That warning means a table gave more than one item.
5. In real worlds the same tables are used by desert wells, desert pyramids, trail ruins and ocean ruins. Optionally check one of them by brushing the suspicious blocks there.
6. Check that the milk potion looks like a normal Potion of Milk (white) and can be drunk and put in the bag.

## Next step

Test Milestone 6 (brushing loot), then start Milestone 8 (tooltip grid and polish).
