package io.github.chrhe894.dangerindicator.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.chrhe894.dangerindicator.engine.GearScore.ArmorPiece;
import io.github.chrhe894.dangerindicator.engine.GearScore.Weapon;
import org.junit.jupiter.api.Test;

class DangerEngineTest {
	private static ArmorPiece[] full(Material material, int protection) {
		ArmorPiece piece = new ArmorPiece(material, protection);
		return new ArmorPiece[] {piece, piece, piece, piece};
	}

	private static WorldSnapshot equipped(Place place) {
		WorldSnapshot s = new WorldSnapshot();
		s.place = place;
		s.armor = full(Material.NETHERITE, 4);
		s.weapon = new Weapon(Material.NETHERITE, 5);
		s.hasBow = true;
		s.arrows = 64;
		s.hasShield = true;
		return s;
	}

	private static double danger(WorldSnapshot s) {
		return DangerEngine.compute(s).danger();
	}

	@Test
	void newWorldInDaylightIsGreenButNotZero() {
		double d = danger(new WorldSnapshot());
		// background 5 and the not ready risks (49 x 0.5)
		assertEquals(28.0, d, 1.5);
	}

	@Test
	void fullNetheriteWithProtectionFourRemovesTheBackground() {
		for (Place place : Place.values()) {
			assertEquals(1.0, danger(equipped(place)), 0.001, place.name());
		}
	}

	@Test
	void everyArmorPieceLowersTheBar() {
		WorldSnapshot s = new WorldSnapshot();
		s.place = Place.UNDERGROUND;
		s.skyLight = 0;
		double previous = danger(s);
		for (int piece = 0; piece < 4; piece++) {
			s.armor[piece] = new ArmorPiece(Material.IRON, 0);
			double now = danger(s);
			assertTrue(previous - now >= 2.0, "piece " + piece + " changed " + (previous - now));
			previous = now;
		}
	}

	@Test
	void fullIronRemovesSixtyPercentOfTheCaveRisk() {
		WorldSnapshot s = new WorldSnapshot();
		s.place = Place.UNDERGROUND;
		s.skyLight = 0;
		DangerResult bare = DangerEngine.compute(s);
		s.armor = full(Material.IRON, 0);
		DangerResult iron = DangerEngine.compute(s);
		double bareCave = risk(bare, "dark_cave");
		double ironCave = risk(iron, "dark_cave");
		assertEquals(0.4, ironCave / bareCave, 0.001);
	}

	@Test
	void darkCaveNeedsDarkness() {
		WorldSnapshot s = new WorldSnapshot();
		s.place = Place.UNDERGROUND;
		s.skyLight = 0;
		s.blockLight = 7;
		assertEquals(0.0, risk(DangerEngine.compute(s), "dark_cave"));
		s.blockLight = 6;
		assertTrue(risk(DangerEngine.compute(s), "dark_cave") > 0.0);
	}

	@Test
	void lowHealthRaisesTheBar() {
		WorldSnapshot s = new WorldSnapshot();
		double full = danger(s);
		s.health = 10.0;
		assertTrue(danger(s) > full);
	}

	@Test
	void healthFloors() {
		WorldSnapshot s = equipped(Place.SURFACE_DAY);
		s.health = 8.0;
		assertEquals(50.0, danger(s), 0.001);
		s.health = 4.0;
		assertEquals(75.0, danger(s), 0.001);
		s.health = 2.0;
		assertEquals(90.0, danger(s), 0.001);
	}

	@Test
	void absorptionCountsAsHealth() {
		WorldSnapshot s = equipped(Place.SURFACE_DAY);
		s.health = 4.0;
		s.absorption = 8.0;
		assertEquals(1.0, danger(s), 0.001);
	}

	@Test
	void hungerFloors() {
		WorldSnapshot s = equipped(Place.SURFACE_DAY);
		s.food = 6;
		assertEquals(20.0, danger(s), 0.001);
		s.food = 2;
		assertEquals(35.0, danger(s), 0.001);
		s.food = 0;
		assertEquals(50.0, danger(s), 0.001);
		s.hardDifficulty = true;
		assertEquals(60.0, danger(s), 0.001);
	}

	@Test
	void vulnerabilityValuesFromTheSpecification() {
		WorldSnapshot s = new WorldSnapshot();
		s.health = 10.0;
		assertEquals(1.25, Vulnerability.health(s), 0.001);
		s.health = 5.0;
		assertEquals(1.5625, Vulnerability.health(s), 0.001);
		s.food = 0;
		assertEquals(1.3, Vulnerability.hunger(s), 0.001);
		s.food = 8;
		assertEquals(1.0, Vulnerability.hunger(s), 0.001);
	}

