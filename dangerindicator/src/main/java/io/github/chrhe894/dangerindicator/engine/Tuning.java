package io.github.chrhe894.dangerindicator.engine;

/**
 * All the numbers of the scoring in one place. They are starting points to be tuned while playing. Milestone 12 moves
 * them to a settings file.
 */
final class Tuning {
	private Tuning() {
	}

	static final double THUNDER_BONUS = 5.0;

	/** The weapon counts half as much as armor. */
	static final double WEAPON_SHARE = 0.5;
	static final double BOW_PROTECTION = 0.15;
	static final double SHIELD_PROTECTION = 0.10;
	static final int BOW_ARROWS = 16;

	static final double NO_WEAPON = 35.0;
	static final double NO_BOW = 8.0;
	static final double NO_SHIELD = 6.0;

	static final double DARK_CAVE = 45.0;
	static final int DARK_BLOCK_LIGHT = 6;

	/** Drowning starts when the air is below this share. */
	static final double DROWNING_START = 0.4;

	static final double LAVA_NEAR = 30.0;
	static final double LAVA_CLOSE = 90.0;
	/** Fire resistance with at least this much time left (30 seconds) removes the lava risk. */
	static final int FIRE_RESISTANCE_SAFE_TICKS = 600;

	static final double VOID_STANDING = 40.0;

	/** The most that good light can remove, with no dark place left within 20 blocks. */
	static final double LIGHT_PROTECTION = 0.6;

	/** What a closed base removes of the risk from mobs that walk, when it is fully lit inside. */
	static final double CLOSED_BASE_PROTECTION = 0.9;

	/** A closed base open to the sky lets spiders and phantoms in, at night: this at full open sky. */
	static final double OPEN_ROOF_RISK = 25.0;
	/** The open share is multiplied by this before the cap of 1, so a 3 by 3 hole in a small house is clearly seen. */
	static final double OPEN_ROOF_GAIN = 4.0;
	/** Each dark ledge above the player adds this, up to the cap. */
	static final double DARK_LEDGE_RISK = 6.0;
	static final double DARK_LEDGE_CAP = 35.0;

	/** The mob weights (3 to 6) are multiplied by this to give a risk from 0 to 100. */
	static final double MOB_SCALE = 8.0;
	static final double MOB_CAP = 80.0;
	static final double MOB_AGGRESSIVE_FACTOR = 1.5;
	static final double ROOF_PROTECTION = 0.5;

	/** Recent damage (share of max health) times this is the "hurt" risk: a loss of 6 of 20 health (3 hearts) gives 15. */
	static final double HURT_SCALE = 50.0;

	/** A lit creeper fuse within 7 blocks keeps at least this much, even with blast protection. */
	static final double CREEPER_FUSE_MINIMUM = 40.0;
	/** The Darkness effect (from a warden or a sculk shrieker). */
	static final double DARKNESS_EFFECT = 10.0;

	static final double WATER_BUCKET_PROTECTION = 0.5;
	/** A fall exposure at or above this will kill, and keeps at least {@link #FATAL_FALL_MINIMUM} after protection. */
	static final double FATAL_FALL_EXPOSURE = 70.0;
	static final double FATAL_FALL_MINIMUM = 40.0;
}
