package io.github.chrhe894.quietpets;

import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class QuietPetsClient implements ClientModInitializer {
	public static final String MOD_ID = "quietpets";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitializeClient() {
		QuietPetsConfig.load();
		MuteKeybind.init();
		QuietPetsCommand.init();
		LOGGER.debug("Quiet Pets loaded");
	}
}
