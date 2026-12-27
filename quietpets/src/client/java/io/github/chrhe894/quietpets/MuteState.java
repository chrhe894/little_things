package io.github.chrhe894.quietpets;

import java.util.UUID;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.feline.Cat;
import net.minecraft.world.entity.animal.wolf.Wolf;

/**
 * Which pets the local player has muted. Pets are unmuted by default.
 * A pet is muted if its whole species is switched off, or if it was muted individually (by entity UUID).
 * Changes are saved to the config file straight away.
 */
public final class MuteState {
	private MuteState() {
	}

	public static boolean isMuted(Entity pet) {
		return isSpeciesMuted(pet) || QuietPetsConfig.get().mutedPets.contains(pet.getUUID());
	}

	/** True if the "all cats" or "all wolves" switch covers this pet. */
	public static boolean isSpeciesMuted(Entity pet) {
		QuietPetsConfig config = QuietPetsConfig.get();
		return (pet instanceof Cat && config.muteAllCats) || (pet instanceof Wolf && config.muteAllWolves);
	}

	/** Flips the individual mute state of a pet, saves it, and returns the new state (true = muted). */
	public static boolean toggle(Entity pet) {
		UUID id = pet.getUUID();
		boolean nowMuted = !QuietPetsConfig.get().mutedPets.remove(id);
		if (nowMuted) {
			QuietPetsConfig.get().mutedPets.add(id);
		}
		QuietPetsConfig.save();
		return nowMuted;
	}

	public static void setAllCatsMuted(boolean muted) {
		QuietPetsConfig.get().muteAllCats = muted;
		QuietPetsConfig.save();
	}

	public static void setAllWolvesMuted(boolean muted) {
		QuietPetsConfig.get().muteAllWolves = muted;
		QuietPetsConfig.save();
	}
}
