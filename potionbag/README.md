# Potion Bag

A leather doctor's bag that carries potions. Potions do not stack in vanilla, so carrying several kinds fills the inventory. The bag holds **16 slots with up to 16 potions of one kind in each**, and has keys to drink or throw a potion without opening anything.

The full idea, the research and the reasoning are in [`../ideas/potion_bag.md`](../ideas/potion_bag.md). Current work is in [CURRENT.md](CURRENT.md), planned work in [BACKLOG.md](BACKLOG.md).

## Requirements (approved by the product owner)

- Looks like a classic leather doctor's bag with a gold clasp at the top.
- 16 slots, each holding up to 16 identical potions (256 in total). Two potions share a slot only if they are completely identical.
- Accepts drinkable, splash and lingering potions.
- **Quick drink** key (default V): drinks the first drinkable potion in the bag after a short drinking delay (about 1.6 seconds, with the drinking sound, cancelled by damage).
- **Quick throw** key (default B): throws the first splash or lingering potion in the bag.
- Drink and throw share one cooldown of 3 seconds.
- If the first slot does not hold a suitable potion, the next slot that does is used. In the screen, a gold line marks the pile quick drink uses and a blue line the pile quick throw uses.
- The keys work when the bag is anywhere in the inventory, hotbar or offhand.
- A 16-slot screen that works like a chest: left-click picks up a whole pile, right-click one potion, the mouse wheel over a pile moves one potion at a time (only inside the screen), shift-click moves one potion into the inventory. This is how the player chooses the first slot.
- Recipe: 5 leather and 3 gold ingots. It appears in the recipe book once the player has a brewing stand or a milk potion.
- A **milk potion** (drinkable, splash and lingering) that removes all effects, good and bad. Brewed from an Awkward Potion and a Milk Bucket, and found rarely when brushing suspicious sand and gravel.

```
G G G
L . L
L L L
```

## Technical rules

- The mod must be installed on both the server and the client.
- The server checks every action (bag present, cooldown, valid potion). The client only sends key presses.
- Potions are stored as item templates (item, count, data), never as real stacks of more than one potion.

## Suggestions and ideas

Proposals only, not approved requirements.

- Item model variants for an empty, partly full and full bag.
- A contents grid in the tooltip, like the bundle.
- A server setting for the cooldown, if the bag turns out too strong in player-versus-player fights.
