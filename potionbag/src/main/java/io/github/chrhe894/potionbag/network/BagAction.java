package io.github.chrhe894.potionbag.network;

import org.jspecify.annotations.Nullable;

/** What the player did on a cell in the potion bag screen. Sent to the server as a number. */
public enum BagAction {
	/** Left click: pick up a whole pile, put down the held pile, merge or swap. Also puts a potion from the cursor in. */
	LEFT_CLICK,
	/** Right click: pick up one potion, or put down one potion of the held pile. */
	RIGHT_CLICK,
	/** Mouse wheel up over a pile: take one potion from it into the held pile. */
	SCROLL_UP,
	/** Mouse wheel down over a pile or empty cell: put one potion of the held pile there. */
	SCROLL_DOWN,
	/** Shift-click: move one potion from the pile straight into the inventory. */
	QUICK_TAKE;

	public int id() {
		return this.ordinal();
	}

	public static @Nullable BagAction fromId(int id) {
		BagAction[] values = values();
		return id >= 0 && id < values.length ? values[id] : null;
	}
}
