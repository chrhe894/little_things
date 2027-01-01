package io.github.chrhe894.cardalbums.card;

import java.util.Locale;

/** The albums. Each card belongs to exactly one of them. */
public enum Album {
	/** Red: the mobs killed. */
	BESTIARY,
	/** Green: the 40 foods of "A Balanced Diet". */
	PANTRY;

	/** The lower case name used in card keys and commands, such as "bestiary". */
	public String key() {
		return name().toLowerCase(Locale.ROOT);
	}

	/** The album with this key, or null. */
	public static Album byKey(String key) {
		for (Album album : values()) {
			if (album.key().equals(key)) {
				return album;
			}
		}
		return null;
	}
}