	@Test
	void missingKitIsScaledByThePlace() {
		WorldSnapshot day = new WorldSnapshot();
		WorldSnapshot night = new WorldSnapshot();
		night.place = Place.SURFACE_NIGHT;
		assertEquals(24.5, risk(DangerEngine.compute(day), "not_ready"), 0.001);
		assertEquals(49.0, risk(DangerEngine.compute(night), "not_ready"), 0.001);
	}

	@Test
	void eachKitItemLowersTheBar() {
		WorldSnapshot s = new WorldSnapshot();
		s.place = Place.SURFACE_NIGHT;
		double none = danger(s);
		s.weapon = new Weapon(Material.IRON, 0);
		double withSword = danger(s);
		s.hasBow = true;
		s.arrows = 16;
		double withBow = danger(s);
		s.hasShield = true;
		double withShield = danger(s);
		assertTrue(none > withSword && withSword > withBow && withBow > withShield);
	}

	@Test
	void fewArrowsDoNotCount() {
		WorldSnapshot s = new WorldSnapshot();
		s.hasBow = true;
		s.arrows = 15;
		assertEquals(49.0 * 0.5, risk(DangerEngine.compute(s), "not_ready"), 0.001);
	}

	@Test
	void drowningRisesAsTheAirRunsOut() {
		WorldSnapshot s = equipped(Place.SURFACE_DAY);
		s.headUnderwater = true;
		s.airFraction = 0.5;
		assertEquals(0.0, risk(DangerEngine.compute(s), "drowning"));
		s.airFraction = 0.2;
		assertEquals(50.0, risk(DangerEngine.compute(s), "drowning"), 0.001);
		s.airFraction = 0.0;
		assertEquals(100.0, danger(s), 0.001);
		s.waterBreathing = true;
		assertEquals(0.0, risk(DangerEngine.compute(s), "drowning"));
	}

	@Test
	void lavaByDistanceAndFireResistance() {
		WorldSnapshot s = equipped(Place.SURFACE_DAY);
		s.lavaDistance = 3.0;
		assertEquals(30.0, risk(DangerEngine.compute(s), "lava"), 0.001);
		s.lavaDistance = 1.0;
		assertEquals(90.0, risk(DangerEngine.compute(s), "lava"), 0.001);
		s.fireResistanceTicks = 1200;
		assertEquals(0.0, risk(DangerEngine.compute(s), "lava"));
	}

	@Test
	void voidIsWorseWhenFalling() {
		WorldSnapshot s = equipped(Place.SURFACE_DAY);
		s.voidBelow = true;
		double standing = danger(s);
		s.falling = true;
		assertEquals(100.0, danger(s), 0.001);
		assertTrue(standing < 100.0 && standing > 30.0);
	}

	@Test
	void hazardsAddUpAndNeverPassOneHundred() {
		WorldSnapshot s = new WorldSnapshot();
		s.place = Place.NETHER;
		s.lavaDistance = 0.0;
		s.headUnderwater = true;
		s.airFraction = 0.0;
		s.belowMinHeight = true;
		s.health = 1.0;
		assertEquals(100.0, danger(s), 0.001);
	}

	@Test
	void armorNeverRaisesTheBar() {
		for (Place place : Place.values()) {
			WorldSnapshot s = new WorldSnapshot();
			s.place = place;
			s.skyLight = 0;
			double previous = danger(s);
			for (Material m : Material.values()) {
				s.armor = full(m, 0);
				double now = danger(s);
				assertTrue(now <= previous + 1e-9, place + " " + m);
				previous = now;
			}
		}
	}

	@Test
	void factorsAreSortedAndNamed() {
		WorldSnapshot s = new WorldSnapshot();
		s.place = Place.UNDERGROUND;
		s.skyLight = 0;
		DangerResult r = DangerEngine.compute(s);
		assertEquals("dark_cave", r.factors().get(0).key());
		for (int i = 1; i < r.factors().size(); i++) {
			assertTrue(r.factors().get(i - 1).risk() >= r.factors().get(i).risk());
		}
	}

	private static double risk(DangerResult result, String key) {
		return result.factors().stream().filter(f -> f.key().equals(key)).mapToDouble(DangerResult.Factor::risk).findFirst().orElse(0.0);
	}
}
