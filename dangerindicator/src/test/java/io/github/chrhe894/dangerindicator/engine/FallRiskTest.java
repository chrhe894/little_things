package io.github.chrhe894.dangerindicator.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class FallRiskTest {
	private static FallRisk.Input standing(double health) {
		return new FallRisk.Input(health, 3.0, 1.0, 0.0, 0.0, false);
	}

	@Test
	void twentyThreeBlocksKillFullHealth() {
		// 23 - 3 = 20 damage, 20 health
		assertEquals(20.0, FallRisk.predictedDamage(23, standing(20.0)));
		assertEquals(100.0, FallRisk.exposure(new int[] {23}, new int[] {0}, standing(20.0)));
		assertTrue(FallRisk.exposure(new int[] {22}, new int[] {0}, standing(20.0)) < 100.0);
	}

	@Test
	void theLimitFollowsTheCurrentHealth() {
		assertEquals(100.0, FallRisk.exposure(new int[] {13}, new int[] {0}, standing(10.0)));
		assertEquals(0.0, FallRisk.exposure(new int[] {13}, new int[] {0}, standing(20.0)));
	}

	@Test
	void shortFallsAreSafe() {
		assertEquals(0.0, FallRisk.exposure(new int[] {3, 4, 0}, new int[] {0, 1, 2}, standing(20.0)));
	}

	@Test
	void nearlyKillingFallIsSixty() {
		// 14 - 3 = 11 damage leaves 9 of 20: not within 4 hearts. 16 - 3 = 13 leaves 7.
		assertEquals(0.0, FallRisk.exposure(new int[] {14}, new int[] {0}, standing(20.0)));
		assertEquals(60.0, FallRisk.exposure(new int[] {16}, new int[] {0}, standing(20.0)));
	}

	@Test
	void farColumnsCountLess() {
		assertEquals(70.0, FallRisk.exposure(new int[] {40}, new int[] {3}, standing(20.0)));
		assertEquals(100.0, FallRisk.exposure(new int[] {40}, new int[] {2}, standing(20.0)));
	}

	@Test
	void fallingCountsEveryColumnAsNear() {
		FallRisk.Input falling = new FallRisk.Input(20.0, 3.0, 1.0, 0.0, 0.0, true);
		assertEquals(100.0, FallRisk.exposure(new int[] {40}, new int[] {3}, falling));
	}

	@Test
	void distanceAlreadyFallenIsAdded() {
		FallRisk.Input falling = new FallRisk.Input(20.0, 3.0, 1.0, 0.0, 10.0, true);
		assertEquals(100.0, FallRisk.exposure(new int[] {13}, new int[] {0}, falling));
	}

	@Test
	void softLandingCancelsAndBottomlessKills() {
		assertEquals(0.0, FallRisk.exposure(new int[] {FallRisk.SOFT_LANDING}, new int[] {0}, standing(20.0)));
		assertEquals(100.0, FallRisk.exposure(new int[] {FallRisk.BOTTOMLESS}, new int[] {0}, standing(20.0)));
	}

	@Test
	void featherFallingAndResistanceReduceTheDamage() {
		FallRisk.Input reduced = new FallRisk.Input(20.0, 3.0, 1.0, 0.5, 0.0, false);
		assertEquals(10.0, FallRisk.predictedDamage(23, reduced));
		assertEquals(0.0, FallRisk.exposure(new int[] {23}, new int[] {0}, reduced));
	}

	@Test
	void engineKeepsAMinimumForAFatalFall() {
		WorldSnapshot s = new WorldSnapshot();
		s.armor = new GearScore.ArmorPiece[] {
			new GearScore.ArmorPiece(Material.NETHERITE, 4), new GearScore.ArmorPiece(Material.NETHERITE, 4),
			new GearScore.ArmorPiece(Material.NETHERITE, 4), new GearScore.ArmorPiece(Material.NETHERITE, 4)
		};
		s.weapon = new GearScore.Weapon(Material.NETHERITE, 5);
		s.hasBow = true;
		s.arrows = 64;
		s.hasShield = true;
		s.fallExposure = 100.0;
		s.hasWaterBucket = true;
		double withBucket = DangerEngine.compute(s).danger();
		assertEquals(50.0, withBucket, 0.001);
		s.hasWaterBucket = false;
		assertEquals(100.0, DangerEngine.compute(s).danger(), 0.001);
	}
}
