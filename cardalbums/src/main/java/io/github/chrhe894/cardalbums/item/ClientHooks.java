package io.github.chrhe894.cardalbums.item;

import io.github.chrhe894.cardalbums.card.Album;
import java.util.function.BiConsumer;
import net.minecraft.world.InteractionHand;

/**
 * Lets common code ask the client to do something, without loading client classes on a server. The client part of the
 * mod sets the hooks when it starts.
 */
public final class ClientHooks {
	private static BiConsumer<Album, InteractionHand> albumOpener = (album, hand) -> {
	};

	private ClientHooks() {
	}

	public static void setAlbumOpener(BiConsumer<Album, InteractionHand> opener) {
		albumOpener = opener;
	}

	static void openAlbum(Album album, InteractionHand hand) {
		albumOpener.accept(album, hand);
	}
}
