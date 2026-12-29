package io.github.chrhe894.dangerindicator.engine;

import io.github.chrhe894.dangerindicator.engine.MobPerimeter.Sighting;
import java.util.List;
import java.util.Set;

/** The mobs with rules of their own: creeper, enderman, warden and ranged attackers. */
public final class SpecialMobs {
	/** How far each kind is looked for. The game side scans out to {@link #MAX_RANGE}. */
	public static final double CREEPER_RANGE = 12.0;
	public static final double CREEPER_FUSE_RANGE = 7.0;
	public static final double ENDERMAN_RANGE = 24.0;
	public static final double ENDERMAN_STARE_RANGE = 64.0;
	public static final double WARDEN_RANGE = 32.0;
	public static final double RANGED_RANGE = 32.0;
	public static final double MAX_RANGE = ENDERMAN_STARE_RANGE;

	/** A creeper this close counts as coming for the player, because the client cannot see who it targets. */
	static final double CREEPER_APPROACH = 6.0;
	private static final double WARDEN_MAX_ANGER = 150.0;
	private static final Set<String> RANGED = Set.of("skeleton", "stray", "bogged", "pillager", "blaze");

	private SpecialMobs() {
	}

	/** The creeper result: its exposure, and whether a fuse is lit within the fuse range. */
	public record CreeperRisk(double exposure, boolean fuseNear) {
	}

	/** An approaching or attacking creeper within 12 blocks 40 to 60, a lit fuse within 7 blocks 90 to 100. */
	public static CreeperRisk creeper(List<Sighting> mobs) {
		double exposure = 0.0;
		boolean fuseNear = false;
		for (Sighting mob : mobs) {
			if (!mob.type().equals("creeper")) {
				continue;
			}
			double d = mob.distance();
			if (mob.fusing() && d <= CREEPER_FUSE_RANGE) {
				fuseNear = true;
				exposure = Math.max(exposure, 90.0 + 10.0 * (1.0 - d / CREEPER_FUSE_RANGE));
			} else if (d <= CREEPER_RANGE && (mob.aggressive() || d <= CREEPER_APPROACH)) {
				exposure = Math.max(exposure, 40.0 + 20.0 * (1.0 - d / CREEPER_RANGE));
			}
		}
		return new CreeperRisk(exposure, fuseNear);
	}

	/** An angry enderman within 24 blocks 70 to 100. One that has been stared at, within 64 blocks, 40 as a warning. */
	public static double enderman(List<Sighting> mobs) {
		double exposure = 0.0;
		for (Sighting mob : mobs) {
			if (!mob.type().equals("enderman")) {
				continue;
			}
			double d = mob.distance();
			if (mob.creepy() && d <= ENDERMAN_RANGE) {
				exposure = Math.max(exposure, 70.0 + 30.0 * (1.0 - d / ENDERMAN_RANGE));
			} else if (mob.staredAt() && d <= ENDERMAN_STARE_RANGE) {
				exposure = Math.max(exposure, 40.0);
			}
		}
		return exposure;
	}

	/** A warden within 32 blocks 40, up to 95 at the highest anger. */
	public static double warden(List<Sighting> mobs) {
		double exposure = 0.0;
		for (Sighting mob : mobs) {
			if (mob.type().equals("warden") && mob.distance() <= WARDEN_RANGE) {
				double anger = Math.clamp(mob.wardenAnger() / WARDEN_MAX_ANGER, 0.0, 1.0);
				exposure = Math.max(exposure, 40.0 + 55.0 * anger);
			}
		}
		return exposure;
	}

	/** Skeletons, pillagers and blazes within 32 blocks with a clear line of sight that are attacking or drawing: 20 to 60. */
	public static double ranged(List<Sighting> mobs) {
		double exposure = 0.0;
		for (Sighting mob : mobs) {
			if (!RANGED.contains(mob.type()) || mob.distance() > RANGED_RANGE || !mob.lineOfSight()) {
				continue;
			}
			if (mob.aggressive() || mob.drawn()) {
				exposure = Math.max(exposure, 20.0 + 40.0 * (1.0 - mob.distance() / RANGED_RANGE));
			}
		}
		return exposure;
	}

	/**
	 * The protection against an explosion, mainly from the chestplate: half of its material value, and a tenth per level of
	 * Blast Protection on the best piece. A diamond chestplate gives 0.35, and with Blast Protection IV 0.75.
	 */
	public static double blastProtection(GearScore.ArmorPiece[] armor) {
		if (armor == null || armor.length < 2 || armor[1] == null) {
			return 0.0;
		}
		int blast = 0;
		for (GearScore.ArmorPiece piece : armor) {
			if (piece != null && piece.material() != Material.NONE) {
				blast = Math.max(blast, piece.blast());
			}
		}
		double value = 0.5 * armor[1].material().value() + 0.1 * Math.min(blast, 4);
		return Math.clamp(value, 0.0, Protection.CAP);
	}
}
