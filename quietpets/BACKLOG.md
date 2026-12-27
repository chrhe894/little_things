# Quiet Pets: backlog

Milestones approved by the product owner.

1. **Skeleton.** Add the `quietpets` subproject, client-only entrypoint, empty mod launches. Done.
2. **Sound filtering.** Identify ambient cat and wolf sounds and suppress them for the local player. Test with a hard-coded mute first. Done.
3. **Targeting and keybind.** Rebindable key (default G), look at the nearest tamed cat or wolf, toggle its mute, show status. Done.
4. **Mute storage.** Per pet mute state saved in a client config file, kept across restarts. Done.
5. **Global switches.** "All cats" and "all wolves" switches, changed by a client command and in the config file. Done.
6. **Multiplayer test.** Verify on a dedicated server that other players are unaffected. Deferred by the product owner, to be done later.

## Proposed

Not approved.

- Shift+G toggles the whole species of the pet under the crosshair, so many pets can be muted without typing a command.
- Remove UUIDs of pets that no longer exist from the config file.
- Optional per-sound choices, for example keeping the wolf whine audible.
- Mod icon.

## Research findings (Minecraft 26.4.1 sources and Fabric API 0.170.1)

Verified by reading the decompiled 26.4.1 sources and the Fabric API jars.

### How pet sounds reach the client

- `Mob.baseTick` calls `playAmbientSound` at random intervals on the server. `Mob.makeSound` calls `Entity.playSound`, which calls `level.playSound(null, x, y, z, ...)`.
- That sends a `ClientboundSoundPacket` that carries a **position, not an entity**. The client handler is `ClientPacketListener.handleSoundEvent`, then `ClientLevel.playSeededSound`, then a `SimpleSoundInstance` with only x, y, z and the sound event.
- Cat purring, begging, hissing and eating, and the wolf step and shake sounds, use the same position-only path.
- A second path, `ClientboundSoundEntityPacket` and `EntityBoundSoundInstance`, carries the entity. Cat and wolf code does not use it for their vocal sounds (checked in `Cat`, `Wolf`, `Mob`, `Entity`).

Consequence: the client has to match each sound to a pet by position. There is no way to read the source entity from the sound.

### Where to hook in

- Fabric API has no event for filtering sounds (`fabric-sound-api-v1` only has `FabricSoundInstance`, which is about audio streams). A **mixin is required**.
- Best injection points: `SoundManager.play(SoundInstance)` and `SoundManager.playDelayed(SoundInstance, int)`. `ClientLevel` uses `playDelayed` for sounds more than 10 blocks away, so both are needed. Filtering there happens at the moment the sound arrives, when pet positions are closest to the sound position.
- `SoundEngine.play` is called again when a delayed sound becomes due, so filtering there would match against pet positions that have moved.
- `SoundInstance` offers `getIdentifier()` (the sound event ID) and `getX/Y/Z()`, which is all the matching needs.
- Cancelling `play` means returning `SoundEngine.PlayResult.NOT_STARTED`. The delayed variant returns `void`.

### Telling vocal sounds from important sounds

- Sound events are **data-driven per variant**: `CatSoundVariant` and `WolfSoundVariant` (with separate adult and baby sets, and datapack or modded variants possible). A hard-coded list of sound IDs would miss variants.
- Robust approach: for each nearby tamed pet, read its sound set and build the suppress list from it:
  - Cat `CatSoundSet`: suppress `ambientSound`, `purrSound`, `purreowSound`. Keep `hurtSound`, `deathSound`, `eatSound`. Open: `hissSound`.
  - Wolf `WolfSoundSet`: suppress `ambientSound`, `growlSound`, `pantSound`, `whineSound`. Keep `hurtSound`, `deathSound`, `stepSound`. The shake, armor crack and armor damage sounds are fixed events and stay audible.
- The sound set is reachable through public API: `pet.get(DataComponents.CAT_SOUND_VARIANT)` and `pet.get(DataComponents.WOLF_SOUND_VARIANT)`, plus `isBaby()` to choose the baby or adult set. The variant is synced entity data, so it is available on the client.
- `TamableAnimal.isTame()` is available on the client, so "tamed only" can be checked.

### Matching a sound to a pet

- The sound position is the pet's exact position on the server at that tick. The client position of the pet can lag slightly, so matching should use a small tolerance (about 2 blocks, to be tuned in testing) and choose the nearest tamed cat or wolf whose sound set contains that sound event.
- Failure case: two pets of the same kind within the tolerance, one muted and one not. The nearest wins, so the wrong one is sometimes affected. This is acceptable for the first version.
- Different sound variants help: a sound is only matched to pets that can actually make that sound.

### Keybind, targeting, command

- `fabric-key-mapping-api-v1` provides `KeyMappingHelper` for a rebindable key (default G).
- Targeting: `Minecraft.crosshairPickEntity` is the entity under the crosshair, limited to normal interaction range (about 3 blocks in survival, 5 in creative). A longer range would need a custom ray cast (`ProjectileUtil.getEntityHitResult` exists).
- `fabric-command-api-v2` provides client-side commands for `/quietpets cats mute|unmute`.

## Remaining risks

- The sound-to-pet matching is a heuristic, as described above.
- A pet outside the loaded client area has no entity on the client, so its sounds cannot be matched. This is not a problem in practice, because the sound is also too far away to hear.
- The exact mixin signature must be confirmed when writing the code, and the mixin must be tested in a real world (single-player only for now).

## Decisions (answered)

1. Cat hiss stays audible.
2. Wolf whine is suppressed.
3. Targeting range is normal interaction range, about 3 blocks.
4. Baby animals are treated like adults.
