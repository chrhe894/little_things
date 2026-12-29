package io.github.chrhe894.dangerindicator.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.chrhe894.dangerindicator.engine.MobPerimeter.Sighting;
import java.util.List;
import org.junit.jupiter.api.Test;

class MobPerimeterTest {
	private static double risk(DangerResult result, String key) {
		return result.factors().stream().filter(f -> f.key().equals(key)).mapToDouble(DangerResult.Factor::risk).findFirst().orElse(0.0);
	}

	@Test
	void weightsFromTheSpecification() {
		assertEquals(3.0, MobPerimeter.weight("zombie"));
		assertEquals(5.0, MobPerimeter.weight("skeleton"));
		assertEquals(3.0, MobPerimeter.weight("spider"));
		assertEquals(6.0, MobPerimeter.weight("creeper"));
		assertEquals(6.0, MobPerimeter.weight("witch"));
		assertEquals(5.0, MobPerimeter.weight("phantom"));
		assertEquals(4.0, MobPerimeter.weight("pillager"));
		assertEquals(0.0, MobPerimeter.weight("enderman"));
	}

	@Test
	void closerMobsCountMore() {
		double near = MobPerimeter.exposure(List.of(new Sighting("zombie", 3.0, false)), false);
		double far = MobPerimeter.exposure(List.of(new Sighting("zombie", 15.0, false)), false);
		assertTrue(near > far && far > 0.0);
		assertEquals(0.0, MobPerimeter.exposure(List.of(new Sighting("zombie", 24.0, false)), false), 1e-9);
	}

	@Test
	void moreMobsAndAggressionRaiseIt() {
		double one = MobPerimeter.exposure(List.of(new Sighting("zombie", 6.0, false)), false);
		double two = MobPerimeter.exposure(List.of(new Sighting("zombie", 6.0, false), new Sighting("skeleton", 8.0, false)), false);
		double angry = MobPerimeter.exposure(List.of(new Sighting("zombie", 6.0, true)), false);
		assertTrue(two > one);
		assertEquals(one * 1.5, angry, 1e-9);
	}

	@Test
	void isCapped() {
		Sighting[] many = new Sighting[40];
		java.util.Arrays.fill(many, new Sighting("creeper", 1.0, true));
		assertEquals(80.0, MobPerimeter.exposure(List.of(many), false), 1e-9);
	}

	@Test
	void roofHelpsOnlyAgainstPhantoms() {
		List<Sighting> phantom = List.of(new Sighting("phantom", 5.0, false));
		List<Sighting> zombie = List.of(new Sighting("zombie", 5.0, false));
		assertEquals(MobPerimeter.exposure(phantom, false) * 0.5, MobPerimeter.exposure(phantom, true), 1e-9);
		assertEquals(MobPerimeter.exposure(zombie, false), MobPerimeter.exposure(zombie, true), 1e-9);
	}

	@Test
	void armorAndLightLowerTheMobRisk() {
		WorldSnapshot s = new WorldSnapshot();
		s.mobs = List.of(new Sighting("zombie", 4.0, true), new Sighting("zombie", 6.0, false));
		double bare = risk(DangerEngine.compute(s), "mobs");
		s.darkShare = 0.0;
		double lit = risk(DangerEngine.compute(s), "mobs");
		assertEquals(bare * 0.4, lit, 1e-6);
		s.armor = new GearScore.ArmorPiece[] {
			new GearScore.ArmorPiece(Material.IRON, 0), new GearScore.ArmorPiece(Material.IRON, 0),
			new GearScore.ArmorPiece(Material.IRON, 0), new GearScore.ArmorPiece(Material.IRON, 0)
		};
		assertTrue(risk(DangerEngine.compute(s), "mobs") < lit);
	}

	@Test
	void lightingTheAreaLowersTheBarInTheCave() {
		WorldSnapshot s = new WorldSnapshot();
		s.place = Place.UNDERGROUND;
		s.skyLight = 0;
		double dark = DangerEngine.compute(s).danger();
		s.darkShare = 0.5;
		double half = DangerEngine.compute(s).danger();
		s.darkShare = 0.0;
		double lit = DangerEngine.compute(s).danger();
		assertTrue(dark > half && half > lit);
	}

	@Test
	void beingHurtRaisesTheBarForAWhile() {
		WorldSnapshot s = new WorldSnapshot();
		double calm = DangerEngine.compute(s).danger();
		s.recentHurt = 0.3;
		DangerResult hit = DangerEngine.compute(s);
		assertEquals(15.0, risk(hit, "hurt"), 1e-9);
		assertTrue(hit.danger() > calm);
	}
}
