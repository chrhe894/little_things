# Danger Indicator

A bar on the screen that shows how dangerous the situation is, mainly for new players and for hardcore worlds. It sits under the boss bars. Green is safe, red is danger, and the length of the bar grows with the danger. There is no number and no text, so the player learns what makes the situation safer by watching how the bar changes when they do something about it: put on armor, light up the area, make a weapon.

This mod runs only on the client, so it works on any server and needs nothing on the server.

The full specification, with the scoring model, the scenarios, the protections and the reasoning, is in [`../ideas/danger_indicator.md`](../ideas/danger_indicator.md). Current work is in [CURRENT.md](CURRENT.md), planned work in [BACKLOG.md](BACKLOG.md).

## Requirements (approved by the product owner)

- The bar is placed **directly under the other indicators** such as the ender dragon and wither bars.
- Green is safe, red is danger, on a scale from 1 to 100 that is kept inside the mod. **No number and no text** on the bar.
- It starts from a **background danger** of the place and the time, and **protection lowers it**: armor, weapon, bow, shield, light, a closed base, food and the right kit for the Nether. The bar must fall when the player does the right thing.
- **Health and hunger are part of every situation:** they make every hazard count more and set a floor under the bar.
- It only uses what the player could **see or hear**. Many hostile mob sounds raise the danger.
- After death a list of the factors that led to it is written in chat, including the missing protection.
- It uses the product owner's own hardcore rules.

## Suggestions and ideas

Proposals only, not approved requirements.

- An optional pattern on the bar for players who cannot tell colors apart.
- A server version that knows exactly which mob targets the player, if wanted later.
