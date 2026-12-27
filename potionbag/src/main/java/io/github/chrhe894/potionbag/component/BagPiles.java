package io.github.chrhe894.potionbag.component;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import org.jspecify.annotations.Nullable;

/**
 * The rules for moving potion piles in the bag screen, like moving stacks in a chest with the cursor.
 *
 * The cursor can hold a "held pile" of up to {@link PotionBagContents#MAX_PER_SLOT} identical potions. This cannot be a
 * real item stack (potions stack to 1), so it is kept as a template next to the bag contents. All methods are pure:
 * they return a new {@link State} and never change the old one. A result equal to the input means nothing happened.
 *
 * The bag keeps its piles in a compact list, so putting a pile on an empty cell places it after the last pile.
 */
public final class BagPiles {
	private BagPiles() {
	}

	/** The bag contents together with the pile held on the cursor (null if none). */
	public record State(PotionBagContents contents, @Nullable ItemStackTemplate held) {
	}

	/** True if both piles hold the same potion (same item and same data). */
	public static boolean same(ItemStackTemplate a, ItemStackTemplate b) {
		return ItemStack.isSameItemSameComponents(PotionBagContents.potionOf(a), PotionBagContents.potionOf(b));
	}

	private static boolean validCell(int cell) {
		return cell >= 0 && cell < PotionBagContents.MAX_SLOTS;
	}

	private static State with(List<ItemStackTemplate> piles, @Nullable ItemStackTemplate held) {
		return new State(new PotionBagContents(piles), held);
	}

	/**
	 * Left click on a cell. Nothing held: pick up the whole pile. Holding a pile: put it on an empty cell, merge it
	 * into a pile of the same potion (the rest stays held), or swap it with a pile of another potion.
	 */
	public static State leftClick(State state, int cell) {
		if (!validCell(cell)) {
			return state;
		}
		List<ItemStackTemplate> piles = new ArrayList<>(state.contents().slots());
		ItemStackTemplate held = state.held();
		boolean filled = cell < piles.size();

		if (held == null) {
			if (!filled) {
				return state;
			}
			ItemStackTemplate pile = piles.remove(cell);
			return with(piles, pile);
		}

		if (!filled) {
			if (piles.size() >= PotionBagContents.MAX_SLOTS) {
				return state;
			}
			piles.add(held);
			return with(piles, null);
		}

		ItemStackTemplate pile = piles.get(cell);
		if (same(pile, held)) {
			int moved = Math.min(held.count(), PotionBagContents.MAX_PER_SLOT - pile.count());
			if (moved <= 0) {
				return state;
			}
			piles.set(cell, pile.withCount(pile.count() + moved));
			int left = held.count() - moved;
			return with(piles, left > 0 ? held.withCount(left) : null);
		}

		piles.set(cell, held);
		return with(piles, pile);
	}

	/** Right click on a cell. Nothing held: pick up one potion. Holding a pile: put down one potion. */
	public static State rightClick(State state, int cell) {
		return state.held() == null ? takeOne(state, cell) : placeOne(state, cell);
	}

	/** Takes one potion from the pile on the cell into the held pile (which must be empty or the same potion). */
	public static State takeOne(State state, int cell) {
		if (!validCell(cell) || cell >= state.contents().slotCount()) {
			return state;
		}
		List<ItemStackTemplate> piles = new ArrayList<>(state.contents().slots());
		ItemStackTemplate pile = piles.get(cell);
		ItemStackTemplate held = state.held();

		ItemStackTemplate newHeld;
		if (held == null) {
			newHeld = pile.withCount(1);
		} else if (same(pile, held) && held.count() < PotionBagContents.MAX_PER_SLOT) {
			newHeld = held.withCount(held.count() + 1);
		} else {
			return state;
		}

		if (pile.count() <= 1) {
			piles.remove(cell);
		} else {
			piles.set(cell, pile.withCount(pile.count() - 1));
		}
		return with(piles, newHeld);
	}

	/** Puts one potion of the held pile on the cell: into an empty cell (a new pile) or a pile of the same potion. */
	public static State placeOne(State state, int cell) {
		ItemStackTemplate held = state.held();
		if (held == null || !validCell(cell)) {
			return state;
		}
		List<ItemStackTemplate> piles = new ArrayList<>(state.contents().slots());

		if (cell >= piles.size()) {
			if (piles.size() >= PotionBagContents.MAX_SLOTS) {
				return state;
			}
			piles.add(held.withCount(1));
		} else {
			ItemStackTemplate pile = piles.get(cell);
			if (!same(pile, held) || pile.count() >= PotionBagContents.MAX_PER_SLOT) {
				return state;
			}
			piles.set(cell, pile.withCount(pile.count() + 1));
		}
		return with(piles, held.count() > 1 ? held.withCount(held.count() - 1) : null);
	}
}
