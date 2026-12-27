package io.github.chrhe894.quietpets;

import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.feline.Cat;
import net.minecraft.world.entity.animal.feline.CatSoundVariant;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.animal.wolf.WolfSoundVariant;
import net.minecraft.world.phys.AABB;

/**
 * Decides whether a sound should be dropped because it is an ordinary vocalisation of a muted pet.
 *
 * The server sends pet sounds as a position, not as an entity. So the sound is matched to the nearest tamed cat or
 * wolf that is able to make that exact sound event, using the pet's own (data-driven) sound set.
 */
public final class PetSoundFilter {
	/** How far from the sound position a pet may be and still count as its source, in blocks. */
	private static final double MATCH_RADIUS = 2.0;

	private PetSoundFilter() {
	}

	public static boolean shouldSuppress(SoundInstance sound) {
		ClientLevel level = Minecraft.getInstance().level;
		if (level == null || sound.isRelative()) {
			return false;
		}

		Identifier id = sound.getIdentifier();
		double x = sound.getX();
		double y = sound.getY();
		double z = sound.getZ();
		AABB area = new AABB(x - MATCH_RADIUS, y - MATCH_RADIUS, z - MATCH_RADIUS, x + MATCH_RADIUS, y + MATCH_RADIUS, z + MATCH_RADIUS);

		TamableAnimal best = null;
		double bestDistance = MATCH_RADIUS * MATCH_RADIUS;
		for (Cat cat : level.getEntitiesOfClass(Cat.class, area)) {
			double d = cat.distanceToSqr(x, y, z);
			if (d <= bestDistance && cat.isTame() && isVocalSound(cat, id)) {
				best = cat;
				bestDistance = d;
			}
		}
		for (Wolf wolf : level.getEntitiesOfClass(Wolf.class, area)) {
			double d = wolf.distanceToSqr(x, y, z);
			if (d <= bestDistance && wolf.isTame() && isVocalSound(wolf, id)) {
				best = wolf;
				bestDistance = d;
			}
		}

		if (best != null && MuteState.isMuted(best)) {
			QuietPetsClient.LOGGER.debug("Muted {} from {}", id, best.getType().getDescriptionId());
			return true;
		}
		logNotMuted(level, id, area, x, y, z, best);
		return false;
	}

	/** Debug log only: explains why a cat or wolf sound was left audible. */
	private static void logNotMuted(ClientLevel level, Identifier id, AABB area, double x, double y, double z, TamableAnimal matched) {
		String path = id.getPath();
		if (!path.startsWith("entity.cat") && !path.startsWith("entity.wolf")) {
			return;
		}
		if (matched != null) {
			QuietPetsClient.LOGGER.debug("Not muted {}: matched a tamed {} that is not muted", id, matched.getType().getDescriptionId());
			return;
		}
		StringBuilder reason = new StringBuilder();
		for (TamableAnimal pet : level.getEntitiesOfClass(TamableAnimal.class, area)) {
			if (pet instanceof Cat || pet instanceof Wolf) {
				reason.append(String.format(" [%s tame=%s vocal=%s dist=%.2f]",
					pet.getType().getDescriptionId(), pet.isTame(), isVocalSound(pet, id), Math.sqrt(pet.distanceToSqr(x, y, z))));
			}
		}
		QuietPetsClient.LOGGER.debug("Not muted {}: no tamed vocal pet matched.{}", id, reason.length() == 0 ? " No cat or wolf within 2 blocks." : reason);
	}

	/**
	 * True if the sound is an ordinary vocalisation of this pet. Hurt, death, step, eat and other event sounds are never
	 * listed here, so they always stay audible.
	 */
	private static boolean isVocalSound(TamableAnimal pet, Identifier id) {
		if (pet instanceof Cat cat) {
			Holder<CatSoundVariant> variant = cat.get(DataComponents.CAT_SOUND_VARIANT);
			if (variant == null) {
				return false;
			}
			CatSoundVariant.CatSoundSet set = cat.isBaby() ? variant.value().babySounds() : variant.value().adultSounds();
			return matchesAny(id, set.ambientSound(), set.purrSound(), set.purreowSound());
		}
		if (pet instanceof Wolf wolf) {
			Holder<WolfSoundVariant> variant = wolf.get(DataComponents.WOLF_SOUND_VARIANT);
			if (variant == null) {
				return false;
			}
			WolfSoundVariant.WolfSoundSet set = wolf.isBaby() ? variant.value().babySounds() : variant.value().adultSounds();
			return matchesAny(id, set.ambientSound(), set.growlSound(), set.pantSound(), set.whineSound());
		}
		return false;
	}

	@SafeVarargs
	private static boolean matchesAny(Identifier id, Optional<Holder<SoundEvent>>... candidates) {
		for (Optional<Holder<SoundEvent>> candidate : candidates) {
			if (candidate.isPresent() && candidate.get().value().location().equals(id)) {
				return true;
			}
		}
		return false;
	}
}
