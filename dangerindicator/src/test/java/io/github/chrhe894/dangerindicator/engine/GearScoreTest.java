package io.github.chrhe894.dangerindicator.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.chrhe894.dangerindicator.engine.GearScore.ArmorPiece;
import io.github.chrhe894.dangerindicator.engine.GearScore.Weapon;
import org.junit.jupiter.api.Test;

class GearScoreTest {
	private static ArmorPiece[] full(Material material, int protection) {
		ArmorPiece piece = new ArmorPiece(material, protection);
		return new ArmorPiece[] {piece, piece, piece, piece};
	}

	@Test
	void fullIronIsTheOverworldThreshold() {
		double score = GearScore.armorScore(full(Material.IRON, 0));
		assertEquals(0.45, score, 1e-9);
		assertEquals(0.6, GearScore.protection(score, 0.45), 1e-9);
	}

	@Test
	void fullDiamondIsTheNetherThreshold() {
		double score = GearScore.armorScore(full(Material.DIAMOND, 0));
		assertEquals(0.6, GearScore.protection(score, 0.70), 1e-9);
	}

	@Test
	void netheriteWithProtectionFourIsOne() {
		double score = GearScore.armorScore(full(Material.NETHERITE, 4));
		assertEquals(1.0, score, 1e-9);
		assertEquals(1.0, GearScore.protection(score, 0.70), 1e-9);
		assertEquals(1.0, GearScore.protection(score, 0.45), 1e-9);
	}

	@Test
	void emptySlotsCountAsZero() {
		ArmorPiece[] pieces = {new ArmorPiece(Material.IRON, 0), ArmorPiece.EMPTY, ArmorPiece.EMPTY, ArmorPiece.EMPTY};
		assertEquals(0.45 * 2.0 / 15.0, GearScore.armorScore(pieces), 1e-9);
	}

	@Test
	void protectionLevelsAreVisibleSteps() {
		double previous = 0.0;
		for (int level = 0; level <= 4; level++) {
			double value = new ArmorPiece(Material.IRON, level).value();
			if (level > 0) {
				assertTrue(value - previous >= 0.03, "level " + level);
			}
			previous = value;
		}
	}

	@Test
	void specialProtectionCountsSeventyFivePercent() {
		double protection = new ArmorPiece(Material.IRON, 4).value();
		double blast = new ArmorPiece(Material.IRON, 0, 4, 0, 0).value();
		assertEquals(0.45 + 0.15, protection, 1e-9);
		assertEquals(0.45 + 0.75 * 0.15, blast, 1e-9);
	}

	@Test
	void weaponUsesTheSameScale() {
		assertEquals(1.0, new Weapon(Material.NETHERITE, 5).value(), 1e-9);
		assertEquals(0.45, new Weapon(Material.IRON, 0).value(), 1e-9);
		assertEquals(0.0, Weapon.NONE.value(), 1e-9);
	}

	@Test
	void protectionRisesWithTheScore() {
		double previous = -1.0;
		for (double score = 0.0; score <= 1.0; score += 0.05) {
			double value = GearScore.protection(score, 0.45);
			assertTrue(value >= previous);
			previous = value;
		}
	}

	@Test
	void combinedProtectionIsCapped() {
		assertEquals(0.9, Protection.combine(0.8, 0.8, 0.8), 1e-9);
		assertEquals(0.28, Protection.combine(0.2, 0.1), 1e-9);
		assertEquals(0.0, Protection.combine(), 1e-9);
	}

	@Test
	void chestplateCountsMostAndHelmetLeast() {
		ArmorPiece iron = new ArmorPiece(Material.IRON, 0);
		ArmorPiece e = ArmorPiece.EMPTY;
		double helmet = GearScore.armorScore(new ArmorPiece[] {iron, e, e, e});
		double chest = GearScore.armorScore(new ArmorPiece[] {e, iron, e, e});
		double legs = GearScore.armorScore(new ArmorPiece[] {e, e, iron, e});
		double boots = GearScore.armorScore(new ArmorPiece[] {e, e, e, iron});
		assertTrue(chest > legs && legs > helmet);
		assertEquals(helmet, boots, 1e-9);
		assertEquals(0.45, helmet + chest + legs + boots, 1e-9);
	}
}
