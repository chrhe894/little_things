package io.github.chrhe894.potionbag.effect;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.InstantaneousMobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/**
 * Instant effect of the milk potion: removes every active effect from the target, good and bad, like a milk bucket.
 * Because it is a normal potion effect, the drinkable, splash and lingering potions all work with the vanilla items.
 *
 * Vanilla has no sound for clearing effects (a milk bucket only plays the drinking sound), so this plays the sound of a
 * finished villager cure, but only when at least one effect was really removed.
 */
public class MilkMobEffect extends InstantaneousMobEffect {
	/** White, so the potion liquid and the particles look like milk. */
	private static final int COLOR = 0xFFFFFF;

	/** The sound played when effects are cleared. Change here to try another one. */
	private static final SoundEvent CLEARED_SOUND = SoundEvents.ZOMBIE_VILLAGER_CONVERTED;
	private static final float CLEARED_VOLUME = 0.8F;
	private static final float CLEARED_PITCH = 1.0F;

	public MilkMobEffect() {
		super(MobEffectCategory.NEUTRAL, COLOR);
	}

	@Override
	public boolean applyEffectTick(ServerLevel level, LivingEntity target, int amplification) {
		if (target.removeAllEffects()) {
			// A null "except" player makes everyone hear it, including the target when it is a player.
			SoundSource source = target instanceof Player ? SoundSource.PLAYERS : SoundSource.NEUTRAL;
			level.playSound(null, target.getX(), target.getY(), target.getZ(), CLEARED_SOUND, source, CLEARED_VOLUME, CLEARED_PITCH);
		}
		return true;
	}
}
