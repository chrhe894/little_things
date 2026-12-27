# Collection Albums (idea)

Status: idea, not approved. Added by the product owner, suggestions by Kiro.

## Idea

An album (binder) where the player collects cards for what they have done in the game: which mobs they have killed, what they have eaten, which animals they have bred, and so on. It should be a better interface than vanilla advancements. It looks like a book, but comes in different colours depending on what it contains, and the pages have slots for the cards.

## What the product owner described

- Collect cards for mobs killed, food eaten, animals bred, etc.
- A nicer user interface than the achievements (advancements) screen.
- A book-like object, in different colours depending on its content and slots.

## Facts checked in the Minecraft 26.4.1 sources

- Vanilla statistics already count **kills per mob type** (`ENTITY_KILLED`) and **items used per item** (`ITEM_USED`, which includes eating). These work in existing worlds, with the numbers the player already has.
- Breeding is counted as one total (`animals_bred`), **not per species**. A per-species breeding card needs the mod to record breeding itself from now on, or to use an advancement trigger.
- Statistics are tracked on the server and sent to the client. A client-only mod can read them, but only after asking the server for an update, as the vanilla statistics screen does.

## Suggestions

### Albums (one per theme, each with its own colour)
| Album | Cards | Source |
|---|---|---|
| Bestiary (red) | Mobs killed, grouped by hostile, passive, bosses | Vanilla statistics |
| Pantry (green) | Foods eaten | Vanilla statistics |
| Breeder's album (yellow) | Animal species bred | Needs new tracking |
| Possible later | Biomes visited, fish caught, potions brewed, structures found | Advancements or new tracking |

### Cards
- A found card shows the mob or food picture, the count (for example kills), and a short note. A card not yet found shows a dark silhouette, so the player sees what is left to collect.
- Cheap art: vanilla spawn egg icons and item textures for the first version. Later, a rendered mob model on the card.
- Pages as a grid, 8 to 12 cards per page, with page turn buttons and a progress counter (for example 23 of 41).
- The mob and food lists are read from the game registries, so mobs added by other mods can appear automatically.

### Three possible scopes (smallest first)
1. **Screen only.** A key opens the album screen. No new item, no server part, reads the vanilla statistics. A client-only mod, easy to install. Does not give physical cards.
2. **Album item.** An item you hold and right-click to open the screen. Same content as scope 1, but it is an object in the world and can be crafted, in different colours. Needs the server and client.
3. **Physical cards.** Cards are real items dropped on the first kill (or first time something is eaten or bred), which the player places in the album slots. Cards can be traded between players. This matches "collecting cards" best and is the largest effort, since the album becomes a container with slots, and there must be card art and an item for every mob.

Recommendation: build scope 1 first to prove the user interface and the data, then add the item (scope 2). Only add physical cards (scope 3) if the product owner wants trading and collecting as a game loop.

### Extra ideas (optional)
- A small reward when a page is completed, for example a cosmetic book colour or a title shown in the album.
- Per-player albums stored with the player (server side), so the contents survive a death.
- Tooltips with first date and total count.

## Open questions

1. Which scope: screen only, album item, or physical cards?
2. Client only (reads statistics) or server and client?
3. Which albums are wanted first?
4. Should cards be tradable between players?
5. Does "eaten" include potions and drinks, or only food items?
6. Single-player focus, or should it work well on servers too?

## Risks and effort

- Large effort. The main cost is the custom interface (grid, pages, scroll, tooltips) and art, not game logic.
- Interface code can change between Minecraft versions, so it should be kept separate and small.
- Per-species breeding needs new event tracking and would only count from the time the mod is installed.
- Statistics are only up to date after the server sends them, so the screen must request them when it opens.
- Scope 3 needs one card item per mob and food, which means a data-driven approach rather than hundreds of hand-registered items.
- Needs a research step first: how the vanilla statistics screen requests and shows data, how custom screens and item-opened screens are registered in 26.4.1, and whether Fabric API helps.
