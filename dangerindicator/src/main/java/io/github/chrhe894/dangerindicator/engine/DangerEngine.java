package io.github.chrhe894.dangerindicator.engine;

import io.github.chrhe894.dangerindicator.engine.DangerResult.Factor;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * The scoring. It has three layers: the background of the place, the hazards, and the protections that lower them.
 *
 * <pre>
 * R_i    = E_i x (1 - P_i) x V          remaining risk of hazard i, at most 100
 * danger = 100 x (1 - (1 - B/100) x product of (1 - R_i/100))
 * </pre>
 *
 * Health and hunger also set a floor under the result. A protection can only lower the result, and a hazard can only raise
 * it. The numbers are starting points, collected in {@link Tuning}.
 */
public final class DangerEngine {
	private DangerEngine() {
	}

	public static DangerResult compute(WorldSnapshot s) {
		double vulnerability = Vulnerability.total(s);
		double threshold = s.place.gearThreshold();
		double armorProtection = GearScore.protection(GearScore.armorScore(s.armor), threshold);
		double weaponProtection = Tuning.WEAPON_SHARE * GearScore.protection(s.weapon.value(), threshold);
		double bowProtection = hasUsableBow(s) ? Tuning.BOW_PROTECTION : 0.0;
		double shieldProtection = s.hasShield ? Tuning.SHIELD_PROTECTION : 0.0;

		// Light: the dark share around the player, or around the home when the player is near it. The better one counts.
		double darkest = s.nearHome ? Math.min(s.darkShare, s.homeDarkShare) : s.darkShare;
		double lightProtection = Tuning.LIGHT_PROTECTION * (1.0 - Math.clamp(darkest, 0.0, 1.0));
		// A closed and lit base stops the mobs that walk. Spiders, phantoms and the like are not stopped by it.
		double closedBase = s.baseClosed ? Tuning.CLOSED_BASE_PROTECTION * (1.0 - Math.clamp(s.baseDarkShare, 0.0, 1.0)) : 0.0;

		List<Factor> factors = new ArrayList<>();

		// Layer 1: the background. Armor lowers it, and full netherite with Protection IV removes it.
		double background = s.place.background();
		if (s.thunder && s.place.isSurface()) {
			background += Tuning.THUNDER_BONUS;
		}
		// Light and a closed base lower the danger of the whole place (the night, the cave), not only single hazards.
		double placeProtection = s.place.isSurface() || s.place.isUnderground() ? Protection.combine(lightProtection, closedBase) : 0.0;
		double backgroundLeft = background * (1.0 - armorProtection) * (1.0 - placeProtection);
		factors.add(new Factor("background", backgroundLeft, background));

		// Layer 2: the hazards, each with its own protection.
		double remaining = 1.0 - backgroundLeft / 100.0;

		double combatProtection = Protection.combine(
			armorProtection, weaponProtection, bowProtection, shieldProtection, lightProtection
		);
		remaining *= add(factors, "dark_cave", darkCave(s), combatProtection, vulnerability);
		double groundProtection = Protection.combine(armorProtection, weaponProtection, bowProtection, shieldProtection, lightProtection, closedBase);
		remaining *= add(factors, "mobs", MobPerimeter.exposure(s.mobs, s.roofAbove, MobPerimeter.Group.GROUND), groundProtection, vulnerability);
		// A closed base with a hole in the roof: at night spiders and phantoms get in.
		double openRoof = s.baseClosed && s.place == Place.SURFACE_NIGHT
			? Tuning.OPEN_ROOF_RISK * Math.min(1.0, Tuning.OPEN_ROOF_GAIN * Math.clamp(s.baseOpenSky, 0.0, 1.0)) : 0.0;
		remaining *= add(factors, "open_roof", openRoof, handsOnProtection(armorProtection, weaponProtection, bowProtection, shieldProtection), vulnerability);
		// Dark ledges above in a cave or a ravine: a mob can spawn there and drop down behind the player.
		double darkAbove = Math.min(Tuning.DARK_LEDGE_CAP, s.darkLedgesAbove * Tuning.DARK_LEDGE_RISK);
		remaining *= add(factors, "dark_above", darkAbove, handsOnProtection(armorProtection, weaponProtection, bowProtection, shieldProtection), vulnerability);
		remaining *= add(factors, "mobs_other", MobPerimeter.exposure(s.mobs, s.roofAbove, MobPerimeter.Group.OTHER), combatProtection, vulnerability);

		// The special mobs. Light does not help against a mob that is already here, so it is left out.
		double handsOn = Protection.combine(armorProtection, weaponProtection, bowProtection, shieldProtection);
		SpecialMobs.CreeperRisk creeper = SpecialMobs.creeper(s.mobs);
		double blast = SpecialMobs.blastProtection(s.armor);
		double creeperRisk = Math.min(100.0, creeper.exposure() * (1.0 - blast) * vulnerability);
		if (creeper.fuseNear()) {
			creeperRisk = Math.max(creeperRisk, Tuning.CREEPER_FUSE_MINIMUM);
		}
		factors.add(new Factor("creeper", creeperRisk, Math.min(100.0, creeper.exposure() * vulnerability)));
		remaining *= 1.0 - creeperRisk / 100.0;
		remaining *= add(factors, "enderman", SpecialMobs.enderman(s.mobs), handsOn, vulnerability);
		remaining *= add(factors, "warden", SpecialMobs.warden(s.mobs), 0.5 * armorProtection, vulnerability);
		remaining *= add(factors, "ranged", SpecialMobs.ranged(s.mobs), handsOn, vulnerability);
		remaining *= add(factors, "darkness_effect", s.darknessEffect ? Tuning.DARKNESS_EFFECT : 0.0, 0.0, vulnerability);
		remaining *= add(factors, "drowning", drowning(s), 0.0, vulnerability);
		remaining *= add(factors, "lava", lava(s), 0.0, vulnerability);
		remaining *= add(factors, "void", voidRisk(s), 0.0, vulnerability);
		remaining *= addFall(factors, s, vulnerability);
		// Just been hurt: something is attacking right now. Armor already lowered the damage, so nothing lowers this again.
		remaining *= add(factors, "hurt", Math.min(100.0, s.recentHurt * Tuning.HURT_SCALE), 0.0, vulnerability);

		// The "not ready" risks: each missing item counts, scaled by the place. Having the item removes its part.
		double notReady = notReadyExposure(s);
		remaining *= add(factors, "not_ready", notReady * s.place.readinessScale(), 0.0, vulnerability);

		double danger = 100.0 * (1.0 - remaining);

		// Layer 3: health and hunger floors.
		double healthFloor = Vulnerability.healthFloor(s);
		double hungerFloor = Vulnerability.hungerFloor(s);
		if (healthFloor > 0.0) {
			factors.add(new Factor("low_health", healthFloor, healthFloor));
		}
		if (hungerFloor > 0.0) {
			factors.add(new Factor("low_food", hungerFloor, hungerFloor));
		}
		danger = Math.max(danger, Math.max(healthFloor, hungerFloor));
		danger = Math.clamp(danger, 1.0, 100.0);

		factors.removeIf(f -> f.risk() <= 0.0);
		factors.sort(Comparator.comparingDouble(Factor::risk).reversed());
		return new DangerResult(danger, List.copyOf(factors));
	}

