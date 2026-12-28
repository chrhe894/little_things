package io.github.chrhe894.potionbag.network;

import org.jspecify.annotations.Nullable;

/** What a quick key does. Sent to the server as a number. */
public enum QuickAction {
	/** Drink the first drinkable potion in the bag. */
	DRINK,
	/** Throw the first splash or lingering potion in the bag. */
	THROW;

	public int id() {
		return this.ordinal();
	}

	public static @Nullable QuickAction fromId(int id) {
		QuickAction[] values = values();
		return id >= 0 && id < values.length ? values[id] : null;
	}
}
