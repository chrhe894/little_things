# Quiet Pets: backlog

Milestones approved by the product owner.

1. **Skeleton.** Add the `quietpets` subproject, client-only entrypoint, empty mod launches.
2. **Sound filtering.** Identify ambient cat and wolf sounds and suppress them for the local player. Test with a hard-coded mute first.
3. **Targeting and keybind.** Rebindable key (default G), look at the nearest tamed cat or wolf, toggle its mute, show status.
4. **Mute storage.** Per pet mute state saved in a client config file, kept across restarts.
5. **Global switches.** "All cats" and "all wolves" switches, changed by a client command and in the config file.
6. **Multiplayer test.** Verify on a dedicated server that other players are unaffected. Deferred by the product owner, to be done later.

## Technical risks

- Many entity sounds arrive as a position, not an entity. The mod may need to match a sound to the nearest cat or wolf. This works for a pet next to the player and is less reliable when several animals are close together.
- Which sound events count as ordinary vocalisations needs to be checked in the 26.4.1 sources (for example ambient, purr, beg, whine, growl) and separated from hurt and death sounds.
- The hook into the sound system is probably a mixin. Verify the exact class and method before using it.
- Stable identification of a pet: its UUID. No owner check is needed.
