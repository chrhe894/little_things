package io.github.chrhe894.cardalbums.card;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/**
 * Cards put into albums, as card keys, at most one of each kind. Used for the player's placed cards. It never changes in place;
 * every change makes a new value, as item components must.
 */
public record AlbumContents(List<String> cards) {
	public static final AlbumContents EMPTY = new AlbumContents(List.of());
	public static final Codec<AlbumContents> CODEC = Codec.STRING.listOf().xmap(AlbumContents::new, AlbumContents::cards);
	public static final StreamCodec<ByteBuf, AlbumContents> STREAM_CODEC =
		ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()).map(AlbumContents::new, AlbumContents::cards);

	public AlbumContents {
		cards = List.copyOf(cards);
	}

	public boolean contains(CardId card) {
		return cards.contains(card.key());
	}

	public AlbumContents with(CardId card) {
		if (contains(card)) {
			return this;
		}
		List<String> list = new ArrayList<>(cards);
		list.add(card.key());
		return new AlbumContents(list);
	}

	public AlbumContents without(CardId card) {
		List<String> list = new ArrayList<>(cards);
		list.remove(card.key());
		return new AlbumContents(list);
	}

	/** The cards as card ids, skipping anything that is not a valid key. */
	public List<CardId> ids() {
		List<CardId> ids = new ArrayList<>();
		for (String key : cards) {
			CardId card = CardId.parse(key);
			if (card != null) {
				ids.add(card);
			}
		}
		return ids;
	}

	/** The number of cards of one album. */
	public long count(Album album) {
		return ids().stream().filter(card -> card.album() == album).count();
	}
}
