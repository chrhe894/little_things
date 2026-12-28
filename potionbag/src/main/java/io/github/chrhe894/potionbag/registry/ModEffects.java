package io.github.chrhe894.potionbag.registry;

import io.github.chrhe894.potionbag.PotionBag;
import io.github.chrhe894.potionbag.effect.MilkMobEffect;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffect;

public final class ModEffects {
	/** Removes all effects from the target. */
	public static final Holder<MobEffect> MILK = Registry.registerForHolder(BuiltInRegistries.MOB_EFFECT, PotionBag.id("milk"), new MilkMobEffect());

	private ModEffects() {
	}

	/** Forces the class to load so the effects are registered. Must run before {@link ModPotions#init()}. */
	public static void init() {
	}
}
