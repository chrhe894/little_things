# Standing Mirror (specification)

Status: specification, updated after the product owner's second round of answers. Not yet approved as a plan.

## Idea

A freestanding mirror (a cheval glass) that shows the player's own reflection, in a dimmed, smooth and larger form than the blocky game picture, as a "real" look at your character.

## Direction change

The first idea in `ideas.md` was a mirror that **rotates and redirects light**. The product owner has put that on hold and wants to find out whether a **mirror that shows your reflection** is possible, perhaps by using what the front camera view (F5) does. The light beam notes are kept at the end, so nothing is lost.

## Product owner decisions (second round)

1. The mirror only shows you when you are **near it, about 1 to 4 blocks**. The background becomes **very dim**, even dark behind the player, like the view in a photo booth.
2. Fun detail: after eating **blueberries** (from Nordic Berries), the player's lips and mouth get a dark blue tone in the mirror.
3. Later feature, the **photo booth**: other players can be seen in the mirror too.

These decisions make the in-world reflection (level 2 below) the main goal. The limit of 4 blocks and the dark background remove most of its cost and risk.

## What was checked in the 26.4.1 sources

- The game has three camera views: first person, third person from behind, and third person from the front. The front view is a normal camera placed in front of the player, with a "mirrored" flag that only changes how the camera is placed.
- The game renders **one camera per frame** into the screen. The front view is that one camera moved, not a second picture. So it cannot show your back view and your front view at the same time.
- The game has **offscreen render targets** (`TextureTarget`), which is what a reflection picture in the world would be drawn into.
- The game can draw an entity inside a screen (this is how the player appears in the inventory). The method exists in the inventory screen code and can be called from a mod's own screen.
- Not yet checked: drawing an entity into an offscreen target from a different camera position, and drawing a second view of the world. Those need deeper reading of the new render pipeline, and a short test program (a "spike").

## What is and is not possible

| Level | What the player sees | How | Effort | Risk |
|---|---|---|---|---|
| **0 Selfie view** | Use the mirror and the camera jumps to the front view, locked and zoomed, with a mirror frame and a dim tint over the picture. Use again to leave | switch the camera type, add an overlay | Small | Low |
| **1 Mirror screen** | Use the mirror and a screen opens with your character drawn large and smooth, turning with the mouse, in a dim glass frame. Armor, held item and effects are shown | the game's own way of drawing an entity in a screen | Small to medium | Low |
| **2 Entity reflection in the world** | The mirror block shows your character, and other nearby players and mobs, moving in real time. No terrain, only the entities, on a dark glass background. This is a dimmed reflection | draw the entities from a mirrored virtual camera into an offscreen target and put that picture on the mirror face with a block renderer | Medium to large | Medium. Needs a spike first |
| **3 Full reflection** | The whole world, mirrored, in real time | render the world a second time from a mirrored camera for every mirror | Very large | High. Slow, breaks with every game update, and no Fabric API helps |

**Recommendation (updated):** the product owner's decisions fit level 2 well, because only the entities near the mirror are drawn, in front of a dark background, and only when the player is within 4 blocks. Do it as a time-boxed experiment first (see below). **Level 1 (the mirror screen) is the fallback** if the experiment fails, and the front camera view from level 0 is a cheap extra. Do not plan level 3.

## How the photo-booth mirror works

- **Active only when the player stands in front of the mirror, within 4 blocks.** Farther away, the mirror is just a dark glass block, so there is no cost.
- **Fade with distance:** the reflection is faint at 4 blocks and clearer at 1 block ("go near it and the picture appears").
- **Background:** a very dark gradient with a soft glow behind the player's silhouette, so the character is the only thing that stands out. No terrain is drawn, which is also what makes it cheap.
- **Dimmed look:** the character is drawn slightly darker and with a cool glass tint, as in a reflection in old dark glass.
- **Smooth and larger:** drawn at the mirror's own resolution with smooth lighting and a soft shadow, not as the blocky game picture.
- **Only one mirror is active at a time**, the nearest one in front of the player.

## Blueberry lips (a small Nordic Berries link)

