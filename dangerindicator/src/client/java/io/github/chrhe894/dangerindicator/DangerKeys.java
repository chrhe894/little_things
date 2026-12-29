package io.github.chrhe894.dangerindicator;

import com.mojang.blaze3d.platform.InputConstants;
import io.github.chrhe894.dangerindicator.bar.DangerState;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;

/** The rebindable key (default J) that shows or hides the bar. */
public final class DangerKeys {
	private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(Identifier.fromNamespaceAndPath(DangerIndicatorClient.MOD_ID, "danger_indicator"));
	private static final KeyMapping TOGGLE_BAR = new KeyMapping("key.dangerindicator.toggle_bar", InputConstants.KEY_J, CATEGORY);

	private DangerKeys() {
	}

	public static void init(DangerState state) {
		KeyMappingHelper.registerKeyMapping(TOGGLE_BAR);
		ClientTickEvents.END_CLIENT_TICK.register(minecraft -> {
			while (TOGGLE_BAR.consumeClick()) {
				state.toggleVisible();
			}
		});
	}
}
