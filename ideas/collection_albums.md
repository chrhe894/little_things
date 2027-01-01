# Card Albums (specification)

Status: specification, second round, approved for building. Scope decided by the product owner. Mod ID `cardalbums`, folder `cardalbums/`.

## Idea

The player collects **physical cards** for what they have done in the game, and keeps them in **albums** that look and open like a book. The first two albums are the **Bestiary** (mobs killed) and the **Pantry** (foods eaten). It replaces the advancements screen as the nicer way to see what is left to do.

## Product owner decisions

1. **Name:** Card Albums, mod ID `cardalbums`.
2. **Physical cards** (the largest of the three scopes). Cards are items that can be traded.
3. **Single player first.** Multiplayer is not ruled out, so the code stays safe for servers. In single player one jar covers everything (the game runs its own server).
4. **First albums:** Bestiary (red, mobs killed) and Pantry (green, foods eaten).
5. **Food list:** exactly the 40 foods of the advancement "A Balanced Diet". The honey bottle is the only drink in it. Milk and potions are not.
6. **Empty slots show what to look for:** the name, and a dark outline of the mob or the food.
7. **Kill and eat counts** are shown in the album, from the vanilla statistics.
8. **Boss cards** go only to the player who got the kill.
9. **The album looks and behaves like the Book and Quill:** a book item that opens a book-style screen with pages and page-turn arrows. No ink is needed.
10. **Recipes:** both suggestions, so each album has two recipes (see "Recipes").
11. **Lost cards:** a card is given only once, except when it is lost by dying (see "How the cards work", point 3).
12. **Pictures:** in the inventory (and all screen slots) a mob card shows the 3D mob; in the hand and on the ground the spawn egg. A food card shows the food item. The albums look like the vanilla book, recoloured red and green. In the album a filled slot shows the **real mob as a 3D model**, and an empty slot shows the same model as a dark outline.
13. **Albums are kept on death**, and given back on respawn. Only loose cards drop.
14. **The cards belong to the player, not to the album item:** two Bestiaries show the same cards, and putting a card into one shows it in the other.

## How the cards work (accepted defaults)

1. **When:** the first time the player kills a kind of mob, or eats one of the 40 foods.
2. **Where:** straight into the inventory with a sound and a short message ("New card: Creeper"). If the inventory is full, at the player's feet. Not dropped by the mob, so it cannot be lost in lava or in a fight.
3. **Only once, except after a death:** the mod remembers, per player, which cards were given. Throwing a card away or storing it gives nothing new. When the player dies, the mod notes which cards were in the inventory (loose or in a carried album), and only those kinds can be given again by the next kill or meal. Getting the dropped cards back before they despawn can leave a double, which is accepted.
4. **The record survives death.**
5. **Existing worlds:** kills and meals from before the mod was installed give no cards. The counts in the album do include them, because they come from the vanilla statistics.
6. **Albums:** two crafted items. A card only fits its own album and its own slot.
7. **Cards:** one card item. The card stores which mob or food it is. In the inventory every card looks like a card, with the name in the tooltip. In the album the slot shows the mob or the food picture.
8. **Pages:** a grid with a counter ("23 of 40"). The Bestiary is grouped into hostile, passive and bosses.

## What the game offers (checked in the 26.4.1 sources and Fabric API 0.170.1)

