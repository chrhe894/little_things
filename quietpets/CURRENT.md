# Quiet Pets: current work

## Focus

Milestone 1: skeleton. The specification in [README.md](README.md) is the starting point.

## Status

| Item | Status |
|---|---|
| Specification | Updated with the approved decisions below |
| Gradle subproject | Created and listed in `settings.gradle`, builds |
| Milestone 1: skeleton | Built, launch not yet tested by the product owner |
| Milestones 2 to 5 | Not started |

## Approved decisions

1. The key toggles mute directly. There is no menu.
2. Any tamed cat or wolf can be muted, including pets owned by other players. Muting only changes the local player's audio.
3. Per-pet muting plus global "all cats" and "all wolves" switches.
4. The damaged README passage was removed by the product owner.
5. The global switches can be changed both through a client command (such as `/quietpets cats off`) and in the config file.
6. Only tamed cats and wolves are affected. Wild animals are never muted.
7. The milestone list in [BACKLOG.md](BACKLOG.md) is approved. Milestone 6 (multiplayer test) is deferred and will be done later.

## Open questions

None.

## Next step

Milestone 1 (skeleton). Then verify the sound API against the 26.4.1 sources before writing any sound code (see the risks in BACKLOG.md).
