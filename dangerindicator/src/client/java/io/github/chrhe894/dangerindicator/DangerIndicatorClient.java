package io.github.chrhe894.dangerindicator;

import io.github.chrhe894.dangerindicator.bar.DangerBarElement;
import io.github.chrhe894.dangerindicator.bar.DangerState;
import io.github.chrhe894.dangerindicator.command.DangerCommand;
import io.github.chrhe894.dangerindicator.snapshot.DangerUpdater;
import io.github.chrhe894.dangerindicator.snapshot.HomeTracker;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DangerIndicatorClient implements ClientModInitializer {
	public static final String MOD_ID = "dangerindicator";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
	private static final HomeTracker HOME = new HomeTracker();

	/** The home tracker, shared with the packet mixin. */
	public static HomeTracker home() {
		return HOME;
	}

	@Override
	public void onInitializeClient() {
		HOME.init();
		DangerState state = new DangerState();

		// The bar is drawn right after the vanilla boss bars, so it sits under them.
		HudElementRegistry.attachElementAfter(
			VanillaHudElements.BOSS_BAR, Identifier.fromNamespaceAndPath(MOD_ID, "danger_bar"), new DangerBarElement(state)
		);
		ClientTickEvents.END_CLIENT_TICK.register(minecraft -> state.tick());

		DangerUpdater updater = new DangerUpdater(state);
		ClientTickEvents.END_CLIENT_TICK.register(updater::tick);
		DangerKeys.init(state);
		DangerCommand.init(state, updater);
		LOGGER.debug("Danger Indicator loaded");
	}
}