| Need | Source |
|---|---|
| A player killed a mob | Fabric `ServerEntityCombatEvents.AFTER_KILLED_OTHER_ENTITY` (level, killer, killed, damage source). Only the killer gets it, which gives decision 8 for free |
| A player ate a food | `Consumable.onConsume` awards the "item used" statistic and fires the `CONSUME_ITEM` trigger for a server player. A small mixin there, filtered to the 40 foods |
| The 40 foods | the list `EDIBLE_ITEMS` in the vanilla advancement data (`VanillaHusbandryAdvancements`). The mod keeps its own copy of the list, checked against it |
| Per player record, kept after death | Fabric data attachment API: `AttachmentRegistry.create(id, builder -> builder.persistent(codec).copyOnDeath())` on the player |
| Kill and eat counts | vanilla statistics `ENTITY_KILLED` and `ITEM_USED`. The server sends them when the client asks, as the vanilla statistics screen does |
| An item with slots and a custom screen | the same approach as the Potion Bag: contents stored in a data component on the album, a custom menu and screen opened with right-click |
| The book look | the vanilla book screen texture (`book.png`) and its page-turn buttons can be reused |
| A mob drawn in a screen | `GuiGraphicsExtractor.entity(renderState, scale, translation, rotation, ...)`, used by the smithing table for its armor stand preview and by `EntityPortraitWidget` |

## Album contents

### Bestiary (red)
All mob kinds that can be killed in the game, read from the entity registry and grouped:
- **Hostile:** zombies, skeletons, creepers, spiders, endermen, witches, blazes, ghasts, piglins, guardians, and so on.
- **Passive and neutral:** cows, pigs, sheep, chickens, wolves, bees, fish, and so on.
- **Bosses:** ender dragon, wither, elder guardian, warden.

Left out: the player, armor stands, and things that are not mobs. The exact list is fixed during milestone 1, and mobs from other mods can be added later.

### Pantry (green)
The 40 foods of "A Balanced Diet", in the order of the advancement.

## Recipes

Each album is a book, a dye for the colour, and one more item instead of the feather and ink of the Book and Quill. Both recipes work (decided):

| Album | Recipe 1 | Recipe 2 |
|---|---|---|
| Bestiary | book + red dye + **bone** | book + red dye + **paper** |
| Pantry | book + green dye + **wheat** | book + green dye + **paper** |

Shapeless recipes. The recipe is unlocked when the player picks up a book.

## The album screen

- Opened with right-click on the album in the hand. It looks like the vanilla book: two pages, page-turn arrows at the bottom, the page number.
- Each page has a grid of card slots (about 3 by 4 per page side). A **filled slot** shows the real mob as a small 3D model (a food card shows the food item), the name, and the count ("Killed 34"). An **empty slot** shows the name and a dark outline of the same picture.
- Cards are put in and taken out like in the Potion Bag: click a card from the inventory onto its slot. A card put in the wrong place goes to its own slot automatically.
- A counter per album and per group ("Hostile 12 of 35").

## Proposed milestones

0. **Skeleton:** the `cardalbums` subproject, launches, docs.
1. **Lists and record:** the Bestiary and Pantry lists, the per player record (data attachment, kept on death), and test commands (`/cardalbums list`, `/cardalbums reset`).
2. **The card item:** one item with the mob or food it stands for, its name and tooltip, a card frame with the spawn egg (or food) as picture, giving it on the first kill (Fabric event) and the first meal (mixin), with the sound and the message, and the "lost by dying" rule.
3. **The album items:** Bestiary and Pantry, textures, recipes and recipe unlocks. Right-click opens a simple screen.
4. **The book screen:** pages, page turns, the grid with names, 3D mobs and dark outlines for empty slots. Read only (shows the record), no cards yet.
5. **Cards in the album:** the album stores cards (data component), click cards in and out, the right slot automatically.
6. **Counts:** kill and eat counts from the statistics on the cards in the album.
7. **Polish:** groups and counters, sounds when turning pages and putting in a card, translations, an icon.
8. **Multiplayer test** (deferred, as for the other mods).

Possible later: more albums (biomes visited, fish caught, potions brewed, animals bred), a reward when a page is full, mob pictures rendered from the model instead of spawn eggs.

## Open questions

- None for now. The card frame art is made as placeholder pixel art and can be changed later.

## Risks and effort

- Large effort, mainly the book screen with slots, and the art.
- The eat hook is a mixin on the game's consume code, which can change between versions. It is small.
- The book screen code is client code that can change between Minecraft versions, so it is kept in its own classes.
- About 80 mob kinds and 40 foods: the cards are one item with data, not 120 items.
