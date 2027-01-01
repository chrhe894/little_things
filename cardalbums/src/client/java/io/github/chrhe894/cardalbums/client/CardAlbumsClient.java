package io.github.chrhe894.cardalbums.client;

import io.github.chrhe894.cardalbums.item.ClientHooks;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.Minecraft;

/** The client part: the album screen. */
public class CardAlbumsClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		CardIcons.init();
		ClientHooks.setAlbumOpener((album, hand) -> Minecraft.getInstance().gui.setScreen(new AlbumScreen(album, hand)));
	}
}
