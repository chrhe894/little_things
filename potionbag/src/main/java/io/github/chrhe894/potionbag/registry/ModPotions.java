package io.github.chrhe894.potionbag.registry;

import io.github.chrhe894.potionbag.PotionBag;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.alchemy.Potion;

public final class ModPotions {
	/**
	 * The milk potion. The effect is instant, so the duration is 1 tick, like vanilla instant health. The same potion is
	 * used by the drinkable, splash and lingering bottles. The recipes are in data/potionbag/recipe/brewing.
	 */
	public static final Holder<Potion> MILK = Registry.registerForHolder(
		BuiltInRegistries.POTION, PotionBag.id("milk"), new Potion("milk", new MobEffectInstance(ModEffects.MILK, 1))
	);

	private ModPotions() {
	}

	/** Forces the class to load so the potions are registered. */
	public static void init() {
	}
}
