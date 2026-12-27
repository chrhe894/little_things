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
import net.minecraft.world.item.Items;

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

	/** Berry soups: 3 drumsticks, do not stack, and give the bowl back when eaten (like vanilla stews). */
	public static final Item BLUEBERRY_SOUP = register("blueberry_soup", Item::new, soupProperties());
	public static final Item LINGONBERRY_SOUP = register("lingonberry_soup", Item::new, soupProperties());
	public static final Item SWEET_BERRY_SOUP = register("sweet_berry_soup", Item::new, soupProperties());

	private ModItems() {
	}

	/** Forces the class to load so the items are registered. Must run after {@link ModBlocks#init()}. */
	public static void init() {
	}

	private static Item.Properties soupProperties() {
		return new Item.Properties()
			.stacksTo(1)
			.food(new FoodProperties.Builder().nutrition(6).saturationModifier(0.6F).build())
			.usingConvertsTo(Items.BOWL);
	}

	private static Item register(String name, Function<Item.Properties, Item> factory, Item.Properties properties) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, NordicBerries.id(name));
		return Registry.register(BuiltInRegistries.ITEM, key, factory.apply(properties.setId(key)));
	}
}
