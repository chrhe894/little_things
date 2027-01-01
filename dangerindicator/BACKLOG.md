# Danger Indicator: backlog

The milestones come from the specification, [`../ideas/danger_indicator.md`](../ideas/danger_indicator.md), where each one is described. The numbers there (risks, weights, thresholds) are starting points to be tuned while playing.

1. **Skeleton.** Done.
2. **The bar.** Done.
3. **The engine** (Milestone 2). Built and unit tested. Background, hazards and protection in plain classes that can be tested without the game. Health and hunger (vulnerability and floors), the readiness check for weapon, bow and shield, drowning, lava, void, and the gear score of armor and weapon.
4. **Falling** (Milestone 3). Built, not tested in game. The 7 by 7 columns within 3 blocks, down to 32 blocks, compared with the player's health. Checked every half second and every tick in the air.
5. **Light and darkness** (Milestone 4). Built, not tested in game. A sampled map of dark places for the cave, the night and the lit base, and the "house" effect.
6. **Mob perimeter** (Milestone 5). Built, not tested in game. Night and mob weights and closeness, lowered by armor and light. Phantoms counted when seen or heard.
7. **Special mobs** (Milestone 6). Built, not tested in game. Creeper (with blast protection), enderman, warden and ranged attackers.
8. **The Nether kit** (Milestone 7). Bow, gold armor, food, diamond armor in bastions and fortresses, and the bed risk.
9. **Home and the hardcore profile** (Milestone 8). Built, not tested in game. Home follows the "Respawn point set" message, with the world spawn as fallback.
10. **Sound awareness** (Milestone 9). Hostile mob sounds raise the danger, also through walls.
11. **Death recap** (Milestone 10). A list of the factors that led to the death, in chat, with the missing protection.
12. **Closed base** (Milestone 11). Built, not tested in game. The walkable area check, updated every 10 seconds, and the cheaper ring check.
13. **Settings, tuning and translations** (Milestone 12).

## Proposed

- A pattern on the bar for players who cannot tell colors apart.
- A mod icon, made like the other mods with `tools/generate_icons.js`.

## Known issues

- None.