	/** Records one hazard and returns the factor it multiplies into the "safe share". */
	private static double add(List<Factor> factors, String key, double exposure, double protection, double vulnerability) {
		double risk = Math.min(100.0, exposure * (1.0 - protection) * vulnerability);
		factors.add(new Factor(key, risk, Math.min(100.0, exposure * vulnerability)));
		return 1.0 - risk / 100.0;
	}

	/**
	 * A water bucket lowers the fall risk, but a fall that will kill keeps a minimum, because the player may not use it in time.
	 */
	private static double addFall(List<Factor> factors, WorldSnapshot s, double vulnerability) {
		double exposure = s.fallExposure;
		double protection = s.hasWaterBucket ? Tuning.WATER_BUCKET_PROTECTION : 0.0;
		double risk = Math.min(100.0, exposure * (1.0 - protection) * vulnerability);
		if (exposure >= Tuning.FATAL_FALL_EXPOSURE) {
			risk = Math.max(risk, Tuning.FATAL_FALL_MINIMUM);
		}
		factors.add(new Factor("fall", risk, Math.min(100.0, exposure * vulnerability)));
		return 1.0 - risk / 100.0;
	}

	private static double handsOnProtection(double armor, double weapon, double bow, double shield) {
		return Protection.combine(armor, weapon, bow, shield);
	}

	static boolean hasUsableBow(WorldSnapshot s) {
		return s.hasBow && s.arrows >= Tuning.BOW_ARROWS;
	}

	/** Below the surface, no sky light and little block light. */
	static double darkCave(WorldSnapshot s) {
		boolean dark = s.place.isUnderground() && s.skyLight == 0 && s.blockLight <= Tuning.DARK_BLOCK_LIGHT;
		return dark ? Tuning.DARK_CAVE : 0.0;
	}

	/** Zero until the air is below 40 percent, then rising straight to 100 when it runs out. */
	static double drowning(WorldSnapshot s) {
		if (!s.headUnderwater || s.waterBreathing || s.airFraction >= Tuning.DROWNING_START) {
			return 0.0;
		}
		return 100.0 * (1.0 - Math.max(0.0, s.airFraction) / Tuning.DROWNING_START);
	}

	/** Lava within 3 blocks 30, within 1 block or in it 90. Plenty of fire resistance removes it. */
	static double lava(WorldSnapshot s) {
		if (s.fireResistanceTicks >= Tuning.FIRE_RESISTANCE_SAFE_TICKS) {
			return 0.0;
		}
		if (s.lavaDistance <= 1.0) {
			return Tuning.LAVA_CLOSE;
		}
		if (s.lavaDistance <= 3.0) {
			return Tuning.LAVA_NEAR;
		}
		return 0.0;
	}

	/** Nothing below the player, or below the lowest height. Larger when falling. */
	static double voidRisk(WorldSnapshot s) {
		if (s.belowMinHeight) {
			return 100.0;
		}
		if (s.voidBelow) {
			return s.falling ? 100.0 : Tuning.VOID_STANDING;
		}
		return 0.0;
	}

	/** The sum of the risks of the missing weapon, bow with arrows, and shield. */
	static double notReadyExposure(WorldSnapshot s) {
		double sum = 0.0;
		if (!s.weapon.present()) {
			sum += Tuning.NO_WEAPON;
		}
		if (!hasUsableBow(s)) {
			sum += Tuning.NO_BOW;
		}
		if (!s.hasShield) {
			sum += Tuning.NO_SHIELD;
		}
		return sum;
	}
}
