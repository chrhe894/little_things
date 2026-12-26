package io.github.chrhe894.nordicberries.registry;

import io.github.chrhe894.nordicberries.NordicBerries;
import java.util.function.Function;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;

public final class ModItems {
	/** Eaten to restore hunger, or placed on suitable ground to plant a blueberry bush. */
	public static final Item BLUEBERRIES = register(
		"blueberries",
		properties -> new BlockItem(ModBlocks.BLUEBERRY_BUSH, properties.useItemDescriptionPrefix()),
		new Item.Properties().food(new FoodProperties.Builder().nutrition(2).saturationModifier(0.1F).build())
	);

	/** Eaten to restore hunger, or placed on suitable ground to plant a lingonberry bush. */
	public static final Item LINGONBERRIES = register(
		"lingonberries",
		properties -> new BlockItem(ModBlocks.LINGONBERRY_BUSH, properties.useItemDescriptionPrefix()),
		new Item.Properties().food(new FoodProperties.Builder().nutrition(2).saturationModifier(0.1F).build())
	);

	private ModItems() {
	}

	/** Forces the class to load so the items are registered. Must run after {@link ModBlocks#init()}. */
	public static void init() {
	}

	private static Item register(String name, Function<Item.Properties, Item> factory, Item.Properties properties) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, NordicBerries.id(name));
		return Registry.register(BuiltInRegistries.ITEM, key, factory.apply(properties.setId(key)));
	}
}
