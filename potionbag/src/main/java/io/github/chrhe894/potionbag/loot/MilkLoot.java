package io.github.chrhe894.potionbag.loot;

import io.github.chrhe894.potionbag.registry.ModPotions;
import java.util.Map;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.fabricmc.fabric.api.loot.v3.LootTableSource;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.SetComponentsFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;

/**
 * Makes the milk potion a rare find when brushing suspicious sand and gravel.
 *
 * A brushing table gives one item. If a table gives more than one, the game uses only the first and logs a warning, so
 * a separate bonus pool would never be used. The potion is therefore added as one more entry in the table's existing pool.
 *
 * The chance of an entry is its weight divided by the total weight of the pool, and the tables are small (total weight
 * 8 to 45), so a whole number weight alone gives chances that are too high. The entry therefore also has a chance check
 * of its own. When the check fails the entry is left out of that roll. This lets each table reach its chosen chance.
 */
public final class MilkLoot {
	/**
	 * How the potion is added to one table.
	 *
	 * @param vanillaTotalWeight the total weight of the entries of the vanilla table in Minecraft 26.4.1
	 * @param weight             the weight of the milk potion entry
	 * @param chance             the chance a brush gives the milk potion
	 */
	private record Drop(int vanillaTotalWeight, int weight, float chance) {
		/** The chance of the check on the entry, so that the final chance is {@link #chance}. */
		float entryCheck() {
			float chanceWhenOnTheList = (float) this.weight / (this.vanillaTotalWeight + this.weight);
			return Math.min(1.0F, this.chance / chanceWhenOnTheList);
		}
	}

	private static final Map<ResourceKey<LootTable>, Drop> DROPS = Map.of(
		BuiltInLootTables.DESERT_WELL_ARCHAEOLOGY, new Drop(8, 1, 0.08F),
		BuiltInLootTables.DESERT_PYRAMID_ARCHAEOLOGY, new Drop(8, 1, 0.06F),
		BuiltInLootTables.TRAIL_RUINS_ARCHAEOLOGY_RARE, new Drop(12, 2, 0.10F),
		BuiltInLootTables.TRAIL_RUINS_ARCHAEOLOGY_COMMON, new Drop(45, 2, 0.04F),
		BuiltInLootTables.OCEAN_RUIN_WARM_ARCHAEOLOGY, new Drop(15, 1, 0.04F),
		BuiltInLootTables.OCEAN_RUIN_COLD_ARCHAEOLOGY, new Drop(15, 1, 0.04F)
	);

	private MilkLoot() {
	}

	public static void init() {
		LootTableEvents.MODIFY.register((key, tableBuilder, source, registries) -> {
			Drop drop = DROPS.get(key);
			// Only the vanilla tables. A data pack that replaced a table decides its own contents.
			if (drop == null || source != LootTableSource.VANILLA) {
				return;
			}
			tableBuilder.modifyPools(pool -> pool.add(
				LootItem.lootTableItem(Items.POTION)
					.setWeight(drop.weight())
					.when(LootItemRandomChanceCondition.randomChance(drop.entryCheck()))
					.apply(SetComponentsFunction.setComponent(DataComponents.POTION_CONTENTS, new PotionContents(ModPotions.MILK)))
			));
		});
	}
}
