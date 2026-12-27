package io.github.chrhe894.nordicberries;

import io.github.chrhe894.nordicberries.registry.ModBlocks;
import io.github.chrhe894.nordicberries.registry.ModCreativeTabs;
import io.github.chrhe894.nordicberries.registry.ModItems;
import io.github.chrhe894.nordicberries.worldgen.ModWorldGen;
import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class NordicBerries implements ModInitializer {
	public static final String MOD_ID = "nordicberries";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		// Blocks must be registered before the items that reference them.
		ModBlocks.init();
		ModItems.init();
		ModCreativeTabs.init();
		ModWorldGen.init();
		LOGGER.debug("Nordic Berries loaded");
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
