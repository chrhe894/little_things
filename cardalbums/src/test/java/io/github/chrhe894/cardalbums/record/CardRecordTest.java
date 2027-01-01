package io.github.chrhe894.cardalbums.record;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.chrhe894.cardalbums.card.Album;
import io.github.chrhe894.cardalbums.card.CardId;
import java.util.List;
import net.minecraft.resources.Identifier;
import org.junit.jupiter.api.Test;

class CardRecordTest {
	private static final CardId CREEPER = new CardId(Album.BESTIARY, Identifier.withDefaultNamespace("creeper"));
	private static final CardId APPLE = new CardId(Album.PANTRY, Identifier.withDefaultNamespace("apple"));

	@Test
	void keysRoundTrip() {
		assertEquals("bestiary/minecraft:creeper", CREEPER.key());
		assertEquals(CREEPER, CardId.parse(CREEPER.key()));
		assertEquals(null, CardId.parse("nonsense"));
		assertEquals(null, CardId.parse("shelf/minecraft:apple"));
	}

	@Test
	void givenOnlyOnce() {
		CardRecord r = CardRecord.EMPTY;
		assertTrue(r.canGive(CREEPER));
		r = r.withGiven(CREEPER);
		assertFalse(r.canGive(CREEPER));
		assertTrue(r.canGive(APPLE));
		assertEquals(1, r.withGiven(CREEPER).given().size());
	}

	@Test
	void lostByDyingCanBeGivenAgain() {
		CardRecord r = CardRecord.EMPTY.withGiven(CREEPER).withLost(List.of(CREEPER, APPLE));
		assertTrue(r.isLost(CREEPER));
		assertFalse(r.isLost(APPLE), "a card never given cannot be lost");
		assertTrue(r.canGive(CREEPER));
		r = r.withGiven(CREEPER);
		assertFalse(r.isLost(CREEPER));
		assertFalse(r.canGive(CREEPER));
	}
}
