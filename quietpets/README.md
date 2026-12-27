# Quiet Pets — Initial Feature Specification

## Purpose
Allow players to locally mute annoying sounds from tamed cats and wolves, their own or other players', without affecting other players.

## Interaction
- Add a configurable keyboard shortcut (default: G).
- When the player looks at a nearby tamed cat or wolf and presses the shortcut, toggle its mute on or off.
- Show the new mute status (for example in the action bar).
- Any tamed cat or wolf can be muted, including pets owned by other players. Muting is local to the player who does it.
- Provide global switches for "all cats" and "all wolves" in addition to per-pet muting.

## Behaviour
- Muting affects only the local player's audio.
- Other players continue hearing the pet normally.
- Store mute preferences per player and per pet.
- Preserve settings across world reloads and game restarts.
- Do not affect other game sounds## Sound handling — revised

Suppress only the selected pet's ordinary, non-essential vocal sounds for the local player.

**Suppress:**
- Cat meowing and purring.
- Wolf barking and whining.
- Other ordinary idle vocalisations, where applicable.

**Always preserve:**
- Hurt and damage sounds.
- Death sounds.
- Sounds that communicate important gameplay events.
- Footsteps and movement sounds.

The sound filtering must distinguish between ordinary vocalisations and important event sounds. Do not mute all sounds originating from a cat or wolf.

Other players must continue hearing all pet sounds normally.

## Development requirements
- Verify actual Minecraft and Fabric APIs before implementation.
- Keep the implementation independent of Nordic Berries.
- Test in single-player and multiplayer.
- Avoid modifying vanilla pet behaviour.
- Build and test after each implementation milestone.

## Suggestions and ideas

Proposals only, not approved requirements. Planned work is in [BACKLOG.md](BACKLOG.md) and current status in [CURRENT.md](CURRENT.md).

- Use a plain key toggle instead of a menu: look at the pet, press the key, show "Muted" or "Unmuted" in the action bar.
- Optional global switches for "all my cats" and "all my wolves".
- Keep hurt and death sounds audible so the player still hears when a pet is in danger.
- Shift+G to toggle a whole species from the crosshair.
