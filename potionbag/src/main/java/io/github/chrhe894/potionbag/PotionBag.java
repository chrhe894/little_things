package io.github.chrhe894.potionbag;

import io.github.chrhe894.potionbag.loot.MilkLoot;
import io.github.chrhe894.potionbag.network.BagNetworking;
import io.github.chrhe894.potionbag.network.QuickDrinking;
import io.github.chrhe894.potionbag.registry.ModComponents;
import io.github.chrhe894.potionbag.registry.ModCreativeTabs;
import io.github.chrhe894.potionbag.registry.ModEffects;
import io.github.chrhe894.potionbag.registry.ModItems;
import io.github.chrhe894.potionbag.registry.ModMenus;
import io.github.chrhe894.potionbag.registry.ModPotions;
import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class PotionBag implements ModInitializer {
	public static final String MOD_ID = "potionbag";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		// The effect must be registered before the potion that uses it.
		ModEffects.init();
		ModPotions.init();
		// Components must be registered before the items that use them.
		ModComponents.init();
		ModItems.init();
		ModMenus.init();
		MilkLoot.init();
		BagNetworking.init();
		QuickDrinking.init();
		ModCreativeTabs.init();
		LOGGER.debug("Potion Bag loaded");
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
