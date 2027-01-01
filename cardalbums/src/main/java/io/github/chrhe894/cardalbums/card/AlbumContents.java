package io.github.chrhe894.cardalbums.card;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipProvider;

/**
 * The cards stored in one album, as card keys. An album holds at most one card of each kind. It never changes in place;
 * every change makes a new value, as item components must.
 */
public record AlbumContents(List<String> cards) implements TooltipProvider {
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

	@Override
	public void addToTooltip(Item.TooltipContext context, Consumer<Component> consumer, TooltipFlag flag, DataComponentGetter components) {
		consumer.accept(Component.translatable("item.cardalbums.album.count", cards.size()).withStyle(ChatFormatting.GRAY));
	}
}