- After the player eats **blueberries**, the mouth in the reflection gets a dark blue tone that fades away after a few minutes.
- The mod draws the reflection from a **copy of the player's skin**, so the mouth can be tinted in the copy without touching the real skin or what other players see.
- The mouth sits in the face part of the skin (the 8 by 8 pixels of the front of the head). Skins differ, so the tint is a soft blend on a few pixels around the usual mouth position, not exact.
- The mirror must know that blueberries were eaten. Nordic Berries is a separate mod, so the link must be loose: the mirror looks for the item `nordicberries:blueberries` being eaten and does nothing when that mod is not installed. How to detect the eating on the client is still to be checked.
- Other berries can use the same idea later, for example red lips from lingonberries.

## Photo booth: other players (later)

- Other players that stand in front of the mirror (within the same 4 blocks) are drawn next to you, each with their own skin, armor and held item, so friends can look at themselves together.
- It uses the same drawing as one player, repeated. The cost grows with the number of players, so a limit (for example 4) is needed.
- Not part of the first version.

## What "real looks" can and cannot mean

- A player skin is **64 by 64 pixels** and the body is made of boxes. No filter can add detail that is not in the picture. Nothing can turn the character into a realistic person.
- What can be improved: drawing at a high resolution (so the edges are crisp and not blocky on screen), smoothing the texture and the lighting, a soft shadow, a dim glass tint, a subtle vignette and a bit of glow. That makes the same character look polished.
- Showing the player's own **real picture** (a photo) is possible only if the player supplies it as a file. It is not recommended: privacy, and no reason for a game mod to handle photos.
- AI upscaling of skins would need a separate model and is not realistic for a small mod.

## Proposed first version

1. **The experiment (level 2)** with the photo-booth rules above, first for one player.
2. If it works: the block, the dark background, the distance fade, and the dimmed look. Then the blueberry lips.
3. If it does not work: the mirror screen (level 1), a large smooth character on a dark background, opened with a right-click on the mirror, with the same look and the blueberry lips.

The block is the **Standing Mirror**, a tall two-block furniture block with a wooden frame, placed facing the player and rotatable when placed. It has a crafting recipe (planks and glass or iron, to be decided). Because it is a new block, the mod must be installed on the server and the client.

## The experiment for level 2

A time-boxed test of about a day, with these conditions for continuing:

1. A test block draws a single entity (the player) into an offscreen target from a mirrored camera, only while the player is within 4 blocks, and shows it on a quad in front of a dark background.
2. The cost per frame is below about 10 percent in a normal scene.
3. It works with other mods' skins and with armor and held items.
4. The code uses only a few game classes and stays small enough to repair after a game update.

If any of the four fails, level 2 stops and level 1 is the final mirror.

## Parked: the light beam idea

Kept for later, from the first discussion:

- A mirror that is rotated and redirects sunlight. The sun's direction is known from the time of day, and a beam can be traced through the world block by block with a limit on the number of reflections and the length.
- A mirror that stands upright reflects the sun's downward angle straight into the ground, so the mirror also needs a tilt, not only a rotation.
- Real light in the game exists only in whole blocks. To light a place, invisible vanilla light blocks would have to be placed and removed, or a puzzle target block could react to the beam.
- Possible uses: carrying daylight into a cave, a puzzle with targets and redstone, crops that grow under a reflected beam.
- It can be drawn with particles first and with a proper beam renderer later. It is a separate, later mod.

## Open questions

1. Is the plan right: the experiment for the photo-booth mirror first, and the mirror screen as the fallback?
2. How long should the blue lips last (a few minutes of real time, or until the next meal)?
3. The mirror block needs the mod on the server too. Is that acceptable, or should it work with only the client mod?
4. Name: Standing Mirror, Cheval Mirror, Looking Glass, or Photo Booth Mirror?
5. Should the mirror also be dim in daylight, or only in dark rooms? (Proposed: always the same dark photo-booth look.)

## Risks and effort

- Level 0 and 1 are small and safe.
- Level 2 depends on the render pipeline, which is new and changes between versions. It might not work, and that is why it is a time-boxed experiment.
- Level 3 is not recommended.
