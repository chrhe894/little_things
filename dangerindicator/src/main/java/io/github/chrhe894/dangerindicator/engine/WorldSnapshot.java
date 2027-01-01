package io.github.chrhe894.dangerindicator.engine;

import io.github.chrhe894.dangerindicator.engine.GearScore.ArmorPiece;
import io.github.chrhe894.dangerindicator.engine.GearScore.Weapon;

/**
 * Everything the engine reads, as plain values. The game side fills it in, so the engine can be tested without Minecraft.
 * The defaults describe a healthy player with no gear on the surface in daylight.
 */
public final class WorldSnapshot {
	public Place place = Place.SURFACE_DAY;
	public boolean thunder;

	public double health = 20.0;
	public double maxHealth = 20.0;
	public double absorption;
	/** Food level from 0 to 20. */
	public int food = 20;
	public boolean hardDifficulty;

	/** Helmet, chestplate, leggings, boots. */
	public ArmorPiece[] armor = {ArmorPiece.EMPTY, ArmorPiece.EMPTY, ArmorPiece.EMPTY, ArmorPiece.EMPTY};
	public Weapon weapon = Weapon.NONE;
	/** A bow or a crossbow in the inventory. */
	public boolean hasBow;
	public int arrows;
	public boolean hasShield;

	public int skyLight = 15;
	public int blockLight;

	public boolean headUnderwater;
	/** Air supply from 0 (empty) to 1 (full). */
	public double airFraction = 1.0;
	/** Water breathing or conduit power. */
	public boolean waterBreathing;

	/** Distance in blocks to the nearest lava. Infinity when there is none, 0 when standing in it. */
	public double lavaDistance = Double.POSITIVE_INFINITY;
	/** Time left of fire resistance, in ticks. */
	public int fireResistanceTicks;

	/** The column below the player is empty all the way down. */
	public boolean voidBelow;
	public boolean belowMinHeight;
	public boolean falling;

	/** The exposure from the fall check, 0 to 100 (see {@link FallRisk}). */
	public double fallExposure;
	/**
	 * The share of the floor places within 20 blocks that are dark (light 7 or lower), from 0 to 1. A value of 0 means
	 * everything around is lit. The default is 1: no help from light.
	 */
	public double darkShare = 1.0;
	/** The player is within 32 blocks of the home. */
	public boolean nearHome;
	/** The dark share around the home, like {@link #darkShare}. Used only when {@link #nearHome} is true. */
	public double homeDarkShare = 1.0;
	/** The walkable area around the player is closed: ground mobs cannot walk in. */
	public boolean baseClosed;
	/** The dark share inside the closed area. */
	public double baseDarkShare = 1.0;
	/** The share of the closed area that is open to the sky (a hole in the roof, a courtyard). */
	public double baseOpenSky;
	/** Dark ledges above the player in a cave or a ravine, where a mob can spawn and drop down. */
	public int darkLedgesAbove;
	/** A solid block a few blocks above the player. */
	public boolean roofAbove;
	/** The hostile mobs the player can see or that are very near. */
	public java.util.List<MobPerimeter.Sighting> mobs = java.util.List.of();
	/** A water bucket in the hotbar or the hands. */
	public boolean hasWaterBucket;
	/** Damage taken in the last few seconds as a share of maximum health (a hit of 3 hearts is 0.3). */
	public double recentHurt;
	/** The Darkness effect is active. */
	public boolean darknessEffect;
}
