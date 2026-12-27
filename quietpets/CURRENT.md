# Quiet Pets: current work

## Focus

Milestones 1 to 5 are done and tested. Only the deferred multiplayer test (Milestone 6) remains.

## Status

| Item | Status |
|---|---|
| Specification | Updated with the approved decisions below |
| Gradle subproject | Created and listed in `settings.gradle`, builds |
| Milestone 1: skeleton | Done, tested |
| Milestone 2: sound filtering | Done, tested |
| Milestone 3: keybind and targeting | Done, tested |
| Milestone 4: saving mutes | Done, tested |
| Milestone 5: global switches | Done, tested |
| Milestone 6: multiplayer test | Deferred by the product owner |

## Approved decisions

1. The key toggles mute directly. There is no menu.
2. Any tamed cat or wolf can be muted, including pets owned by other players. Muting only changes the local player's audio.
3. Per-pet muting plus global "all cats" and "all wolves" switches.
4. The damaged README passage was removed by the product owner.
5. The global switches can be changed both through a client command (such as `/quietpets cats mute`) and in the config file.
6. Only tamed cats and wolves are affected. Wild animals are never muted.
7. The milestone list in [BACKLOG.md](BACKLOG.md) is approved. Milestone 6 (multiplayer test) is deferred and will be done later.
8. Cat hiss stays audible.
9. Wolf whine is suppressed, even though it can signal low health.
10. Targeting uses normal interaction range (about 3 blocks).
11. Baby cats and wolves are treated like adults, using their baby sound sets.
12. A pet is muted if its species switch is on, or if it was muted individually. When a species switch is on, G on a pet of that species shows a message and changes nothing, so individual choices are kept for when the switch goes off. (My choice, change if wrong.)
13. Command: `/quietpets` (status), `/quietpets cats mute|unmute`, `/quietpets wolves mute|unmute`, `/quietpets reload` (re-read the config file).

## Open questions

None.

## Research

Done for the sound system. Findings are in [BACKLOG.md](BACKLOG.md) under "Research findings".

## How to use

| Action | How |
|---|---|
| Mute or unmute one pet | Look at a tamed cat or wolf within interaction range and press G (rebindable under Options, Controls, Quiet Pets). The action bar shows the result |
| Mute or unmute all cats | `/quietpets cats mute` or `/quietpets cats unmute` |
| Mute or unmute all wolves | `/quietpets wolves mute` or `/quietpets wolves unmute` |
| Show settings | `/quietpets` |
| Re-read the config file | `/quietpets reload` |

Settings are saved in `config/quietpets.json` (`quietpets/run/config/quietpets.json` in the dev client): `muteAllCats`, `muteAllWolves` and `mutedPets` (UUIDs of individually muted pets).

Only idle vocal sounds of tamed pets are muted: cat meow, purr and purreow, and wolf ambient, growl, pant and whine. Hurt, death, step and eat sounds, the cat hiss and everything from wild animals stay audible.

## Logging

All informational messages from the mod use the debug level. In the dev client, debug lines go to `quietpets/run/logs/debug.log` and the console and `latest.log` stay quiet. Warnings (an unreadable or unwritable config file) are still shown normally.

Useful debug lines:
- `Muted <sound> from <pet>`: a sound was dropped.
- `Not muted <sound>: ...`: a cat or wolf sound was left audible, with the reason (no tamed pet matched, or the matched pet is not muted).

## Known limits

- The server sends pet sounds by position, so the mod matches each sound to the nearest tamed cat or wolf within 2 blocks that can make that sound. With several pets of the same kind packed together, the wrong one can occasionally be chosen.
- UUIDs of pets that no longer exist stay in the config file. This is harmless.
- The config file is a client preference file, shared by all accounts and worlds on the installation.
- The Milestone 6 multiplayer test has not been done. The mod only uses client-side hooks, so other players are not affected by design.

## Next step

Nothing is planned. See [BACKLOG.md](BACKLOG.md) for proposals.
