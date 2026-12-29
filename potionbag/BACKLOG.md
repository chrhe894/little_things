# Potion Bag: backlog

Milestones approved by the product owner (see the plan in [`../ideas/potion_bag.md`](../ideas/potion_bag.md)).

1. **Skeleton.** Done, tested.
2. **Item and storage.** Done, tested.
3. **Insert and take out in the inventory.** Done, tested. Bundle-style: click a potion onto the bag to add it, click the bag with an empty cursor to take one out. Stacking rules, the limits of 16 slots and 16 per slot, and accepted potions only.
4. **Quick drink and quick throw.** Done, tested. Two rebindable keys (V and B), server-side logic, shared 3 second cooldown, glass bottle handling, key packets with server checks.
5. **16-slot screen.** Built before the quick keys. Chest-like piles with a held pile and the mouse wheel. Custom menu and screen with virtual slots, so potions can be moved in and out and rearranged. Every click is checked on the server.
6. **Milk potion** (Milestone 5). Effect, potion, translations and the five brewing recipes. Done, tested.
7. **Brushing loot** (Milestone 6). The milk potion as a rare find in the six brushing tables. Done, tested.
8. **Drinking delay** (Milestone 7). Quick drink takes about 1.6 seconds with the drinking sound, cancelled by damage. Done, tested.
9. **Tooltip grid and polish** (Milestone 8). Tooltip with a potion grid and the quick-key potions, mod icon, translation check and balance notes. Built.
10. **Multiplayer test and balance** (Milestone 9). Deferred until requested.

## Proposed

- A Swedish translation (`sv_se.json`) of all three mods, if wanted.

- Revisit how the compact pile order feels (piles shift when one is picked up, and a pile put on an empty cell goes last). The product owner wants to see it with the quick keys first.

- Number-key insertion into the bag (shift-click is done in the screen).
- A key to open the screen without holding the bag, for example from anywhere in the inventory.

- Item model variants for an empty, partly full and full bag.
- A server setting for the cooldown.
- A limit on how many potions can be used in a row, if the bag is too strong in PvP.
- Dyeable leather.

## Research findings: milk potion, brushing loot and drinking delay (Minecraft 26.4.1, Fabric API 0.170.1)

Verified by reading the decompiled sources and the Fabric API jars.

### Milk effect and potion
- A milk bucket removes effects through `ClearAllStatusEffectsConsumeEffect`, which calls `user.removeAllEffects()`.
- Instant effects extend `InstantaneousMobEffect`. The method to override is `applyInstantaneousEffect(level, source, owner, mob, amplification, scale)`, which by default calls `applyEffectTick`. The milk effect calls `mob.removeAllEffects()`.
- A potion is `new Potion("milk", new MobEffectInstance(effectHolder, 1))`, registered in the potion registry. Drinkable, splash and lingering potions then work with the vanilla items and throwing code. The potion is available for the bag because the bag accepts every `PotionItem`.
- Names come from translation keys such as `item.minecraft.potion.effect.milk`, `item.minecraft.splash_potion.effect.milk`, `item.minecraft.lingering_potion.effect.milk` and `effect.potionbag.milk`. These can be defined in the mod's own language file.
- Not yet checked in the game: how a lingering cloud and a splash with falloff behave with this effect, and whether the creative Brewing tab lists the new potion by itself.

### Brewing
- In 26.4.1 brewing recipes are data files of type `minecraft:brewing` in `data/<namespace>/recipe/brewing/`, one per container and potion. A mix has an input (container item and potion), a reagent item and an output.
- The milk potion needs 3 mix recipes (Awkward Potion in a normal, a splash and a lingering container, with a milk bucket) and 2 transformations (potion with gunpowder gives splash, splash with dragon's breath gives lingering).
- The brewing stand already handles items that leave something behind, so the empty bucket is returned.

### Brushing loot
- The brushing tables are `archaeology/desert_well`, `desert_pyramid`, `trail_ruins_common`, `trail_ruins_rare`, `ocean_ruin_warm` and `ocean_ruin_cold`.
- Fabric API's `LootTableEvents.MODIFY` can change a vanilla table from code. **Correction found while building:** a separate bonus pool does not work, because a brushing table gives one item and the game uses only the first one (with a warning). The potion is added as an extra entry in the existing pool instead, with a chance check on the entry to reach the approved chances.
- Proposed chances (tunable): desert well 8%, desert pyramid 6%, trail ruins rare 10%, trail ruins common 4%, ocean ruins 4%.
- Not yet checked: the function that sets the potion on a loot entry, and that chance conditions are allowed in archaeology tables.

### Drinking delay
- The vanilla drinking animation only exists for an item in the hand, so it is not available for a potion drunk from the bag.
- The delay is done on the server with a small state per player (ticks left, which potion). It repeats the drinking sound like vanilla (potions have no drinking particles). At the end it uses the same code as now. Fabric API's `ServerLivingEntityEvents.AFTER_DAMAGE` can cancel the drink when the player is hurt.
- If the drink is cancelled the cooldown is removed so the player can try again.

## Known issues

- None.
