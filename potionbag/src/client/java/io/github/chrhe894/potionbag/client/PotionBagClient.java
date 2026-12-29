package io.github.chrhe894.potionbag.client;

import io.github.chrhe894.potionbag.item.PotionBagTooltip;
import io.github.chrhe894.potionbag.menu.PotionBagMenu;
import io.github.chrhe894.potionbag.network.BagContentsPayload;
import io.github.chrhe894.potionbag.registry.ModMenus;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.ClientTooltipComponentCallback;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.core.WritableRegistry;

public class PotionBagClient implements ClientModInitializer {
	@SuppressWarnings("unchecked")
	@Override
	public void onInitializeClient() {
		MenuScreens.register(
			(WritableRegistry<MenuScreens.ScreenConstructor<?, ?>>) BuiltInClientRegistries.MENU_SCREEN, ModMenus.POTION_BAG, PotionBagScreen::new
		);

		QuickKeys.init();

		// The potion grid in the bag's tooltip.
		ClientTooltipComponentCallback.EVENT.register(
			component -> component instanceof PotionBagTooltip tooltip ? new ClientPotionBagTooltip(tooltip.contents()) : null
		);

		// The server sends the new bag contents and held pile after every change in the open screen.
		ClientPlayNetworking.registerGlobalReceiver(BagContentsPayload.TYPE, (payload, context) -> {
			if (context.player().containerMenu instanceof PotionBagMenu menu && menu.containerId == payload.containerId()) {
				menu.setState(payload.contents(), payload.held().orElse(null));
			}
		});
	}
}
