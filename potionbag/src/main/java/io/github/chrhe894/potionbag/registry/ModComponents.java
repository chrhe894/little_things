package io.github.chrhe894.potionbag.registry;

import io.github.chrhe894.potionbag.PotionBag;
import io.github.chrhe894.potionbag.component.PotionBagContents;
import net.fabricmc.fabric.api.item.v1.ItemComponentTooltipProviderRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;

public final class ModComponents {
	/** The potions stored in a potion bag item. */
	public static final DataComponentType<PotionBagContents> BAG_CONTENTS = Registry.register(
		BuiltInRegistries.DATA_COMPONENT_TYPE,
		PotionBag.id("contents"),
		DataComponentType.<PotionBagContents>builder()
			.persistent(PotionBagContents.CODEC)
			.networkSynchronized(PotionBagContents.STREAM_CODEC)
			.build()
	);

	private ModComponents() {
	}

	/** Registers the components and their tooltips. */
	public static void init() {
		ItemComponentTooltipProviderRegistry.addLast(BAG_CONTENTS);
	}
}
