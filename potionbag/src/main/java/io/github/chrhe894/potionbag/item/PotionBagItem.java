package io.github.chrhe894.potionbag.item;

import io.github.chrhe894.potionbag.component.PotionBagContents;
import io.github.chrhe894.potionbag.registry.ModComponents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** The potion bag. Its contents are in the {@link ModComponents#BAG_CONTENTS} component. */
public class PotionBagItem extends Item {
	public PotionBagItem(Item.Properties properties) {
		super(properties);
	}

	public static PotionBagContents getContents(ItemStack bag) {
		return bag.getOrDefault(ModComponents.BAG_CONTENTS, PotionBagContents.EMPTY);
	}
}
