package io.github.chrhe894.cardalbums.record;

import io.github.chrhe894.cardalbums.CardAlbums;
import io.github.chrhe894.cardalbums.card.AlbumContents;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

/**
 * The card record of each player, stored with the player on the server. It is saved with the world and kept when the
 * player dies.
 */
public final class CardRecords {
	public static final AttachmentType<CardRecord> RECORD = AttachmentRegistry.create(
		Identifier.fromNamespaceAndPath(CardAlbums.MOD_ID, "record"),
		builder -> builder.persistent(CardRecord.CODEC).copyOnDeath().initializer(() -> CardRecord.EMPTY)
			// Sent to the player's own client only, so the album screen can show what has been found.
			.syncWith(CardRecord.STREAM_CODEC, AttachmentSyncPredicate.targetOnly())
	);

	/**
	 * The cards the player has put into albums, for both albums. They belong to the player, not to an album item: every
	 * Bestiary (or Pantry) the player opens shows the same cards, and they are safe when an album is lost or the player dies.
	 */
	public static final AttachmentType<AlbumContents> PLACED = AttachmentRegistry.create(
		Identifier.fromNamespaceAndPath(CardAlbums.MOD_ID, "placed"),
		builder -> builder.persistent(AlbumContents.CODEC).copyOnDeath().initializer(() -> AlbumContents.EMPTY)
			.syncWith(AlbumContents.STREAM_CODEC, AttachmentSyncPredicate.targetOnly())
	);

	private CardRecords() {
	}

	/** Loads the class, so the attachment type is registered while the mod starts. */
	public static void init() {
	}

	/** The record of any player, also the local player on the client (which gets its own record from the server). */
	public static CardRecord of(net.minecraft.world.entity.player.Player player) {
		return player.getAttachedOrElse(RECORD, CardRecord.EMPTY);
	}

	/** The cards the player has put into albums (also on the client, for the local player). */
	public static AlbumContents placed(net.minecraft.world.entity.player.Player player) {
		return player.getAttachedOrElse(PLACED, AlbumContents.EMPTY);
	}

	public static void setPlaced(ServerPlayer player, AlbumContents placed) {
		player.setAttached(PLACED, placed);
	}

	public static CardRecord get(ServerPlayer player) {
		return player.getAttachedOrCreate(RECORD);
	}

	public static void set(ServerPlayer player, CardRecord record) {
		player.setAttached(RECORD, record);
	}
}
