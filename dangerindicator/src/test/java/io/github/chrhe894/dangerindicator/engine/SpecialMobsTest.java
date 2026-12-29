package io.github.chrhe894.dangerindicator.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.chrhe894.dangerindicator.engine.GearScore.ArmorPiece;
import io.github.chrhe894.dangerindicator.engine.MobPerimeter.Sighting;
import java.util.List;
import org.junit.jupiter.api.Test;

class SpecialMobsTest {
	private static Sighting creeper(double d, boolean aggressive, boolean fusing) {
		return new Sighting("creeper", d, aggressive, fusing, false, false, 0, false, true);
	}

	private static double risk(DangerResult result, String key) {
		return result.factors().stream().filter(f -> f.key().equals(key)).mapToDouble(DangerResult.Factor::risk).findFirst().orElse(0.0);
	}

	@Test
	void creeperRanges() {
		assertEquals(0.0, SpecialMobs.creeper(List.of(creeper(10.0, false, false))).exposure());
		assertEquals(40.0, SpecialMobs.creeper(List.of(creeper(12.0, true, false))).exposure(), 1e-9);
		assertEquals(60.0, SpecialMobs.creeper(List.of(creeper(0.0, true, false))).exposure(), 1e-9);
		assertEquals(50.0, SpecialMobs.creeper(List.of(creeper(6.0, false, false))).exposure(), 1e-9);
	}

	@Test
	void litFuseIsNinetyToOneHundred() {
		SpecialMobs.CreeperRisk near = SpecialMobs.creeper(List.of(creeper(1.0, false, true)));
		assertTrue(near.fuseNear() && near.exposure() > 90.0 && near.exposure() <= 100.0);
		assertFalse(SpecialMobs.creeper(List.of(creeper(9.0, false, true))).fuseNear());
	}

	@Test
	void blastProtectionFromTheChestplate() {
		ArmorPiece diamond = new ArmorPiece(Material.DIAMOND, 0);
		ArmorPiece[] armor = {ArmorPiece.EMPTY, diamond, ArmorPiece.EMPTY, ArmorPiece.EMPTY};
		assertEquals(0.35, SpecialMobs.blastProtection(armor), 1e-9);
		ArmorPiece blast = new ArmorPiece(Material.DIAMOND, 0, 4, 0, 0);
		armor[1] = blast;
		assertEquals(0.75, SpecialMobs.blastProtection(armor), 1e-9);
		assertEquals(0.0, SpecialMobs.blastProtection(new ArmorPiece[] {ArmorPiece.EMPTY, ArmorPiece.EMPTY, ArmorPiece.EMPTY, ArmorPiece.EMPTY}), 1e-9);
	}

	@Test
	void fuseKeepsAMinimumWithBlastProtection() {
		WorldSnapshot s = new WorldSnapshot();
		ArmorPiece best = new ArmorPiece(Material.NETHERITE, 4, 4, 0, 0);
		s.armor = new ArmorPiece[] {best, best, best, best};
		s.mobs = List.of(creeper(1.0, false, true));
		assertTrue(risk(DangerEngine.compute(s), "creeper") >= 40.0);
		s.armor = new ArmorPiece[] {ArmorPiece.EMPTY, ArmorPiece.EMPTY, ArmorPiece.EMPTY, ArmorPiece.EMPTY};
		assertTrue(risk(DangerEngine.compute(s), "creeper") > 90.0);
	}

	@Test
	void chestplateLowersTheCreeperRisk() {
		WorldSnapshot s = new WorldSnapshot();
		s.mobs = List.of(creeper(3.0, true, false));
		double bare = risk(DangerEngine.compute(s), "creeper");
		s.armor = new ArmorPiece[] {ArmorPiece.EMPTY, new ArmorPiece(Material.DIAMOND, 0), ArmorPiece.EMPTY, ArmorPiece.EMPTY};
		assertTrue(risk(DangerEngine.compute(s), "creeper") < bare * 0.7);
	}

	@Test
	void endermanRules() {
		Sighting angry = new Sighting("enderman", 10.0, false, false, true, true, 0, false, true);
		Sighting stared = new Sighting("enderman", 40.0, false, false, false, true, 0, false, true);
		Sighting calm = new Sighting("enderman", 10.0, false);
		assertEquals(70.0 + 30.0 * (1.0 - 10.0 / 24.0), SpecialMobs.enderman(List.of(angry)), 1e-9);
		assertEquals(40.0, SpecialMobs.enderman(List.of(stared)), 1e-9);
		assertEquals(0.0, SpecialMobs.enderman(List.of(calm)), 1e-9);
	}

	@Test
	void wardenGrowsWithAnger() {
		Sighting quiet = new Sighting("warden", 20.0, false, false, false, false, 0, false, true);
		Sighting angry = new Sighting("warden", 20.0, false, false, false, false, 150, false, true);
		assertEquals(40.0, SpecialMobs.warden(List.of(quiet)), 1e-9);
		assertEquals(95.0, SpecialMobs.warden(List.of(angry)), 1e-9);
		assertEquals(0.0, SpecialMobs.warden(List.of(new Sighting("warden", 40.0, false))), 1e-9);
	}

	@Test
	void rangedNeedsLineOfSightAndAttack() {
		Sighting drawn = new Sighting("skeleton", 16.0, false, false, false, false, 0, true, true);
		Sighting hidden = new Sighting("skeleton", 16.0, true, false, false, false, 0, true, false);
		Sighting idle = new Sighting("skeleton", 16.0, false);
		assertEquals(40.0, SpecialMobs.ranged(List.of(drawn)), 1e-9);
		assertEquals(0.0, SpecialMobs.ranged(List.of(hidden)), 1e-9);
		assertEquals(0.0, SpecialMobs.ranged(List.of(idle)), 1e-9);
	}

	@Test
	void shieldAndArmorLowerRangedRisk() {
		WorldSnapshot s = new WorldSnapshot();
		s.mobs = List.of(new Sighting("skeleton", 10.0, true, false, false, false, 0, true, true));
		double bare = risk(DangerEngine.compute(s), "ranged");
		s.hasShield = true;
		assertTrue(risk(DangerEngine.compute(s), "ranged") < bare);
	}

	@Test
	void darknessEffectAddsTen() {
		WorldSnapshot s = new WorldSnapshot();
		s.darknessEffect = true;
		assertEquals(10.0, risk(DangerEngine.compute(s), "darkness_effect"), 1e-9);
	}
}
