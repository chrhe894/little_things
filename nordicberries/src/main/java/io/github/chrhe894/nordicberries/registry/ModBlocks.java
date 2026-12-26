package io.github.chrhe894.nordicberries.registry;

import io.github.chrhe894.nordicberries.NordicBerries;
import io.github.chrhe894.nordicberries.block.BerryBushBlock;
import java.util.function.Function;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.storage.loot.LootTable;

public final class ModBlocks {
	public static final Block BLUEBERRY_BUSH = register(
		"blueberry_bush",
		properties -> new BerryBushBlock(properties, lootTable("harvest/blueberry_bush"), () -> ModItems.BLUEBERRIES),
		berryBushProperties()
	);

	public static final Block LINGONBERRY_BUSH = register(
		"lingonberry_bush",
		properties -> new BerryBushBlock(properties, lootTable("harvest/lingonberry_bush"), () -> ModItems.LINGONBERRIES),
		berryBushProperties()
	);

	private ModBlocks() {
	}

	/** Forces the class to load so the blocks are registered. Must run before {@link ModItems#init()}. */
	public static void init() {
	}

	private static BlockBehaviour.Properties berryBushProperties() {
		return BlockBehaviour.Properties.of()
			.mapColor(MapColor.PLANT)
			.randomTicks()
			.noCollision()
			.sound(BlockSoundSets.SWEET_BERRY_BUSH)
			.pushReaction(PushReaction.POPPED);
	}

	private static ResourceKey<LootTable> lootTable(String path) {
		return ResourceKey.create(Registries.LOOT_TABLE, NordicBerries.id(path));
	}

	private static Block register(String name, Function<BlockBehaviour.Properties, Block> factory, BlockBehaviour.Properties properties) {
		ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, NordicBerries.id(name));
		return Registry.register(BuiltInRegistries.BLOCK, key, factory.apply(properties.setId(key)));
	}
}
