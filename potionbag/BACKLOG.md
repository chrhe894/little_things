# Potion Bag: backlog

Milestones approved by the product owner (see the plan in [`../ideas/potion_bag.md`](../ideas/potion_bag.md)).

1. **Skeleton.** Done, tested.
2. **Item and storage.** Done, tested.
3. **Insert and take out in the inventory.** Done, tested. Bundle-style: click a potion onto the bag to add it, click the bag with an empty cursor to take one out. Stacking rules, the limits of 16 slots and 16 per slot, and accepted potions only.
4. **Quick drink and quick throw.** Two rebindable keys (V and B), server-side logic, shared 3 second cooldown, glass bottle handling, key packets with server checks.
5. **16-slot screen.** Built before the quick keys. Chest-like piles with a held pile and the mouse wheel. Custom menu and screen with virtual slots, so potions can be moved in and out and rearranged. Every click is checked on the server.
6. **Tooltip grid and polish.** Contents grid in the tooltip, sounds, translations, mod icon, balance review.
7. **Multiplayer test and balance.** Deferred until requested.

## Proposed

- Number-key insertion into the bag (shift-click is done in the screen).
- A key to open the screen without holding the bag, for example from anywhere in the inventory.
- Marking the first drinkable and first throwable slot in the screen, once the quick keys exist.

- Item model variants for an empty, partly full and full bag.
- A server setting for the cooldown.
- A limit on how many potions can be used in a row, if the bag is too strong in PvP.
- Dyeable leather.

## Known issues

- None.
