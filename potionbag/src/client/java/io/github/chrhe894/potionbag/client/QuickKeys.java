package io.github.chrhe894.potionbag.client;

import com.mojang.blaze3d.platform.InputConstants;
import io.github.chrhe894.potionbag.PotionBag;
import io.github.chrhe894.potionbag.network.QuickAction;
import io.github.chrhe894.potionbag.network.QuickUsePayload;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;

/** The rebindable keys for quick drink (default V) and quick throw (default B). The server does the work. */
public final class QuickKeys {
	private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(PotionBag.id("potion_bag"));
	private static final KeyMapping QUICK_DRINK = new KeyMapping("key.potionbag.quick_drink", InputConstants.KEY_V, CATEGORY);
	private static final KeyMapping QUICK_THROW = new KeyMapping("key.potionbag.quick_throw", InputConstants.KEY_B, CATEGORY);

	private QuickKeys() {
	}

	public static void init() {
		KeyMappingHelper.registerKeyMapping(QUICK_DRINK);
		KeyMappingHelper.registerKeyMapping(QUICK_THROW);
		ClientTickEvents.END_CLIENT_TICK.register(QuickKeys::onEndTick);
	}

	private static void onEndTick(Minecraft minecraft) {
		while (QUICK_DRINK.consumeClick()) {
			send(minecraft, QuickAction.DRINK);
		}
		while (QUICK_THROW.consumeClick()) {
			send(minecraft, QuickAction.THROW);
		}
	}

	private static void send(Minecraft minecraft, QuickAction action) {
		if (minecraft.player != null) {
			ClientPlayNetworking.send(new QuickUsePayload(action.id()));
		}
	}
}
