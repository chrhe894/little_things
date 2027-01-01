package io.github.chrhe894.dangerindicator.engine;

/**
 * One scale for armor and weapons. Each piece gets a value from its material and its enchantments, armor is the average of
 * the four pieces, and the score is turned into a protection strength with the threshold of the place.
 */
public final class GearScore {
	/** Value added by Protection I to IV on a piece. Index is the level. */
	private static final double[] PROTECTION_STEP = {0.0, 0.04, 0.08, 0.11, 0.15};
	/** Value added by Sharpness I to V on a weapon. */
	private static final double[] SHARPNESS_STEP = {0.0, 0.03, 0.06, 0.09, 0.12, 0.15};
	/** Blast, Fire and Projectile Protection count this share of the same level of Protection. */
	private static final double SPECIAL_SHARE = 0.75;
	/** The protection reached at the threshold score. */
	private static final double PROTECTION_AT_THRESHOLD = 0.6;

	private GearScore() {
	}

	/** One worn armor piece. An empty slot is {@link #EMPTY}. */
	public record ArmorPiece(Material material, int protection, int blast, int fire, int projectile) {
		public static final ArmorPiece EMPTY = new ArmorPiece(Material.NONE, 0, 0, 0, 0);

		public ArmorPiece(Material material, int protection) {
			this(material, protection, 0, 0, 0);
		}

		/** Material plus the best enchantment share. Thorns, Unbreaking and Mending are not part of it. */
		public double value() {
			if (material == Material.NONE) {
				return 0.0;
			}
			double enchantment = Math.max(
				step(PROTECTION_STEP, protection),
				SPECIAL_SHARE * step(PROTECTION_STEP, Math.max(blast, Math.max(fire, projectile)))
			);
			return Math.min(1.0, material.value() + enchantment);
		}
	}

	/** The weapon: the best sword or axe the player carries. */
	public record Weapon(Material material, int sharpness) {
		public static final Weapon NONE = new Weapon(Material.NONE, 0);

		public boolean present() {
			return material != Material.NONE;
		}

		public double value() {
			if (material == Material.NONE) {
				return 0.0;
			}
			return Math.min(1.0, material.value() + step(SHARPNESS_STEP, sharpness));
		}
	}

	/** Weights of helmet, chestplate, leggings and boots, from the armor points of iron armor in the game (2, 6, 5, 2). */
	private static final double[] PIECE_WEIGHT = {2.0, 6.0, 5.0, 2.0};
	private static final double WEIGHT_SUM = 15.0;

	/**
	 * The weighted average of the four armor pieces (helmet, chestplate, leggings, boots), from 0 to 1. The chestplate counts
	 * most, as in the game. Missing pieces count as empty slots.
	 */
	public static double armorScore(ArmorPiece[] pieces) {
		double sum = 0.0;
		for (int i = 0; i < 4; i++) {
			if (pieces != null && i < pieces.length && pieces[i] != null) {
				sum += PIECE_WEIGHT[i] * pieces[i].value();
			}
		}
		return sum / WEIGHT_SUM;
	}

	/**
	 * From score to protection. From 0 to the threshold it rises straight from 0 to 0.6, and from the threshold to 1.0 it
	 * rises from 0.6 to 1.0.
	 */
	public static double protection(double score, double threshold) {
		double s = Math.clamp(score, 0.0, 1.0);
		if (s <= threshold) {
			return PROTECTION_AT_THRESHOLD * s / threshold;
		}
		return PROTECTION_AT_THRESHOLD + (1.0 - PROTECTION_AT_THRESHOLD) * (s - threshold) / (1.0 - threshold);
	}

	private static double step(double[] table, int level) {
		return table[Math.clamp(level, 0, table.length - 1)];
	}
}
