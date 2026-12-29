package io.github.chrhe894.dangerindicator.engine;

/**
 * The fall check, as plain arithmetic. The game side measures, for each column around the player, how far the player
 * would fall, and this class turns that into an exposure from 0 to 100 by comparing the predicted damage with the health.
 */
public final class FallRisk {
	/** The column ends in water, hay, slime, a cobweb, powder snow or a ladder: no fall damage. */
	public static final int SOFT_LANDING = -1;
	/** The column has no solid block within the search depth. It counts as fatal. */
	public static final int BOTTOMLESS = 1000;
	/** How far the game side looks down. */
	public static final int SEARCH_DEPTH = 32;
	/** Columns this close (in blocks, in either direction) to the player count as "right next to the player". */
	static final int NEAR = 2;
	private static final double NEAR_FATAL = 100.0;
	private static final double FAR_FATAL = 70.0;
	private static final double NEAR_HURT = 60.0;
	private static final double FAR_HURT = 42.0;
	/** A fall that leaves this much health or less counts as "nearly killing" (4 hearts). */
	private static final double HURT_LIMIT = 8.0;

	private FallRisk() {
	}

	/** What the game side knows about the player when it measures. */
	public record Input(
		double health,
		double safeFallDistance,
		double damageMultiplier,
		/** Share of fall damage that is removed by Feather Falling and Resistance, from 0 to 1. */
		double damageReduction,
		/** The distance already fallen when the player is falling. */
		double fallenSoFar,
		/** The player is moving downward in the air. */
		boolean falling
	) {
	}

	/**
	 * @param drops     for each column, the blocks to fall, {@link #SOFT_LANDING} or {@link #BOTTOMLESS}
	 * @param distances for each column, the horizontal distance to the player in blocks (the larger of the two axes)
	 * @return the exposure from 0 to 100
	 */
	public static double exposure(int[] drops, int[] distances, Input in) {
		double exposure = 0.0;
		for (int i = 0; i < drops.length; i++) {
			if (drops[i] == SOFT_LANDING) {
				continue;
			}
			double damage = predictedDamage(drops[i], in);
			boolean near = in.falling() || distances[i] <= NEAR;
			if (damage >= in.health()) {
				exposure = Math.max(exposure, near ? NEAR_FATAL : FAR_FATAL);
			} else if (in.health() - damage <= HURT_LIMIT && damage > 0.0) {
				exposure = Math.max(exposure, near ? NEAR_HURT : FAR_HURT);
			}
		}
		return exposure;
	}

	/** The damage of a fall of {@code drop} blocks, rounded down like the game does. */
	public static double predictedDamage(int drop, Input in) {
		if (drop == BOTTOMLESS) {
			return Double.POSITIVE_INFINITY;
		}
		double distance = drop + (in.falling() ? in.fallenSoFar() : 0.0);
		double power = distance + 1.0E-6 - in.safeFallDistance();
		if (power <= 0.0) {
			return 0.0;
		}
		return Math.floor(power * in.damageMultiplier()) * (1.0 - Math.clamp(in.damageReduction(), 0.0, 1.0));
	}
}
