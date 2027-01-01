package io.github.chrhe894.dangerindicator.engine;

import java.util.List;
import java.util.Set;

/**
 * Hostile mobs around the player: how many, how close and which kinds. Only mobs the player can see or that are very near
 * are given to this class by the game side.
 */
public final class MobPerimeter {
	/** Mobs farther away than this do not count. */
	public static final double RANGE = 24.0;
	/** Mobs closer than this count even without a line of sight (the player hears and feels them). */
	public static final double NEAR_RANGE = 8.0;

	/** Kinds that have their own rules in later milestones, or are bosses. They are not counted here. */
	private static final Set<String> NOT_COUNTED = Set.of(
		"enderman", "warden", "ender_dragon", "wither", "piglin", "piglin_brute", "zombified_piglin", "hoglin", "zoglin", "ghast"
	);
	private static final Set<String> ZOMBIES = Set.of("zombie", "husk", "drowned", "zombie_villager");
	private static final Set<String> SKELETONS = Set.of("skeleton", "stray", "bogged");
	private static final Set<String> SPIDERS = Set.of("spider", "cave_spider");

	private MobPerimeter() {
	}

	/**
	 * One hostile mob.
	 *
	 * @param type       the entity type name without namespace, such as "zombie"
	 * @param distance   in blocks
	 * @param aggressive the mob is attacking (the shared "aggressive" flag)
	 */
	public record Sighting(
		String type,
		double distance,
		boolean aggressive,
		/** A creeper that is swelling or ignited. */
		boolean fusing,
		/** An enderman that is angry (the "creepy" flag). */
		boolean creepy,
		/** An enderman that has been stared at. */
		boolean staredAt,
		/** The client anger level of a warden. */
		int wardenAnger,
		/** The mob is drawing a bow or a crossbow, or charging. */
		boolean drawn,
		/** The player has a clear line of sight to the mob. */
		boolean lineOfSight
	) {
		/** A plain sighting with a clear line of sight and no special state. */
		public Sighting(String type, double distance, boolean aggressive) {
			this(type, distance, aggressive, false, false, false, 0, false, true);
		}
	}

	/** The weight of a kind: zombie 3, skeleton 5, spider 3, creeper 6, witch 6, phantom 5, other hostile 4, not counted 0. */
	public static double weight(String type) {
		if (NOT_COUNTED.contains(type)) {
			return 0.0;
		}
		if (ZOMBIES.contains(type) || SPIDERS.contains(type)) {
			return 3.0;
		}
		if (SKELETONS.contains(type) || type.equals("phantom")) {
			return 5.0;
		}
		if (type.equals("creeper") || type.equals("witch")) {
			return 6.0;
		}
		return 4.0;
	}

	/** The share of the closeness: 1 next to the player, 0 at {@link #RANGE}, falling off with the square. */
	static double closeness(double distance) {
		double share = Math.max(0.0, 1.0 - distance / RANGE);
		return share * share;
	}

	/**
	 * The exposure from 0 to 100. Phantoms count half as much when there is a roof above the player.
	 */
	public static double exposure(List<Sighting> mobs, boolean roofAbove) {
		return exposure(mobs, roofAbove, Group.ALL);
	}

	/** Which mobs to count: all of them, those that walk, or those that climb, fly or teleport. */
	public enum Group {
		ALL,
		GROUND,
		OTHER
	}

	/** Mobs a wall stops. Spiders climb, phantoms and blazes fly, and the rest of the unusual ones are left in OTHER. */
	public static boolean isGroundBound(String type) {
		return !(SPIDERS.contains(type) || type.equals("phantom") || type.equals("blaze") || type.equals("vex") || type.equals("breeze"));
	}

	public static double exposure(List<Sighting> mobs, boolean roofAbove, Group group) {
		double sum = 0.0;
		for (Sighting mob : mobs) {
			double weight = weight(mob.type());
			if (group != Group.ALL && (group == Group.GROUND) != isGroundBound(mob.type())) {
				continue;
			}
			if (weight <= 0.0 || mob.distance() > RANGE) {
				continue;
			}
			double part = weight * closeness(mob.distance());
			if (mob.aggressive()) {
				part *= Tuning.MOB_AGGRESSIVE_FACTOR;
			}
			if (roofAbove && mob.type().equals("phantom")) {
				part *= 1.0 - Tuning.ROOF_PROTECTION;
			}
			sum += part;
		}
		return Math.min(Tuning.MOB_CAP, sum * Tuning.MOB_SCALE);
	}
}
