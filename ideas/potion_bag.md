# Potion Bag (idea)

Status: idea, not approved as a plan. The decisions listed below are from the product owner. Suggestions are from Kiro.

## Idea

An old-fashioned doctor's bag made of leather, with metal frame edges at the top where it closes. Potions do not stack in vanilla, so carrying several kinds fills the inventory. The bag solves that and adds a **quick drink** and a **quick throw**: one key drinks the first drinkable potion, another throws the first splash or lingering potion, without opening anything.

## Product owner decisions

- Looks like a classic leather doctor's bag with a metal clasp at the top.
- **16 slots**, each slot holding **up to 16 potions** of the same kind. Total capacity: 256 potions.
- **Quick drink** takes the potion in the first slot. If that slot is empty, it uses the next slot that has a drinkable potion.
- Quick drink is **instant with a cooldown** (no drinking animation).
- The bag may also hold **splash and lingering potions**, and there is a **quick throw** key for them.
- The name is **Potion Bag**.
- Default keys **V** (drink) and **B** (throw), rebindable.
- Drink and throw share **one cooldown of about 3 seconds**.
- Recipe: **5 leather and 3 gold ingots**.

## Recipe proposal

Gold ingots form the metal top edge, leather forms the body:

```
G G G
L . L
L L L
```

This uses exactly 3 gold ingots and 5 leather, with an empty centre slot, and the shape looks like the bag. Gold is chosen by the product owner, so it is also a bit of a cost, not only decoration.

## Facts checked in the Minecraft 26.4.1 sources

- A vanilla bundle counts each item as `1 / max stack size`, and a bundle holds a total of 1. Potions have a max stack size of 1, so a **vanilla bundle holds exactly one potion**. The bag cannot reuse the bundle. It needs its own item and its own storage.
- Whether an item is allowed inside container items is controlled per item (`canFitInsideContainerItems`).
- Vanilla has a generic container data component (used by shulker boxes), but it stores plain item stacks. A stack of 16 potions in one slot is not a normal item stack, so the bag needs its own data format.

## Design implications of the decisions

### Storage
- Each slot stores one potion (item type plus its potion contents and other data) and a count from 1 to 16.
- Two potions go in the same slot only if they are completely identical (same item, same effects, same duration, same name). Otherwise they take another slot.
- When the first slot is empty, the "first slot" for quick drink means the first slot that contains potions. (Proposal, see questions.)
- Because potions are really stored as "type plus count", they are turned back into normal single potion items when taken out.

### Quick drink and quick throw
- Two rebindable keys. They work when the bag is anywhere in the player's inventory, hotbar or offhand. If there are several bags, the first one found is used.
- **Drink** uses the first slot that holds a drinkable potion. **Throw** uses the first slot that holds a splash or lingering potion. This keeps "first slot" simple even when the bag holds both kinds.
- Each key sends a message to the server, which does the work. Drink: consume one potion, apply the effects, return an empty glass bottle to the inventory (drop it if the inventory is full). Throw: consume one potion and throw it in the direction the player is looking, like a normal throw. This is why the mod must be installed on both server and client.
- Both actions share one cooldown of about 3 seconds. This is longer than vanilla drinking (about 1.6 seconds) on purpose, so the bag is strong but not overwhelming in player-versus-player fights. It can be tuned (or made a server setting) after play-testing.
- Default keys, both unused by vanilla (checked in the 26.4.1 sources): **V** for drink (vial) and **B** for throw (bomb). Both are rebindable. Which keys other popular mods use cannot be checked from here, so conflicts are possible.

### Opening the bag
- Right-click, or a key, opens a 16-slot screen where potions can be moved in and out and rearranged. Slot order matters, since the first slot is the quick-drink slot.
- Shift-click moves potions between the inventory and the bag.
- Tooltip shows a short summary (for example "Healing x12, Swiftness x4").

### Rules
- Accepts only potion items (drinkable, splash and lingering) (tag-controlled, so datapacks and other mods can add items).
- The bag cannot be placed inside itself or inside a bundle, like a shulker box.
- Stack size 1. Contents drop with the bag.

### Look
- Closed bag item model. Optional variants for empty, partly full and full.
- Leather body, dark gold-coloured frame to match the recipe. Optionally dyeable leather.

### Balance
- 256 potions is a lot, but brewing them takes effort, so the bag mainly saves inventory space. The quick drink and quick throw are the real power gain, so they share a 3 second cooldown. The product owner expects it to be "good crazy" in player-versus-player fights, so this should be tested with real play before it is considered final.

## Placement

A new mod in this repository (for example `potionbag/`), since it is an item and works on its own. It must be installed on both the server and the client.

## Open questions

None for now. The research step (see below) comes before any plan.

## Risks and effort

- **Player-versus-player balance.** Instant drinking and throwing from a bag with 256 potions can be very strong in fights. The 3 second shared cooldown is the first safeguard. If it is still too strong, options are a longer cooldown, a configurable cooldown, or a limit on how many potions the bag may use in a row.

- Medium to large effort. The item, model and recipe are small. The custom storage format, the 16-slot screen, the key packet and the tooltip are the main work.
- Custom screens, slot behaviour and networking code can change between Minecraft versions, so these parts should be small and isolated.
- Needs a research step first: how vanilla containers, bundle clicks, custom data components and Fabric networking work in 26.4.1.
