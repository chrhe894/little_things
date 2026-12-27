package io.github.chrhe894.potionbag.registry;

import io.github.chrhe894.potionbag.PotionBag;
import io.github.chrhe894.potionbag.component.PotionBagContents;
import io.github.chrhe894.potionbag.item.PotionBagItem;
import java.util.function.Function;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;

public final class ModItems {
	public static final Item POTION_BAG = register(
		"potion_bag",
		PotionBagItem::new,
		new Item.Properties().stacksTo(1).component(ModComponents.BAG_CONTENTS, PotionBagContents.EMPTY)
	);

	private ModItems() {
	}

	/** Forces the class to load so the items are registered. */
	public static void init() {
	}

	private static Item register(String name, Function<Item.Properties, Item> factory, Item.Properties properties) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, PotionBag.id(name));
		return Registry.register(BuiltInRegistries.ITEM, key, factory.apply(properties.setId(key)));
	}
}
