package io.github.chrhe894.cardalbums.network;

import io.github.chrhe894.cardalbums.CardAlbums;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/**
 * Client to server: something was done in the album screen.
 *
 * @param offhand true when the album is in the off hand, false for the main hand
 * @param action  {@link #PUT_IN_ALL} or {@link #TAKE_OUT}
 * @param card    the card key for {@link #TAKE_OUT}, empty otherwise
 */
public record AlbumActionPayload(boolean offhand, int action, String card) implements CustomPacketPayload {
	/** Put every card of this album from the inventory into it. */
	public static final int PUT_IN_ALL = 0;
	/** Take one card out of the album, into the inventory. */
	public static final int TAKE_OUT = 1;

	public static final CustomPacketPayload.Type<AlbumActionPayload> TYPE =
		new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(CardAlbums.MOD_ID, "album_action"));
	public static final StreamCodec<RegistryFriendlyByteBuf, AlbumActionPayload> CODEC = StreamCodec.composite(
		ByteBufCodecs.BOOL, AlbumActionPayload::offhand,
		ByteBufCodecs.VAR_INT, AlbumActionPayload::action,
		ByteBufCodecs.STRING_UTF8, AlbumActionPayload::card,
		AlbumActionPayload::new
	);

	@Override
	public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
