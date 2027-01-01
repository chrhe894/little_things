# Card Albums
Collect a **card** for every kind of mob you kill and every food you eat, and keep the cards in book-like **albums**: the red **Bestiary** for mobs and the green **Pantry** for the 40 foods of "A Balanced Diet".
The full idea, the research and the decisions are in [`../ideas/collection_albums.md`](../ideas/collection_albums.md). Current work is in [CURRENT.md](CURRENT.md), planned work in [BACKLOG.md](BACKLOG.md).
## Requirements (approved by the product owner)
- A card is given the first time you kill a kind of mob or eat one of the 40 foods. It goes straight into the inventory (at your feet if it is full), with a sound and a message.
- Each card is given only once. If you die with loose cards in the inventory, those kinds can be given again by the next kill or meal.
- The cards you put in belong to you, not to the album item: every Bestiary you have shows the same cards. Albums are kept when you die and come back on respawn.
- Boss cards go only to the player who got the kill.
- The albums look like the vanilla book, red and green, and open like the Book and Quill: two pages, page-turn arrows. Every card has its own slot. An empty slot shows the name and a dark outline of what to look for.
- In the album a mob card shows the real mob as a 3D model, with the kill count from the vanilla statistics. A food card shows the food and the eat count.
- In the inventory a mob card shows the 3D mob too (the spawn egg in the hand and on the ground). A food card shows the food.
- Recipes (shapeless): Bestiary = book + red dye + bone, or book + red dye + paper. Pantry = book + green dye + wheat, or book + green dye + paper.
- Kills and meals before the mod was installed give no cards, but they are counted in the album.
## Technical rules
- The mod must be installed on both the server and the client. In single player one jar covers both.
- Single player first. The code stays safe for servers; the multiplayer test is deferred.
