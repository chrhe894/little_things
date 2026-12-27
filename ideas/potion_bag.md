# Potion Bag (idea)

Status: researched, plan proposed, waiting for approval. The decisions listed below are from the product owner. Suggestions are from Kiro.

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

## Research findings (Minecraft 26.4.1 sources and Fabric API 0.170.1)

Verified by reading the decompiled sources and the Fabric API jars.

### Storage
- A vanilla bundle weighs each item at `1 / max stack size` and holds a total of 1. Potions stack to 1, so a **vanilla bundle holds exactly one potion**. The bag cannot reuse the bundle's storage.
- Vanilla's `ItemStackTemplate` (item, count 1 to 99, component patch) is exactly what the bag needs per slot. A **list of up to 16 `ItemStackTemplate`, each with a count of 1 to 16**, can reuse vanilla's own codecs and network format. The bag becomes a new data component of that type, registered with `DataComponentType.builder().persistent(...).networkSynchronized(...)`.
- Two potions share a slot only if their item and component patch are identical.

### Why normal slots cannot hold 16 potions
- The menu click logic (`AbstractContainerMenu`) and `ItemStack` validation use the item's max stack size (1 for potions) in many places. A real stack of 16 potions is invalid when saved (`ItemStack` rejects a count above the max).
- Setting the `max_stack_size` component on a stack makes it valid, but such a stack would stay stackable if it ever left the bag. So bag slots must be **virtual slots**: the menu overrides the click handling for bag slots, so only single normal potions ever reach the cursor or the inventory.

### Interaction options
- **Bundle-style hooks.** `Item.overrideStackedOnOther` and `Item.overrideOtherStackedOnMe` let an item react when a stack is clicked onto it, or it onto a slot. This gives insert and take-out in the inventory with little code and no screen. Vanilla bundles use exactly this.
- **Own menu with a 16-slot screen.** Needs a menu type (Fabric API `ExtendedMenuType` and `ExtendedMenuProvider` can send extra data to the client), a menu class, a client screen registered with `MenuScreens`, and overridden clicks for the virtual slots. Allows real slot order and rearranging.
- **Tooltip with the contents grid.** Items can return a custom `TooltipComponent` (`Item.getTooltipImage`), and Fabric API's `ClientTooltipComponentCallback` registers the client renderer for it. Vanilla only knows its own tooltip types, so the callback is needed.
- **Item model.** Vanilla models can switch on item properties (the bundle uses `display_context` and bundle-specific properties). Our own properties are not available, so fullness variants would need another approach (for example a model-data component). Not needed for a first version.

### Quick drink
- Drinking is data-driven: a potion has a `Consumable` component. `ItemStack.finishUsingItem(level, entity)` applies the effects, consumes one, and applies the use remainder (the empty glass bottle). Calling it on a one-potion copy reuses vanilla behaviour exactly, including stats and advancement triggers.
- The empty bottle is returned through the normal remainder handling and can be given to the player's inventory, or dropped if full. In creative mode vanilla gives no bottle.

### Quick throw
- `ThrownSplashPotion` and `ThrownLingeringPotion` have public constructors, and `Projectile.spawnProjectileFromRotation` is public. So a thrown potion can be created exactly like the vanilla throw (power 0.5, angle offset of -20 degrees), plus the throw sound.

### Cooldown
- `ItemCooldowns.addCooldown(Identifier group, int ticks)` takes any group ID, so drink and throw can share one cooldown (a custom group such as `potionbag:quick_use`), shown by the vanilla cooldown overlay on the bag item. 3 seconds is 60 ticks.

### Keys and networking
- Keys: `KeyMappingHelper` (already used in Quiet Pets).
- Key presses are sent to the server with Fabric networking: `PayloadTypeRegistry.serverboundPlay()`, `ClientPlayNetworking.send`, and `ServerPlayNetworking.registerGlobalReceiver`. All logic runs on the server, which must verify that the player really has a bag and that the cooldown is over.

## Proposed plan

Each milestone ends with a build and a test by the product owner.

0. **Skeleton.** New `potionbag` subproject (server and client), empty mod launches.
1. **Item and storage.** Potion Bag item, contents data component (16 slots, 16 per slot), recipe (5 leather, 3 gold ingots), creative tab entry, placeholder texture. Testable with `/give` and a tooltip text listing the contents.
2. **Insert and take out in the inventory.** Bundle-style click handling: click a potion onto the bag to add it, take one out again. Accepts drinkable, splash and lingering potions only, with stacking rules and the 16 by 16 limits.
3. **Quick drink and quick throw.** Two keys, server logic, shared 3 second cooldown, remainder bottle handling. Keys V and B.
4. **16-slot screen.** Menu and screen for rearranging, so the first slot can be chosen. Opens on right-click with the bag in hand.
5. **Tooltip grid and polish.** Contents grid in the tooltip, sounds, item name and translations, mod icon, balance review.
6. **Multiplayer test and balance** (deferred like the Quiet Pets one, until requested).

Milestone 4 can be skipped if the bundle-style interaction is enough. The first slot would then simply be the oldest potion type, with no way to rearrange except by taking potions out and putting them back in a different order.

## Remaining risks

- The virtual-slot menu (Milestone 4) is the riskiest part. Overridden clicks must never let a potion duplicate or disappear, and every click is checked on the server. Mitigation: bag slots only ever move one normal potion per click, and the bag data is written back after every click.
- Menu and click code can change between Minecraft versions, so this code stays small and isolated.
- Balance in player-versus-player fights is unknown until tested.
- Keys V and B could conflict with other mods. They are rebindable.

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

1. Is the 16-slot screen (Milestone 4) required, or is the bundle-style interaction enough for a first version? Recommendation: build milestones 0 to 3 first, play with it, then decide.
2. Is the proposed milestone order approved?
3. Should the potion bag be a separate mod `potionbag` in this repository (proposed), with the mod ID `potionbag`?

## Risks and effort

- **Player-versus-player balance.** Instant drinking and throwing from a bag with 256 potions can be very strong in fights. The 3 second shared cooldown is the first safeguard. If it is still too strong, options are a longer cooldown, a configurable cooldown, or a limit on how many potions the bag may use in a row.

- Medium to large effort. The item, model and recipe are small. The custom storage format, the 16-slot screen, the key packet and the tooltip are the main work.
- Custom screens, slot behaviour and networking code can change between Minecraft versions, so these parts should be small and isolated.
- The research step is done. See "Research findings" and "Remaining risks".
