# Potion Bag: current work

## Focus

Milestones 0 and 1 are built. Waiting for the product owner to test them.

## Status

| # | Milestone | Status |
|---|---|---|
| 0 | Skeleton: subproject, empty mod launches | Built, not tested |
| 1 | Item, storage component, recipe, creative tab, placeholder texture | Built, not tested |
| 2 | Insert and take out potions by clicking in the inventory | Not started |
| 3 | Quick drink and quick throw (keys V and B, shared 3 second cooldown) | Not started |
| 4 | 16-slot screen for rearranging | Not started |
| 5 | Tooltip grid and polish (translations, icon, balance review) | Not started |
| 6 | Multiplayer test and balance | Deferred until requested |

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

## Technical notes

- Contents are the data component `potionbag:contents`, a list of up to 16 vanilla item templates, each with a count from 1 to 16. Defined in `PotionBagContents`.
- The tooltip comes from the component (`TooltipProvider`, registered with Fabric API's `ItemComponentTooltipProviderRegistry`), since the item method for tooltips is deprecated in 26.4.1.
- The creative tab entry is in Food & Drinks.

## How to test Milestones 0 and 1

1. Run `./run.sh potionbag` and open a creative world.
2. The mod list should show Potion Bag. The log (`potionbag/run/logs/debug.log`) shows "Potion Bag loaded".
3. Find the Potion Bag at the end of the Food & Drinks tab. Look at the icon: a brown leather bag with a gold top.
4. Hold it: the tooltip says "0 potions in 0 of 16 slots".
5. Crafting: place 3 gold ingots across the top row and 5 leather around the edge of the rest (the centre empty). The Potion Bag should appear as the result.
6. Give yourself a filled bag (the command syntax is untested, tell me if it is rejected):

   `/give @s potionbag:potion_bag[potionbag:contents=[{id:"minecraft:potion",count:5,components:{"minecraft:potion_contents":{potion:"minecraft:healing"}}},{id:"minecraft:splash_potion",count:3,components:{"minecraft:potion_contents":{potion:"minecraft:swiftness"}}}]]`

   The tooltip should list "8 potions in 2 of 16 slots", then "5x Potion of Healing" and "3x Splash Potion of Swiftness".
7. A count above 16 in one slot, or more than 16 slots, must be rejected by the command or when loading.
8. Save and reload the world with the filled bag in the inventory, and check the contents are still there.

## Next step

Test Milestones 0 and 1, then start Milestone 2.
