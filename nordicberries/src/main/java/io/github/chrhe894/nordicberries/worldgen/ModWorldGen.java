package io.github.chrhe894.nordicberries.worldgen;

import io.github.chrhe894.nordicberries.NordicBerries;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

/**
 * Adds berry patches to existing biomes. The patch shapes live in
 * data/nordicberries/worldgen/ (feature and placed_feature JSON).
 */
public final class ModWorldGen {
	private static final ResourceKey<PlacedFeature> PATCH_BLUEBERRY = placedFeature("patch_blueberry");
	private static final ResourceKey<PlacedFeature> PATCH_LINGONBERRY = placedFeature("patch_lingonberry");

	private ModWorldGen() {
	}

	public static void init() {
		// Blueberries: forests and taigas.
		BiomeModifications.addFeature(
			BiomeSelectors.includeByKey(Biomes.TAIGA, Biomes.OLD_GROWTH_PINE_TAIGA, Biomes.OLD_GROWTH_SPRUCE_TAIGA, Biomes.BIRCH_FOREST),
			GenerationStep.Decoration.VEGETAL_DECORATION,
			PATCH_BLUEBERRY
		);

		// Lingonberries: taigas and colder, more northern biomes.
		BiomeModifications.addFeature(
			BiomeSelectors.includeByKey(
				Biomes.TAIGA, Biomes.OLD_GROWTH_PINE_TAIGA, Biomes.OLD_GROWTH_SPRUCE_TAIGA, Biomes.SNOWY_TAIGA, Biomes.GROVE
			),
			GenerationStep.Decoration.VEGETAL_DECORATION,
			PATCH_LINGONBERRY
		);
	}

	private static ResourceKey<PlacedFeature> placedFeature(String name) {
		return ResourceKey.create(Registries.PLACED_FEATURE, NordicBerries.id(name));
	}
}
