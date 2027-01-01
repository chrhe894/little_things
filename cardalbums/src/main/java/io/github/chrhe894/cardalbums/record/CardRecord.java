package io.github.chrhe894.cardalbums.record;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.chrhe894.cardalbums.card.CardId;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * What one player has collected. It never changes in place: every change makes a new record, as the Fabric attachment API
 * recommends.
 *
 * @param given the cards given so far (card keys, in the order they were found)
 * @param lost  the cards the player was carrying when they died, which may be given again
 */
public record CardRecord(List<String> given, List<String> lost) {
	public static final CardRecord EMPTY = new CardRecord(List.of(), List.of());

	public static final Codec<CardRecord> CODEC = RecordCodecBuilder.create(i -> i.group(
		Codec.STRING.listOf().optionalFieldOf("given", List.of()).forGetter(CardRecord::given),
		Codec.STRING.listOf().optionalFieldOf("lost", List.of()).forGetter(CardRecord::lost)
	).apply(i, CardRecord::new));

	public static final StreamCodec<ByteBuf, CardRecord> STREAM_CODEC = StreamCodec.composite(
		ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()), CardRecord::given,
		ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()), CardRecord::lost,
		CardRecord::new
	);

	public CardRecord {
		given = List.copyOf(given);
		lost = List.copyOf(lost);
	}

	public boolean hasBeenGiven(CardId card) {
		return given.contains(card.key());
	}

	public boolean isLost(CardId card) {
		return lost.contains(card.key());
	}

	/** True when the card should be given now: never given, or lost by dying. */
	public boolean canGive(CardId card) {
		return !hasBeenGiven(card) || isLost(card);
	}

	/** The record after the card has been given. */
	public CardRecord withGiven(CardId card) {
		Set<String> newGiven = new LinkedHashSet<>(given);
		newGiven.add(card.key());
		List<String> newLost = new ArrayList<>(lost);
		newLost.remove(card.key());
		return new CardRecord(List.copyOf(newGiven), newLost);
	}

	/** The record after the player died carrying these cards. */
	public CardRecord withLost(Iterable<CardId> cards) {
		Set<String> newLost = new LinkedHashSet<>(lost);
		for (CardId card : cards) {
			if (given.contains(card.key())) {
				newLost.add(card.key());
			}
		}
		return new CardRecord(given, List.copyOf(newLost));
	}
}
