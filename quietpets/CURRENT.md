# Quiet Pets: current work

## Focus

Milestone 5: global switches. The specification in [README.md](README.md) is the starting point.

## Status

| Item | Status |
|---|---|
| Specification | Updated with the approved decisions below |
| Gradle subproject | Created and listed in `settings.gradle`, builds |
| Milestone 1: skeleton | Done, tested |
| Milestone 2: sound filtering | Done, tested |
| Milestone 3: keybind and targeting | Done, tested |
| Milestone 4: saving mutes | Done, tested |
| Milestone 5: global switches | Built, not tested |
| Milestone 6: multiplayer test | Deferred by the product owner |

## Approved decisions

1. The key toggles mute directly. There is no menu.
2. Any tamed cat or wolf can be muted, including pets owned by other players. Muting only changes the local player's audio.
3. Per-pet muting plus global "all cats" and "all wolves" switches.
4. The damaged README passage was removed by the product owner.
5. The global switches can be changed both through a client command (such as `/quietpets cats off`) and in the config file.
6. Only tamed cats and wolves are affected. Wild animals are never muted.
7. The milestone list in [BACKLOG.md](BACKLOG.md) is approved. Milestone 6 (multiplayer test) is deferred and will be done later.
8. Cat hiss stays audible.
9. Wolf whine is suppressed, even though it can signal low health.
10. Targeting uses normal interaction range (about 3 blocks).
11. Baby cats and wolves are treated like adults, using their baby sound sets.
12. A pet is muted if its species switch is on, or if it was muted individually. When a species switch is on, G on a pet of that species shows a message and changes nothing, so individual choices are kept for when the switch goes off. (My choice, change if wrong.)
13. Command: `/quietpets` (status), `/quietpets cats on|off`, `/quietpets wolves on|off`, `/quietpets reload` (re-read the config file).

## Open questions

None.

## Research

Done for the sound system. Findings are in [BACKLOG.md](BACKLOG.md) under "Research findings".

## How to test Milestone 5

1. Run `./run.sh quietpets` with at least one cat and one wolf nearby (tamed).
2. `/quietpets` shows the status of both switches and how many pets are muted individually.
3. `/quietpets cats on`: every tamed cat goes silent, wolves are unaffected. `/quietpets cats off` brings them back.
4. Same for `/quietpets wolves on|off`.
5. With `cats on`, press G on a cat. The action bar says all cats are muted and nothing else changes.
6. Mute one cat individually with G, then run `/quietpets cats on` and `/quietpets cats off`. That cat should still be muted.
7. Restart the game. The switches should keep their value (see `quietpets/run/config/quietpets.json`: `muteAllCats`, `muteAllWolves`).
8. Edit the file by hand (for example set `muteAllWolves` to true), run `/quietpets reload`, and check that the status and the sounds change.
9. Tab completion should offer `cats`, `wolves` and `reload`, then `on` and `off`.

## Next step

Test Milestone 5. Then the planned milestones are done except the deferred multiplayer test (Milestone 6).
