package io.github.chrhe894.nordicberries.registry;

import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Items;

public final class ModCreativeTabs {
	private ModCreativeTabs() {
	}

	public static void init() {
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FOOD_AND_DRINKS)
			.register(output -> output.insertAfter(Items.SWEET_BERRIES, ModItems.BLUEBERRIES, ModItems.LINGONBERRIES));

		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FOOD_AND_DRINKS)
			.register(output -> output.insertAfter(
				Items.BEETROOT_SOUP, ModItems.BLUEBERRY_SOUP, ModItems.LINGONBERRY_SOUP, ModItems.SWEET_BERRY_SOUP));
	}
}
