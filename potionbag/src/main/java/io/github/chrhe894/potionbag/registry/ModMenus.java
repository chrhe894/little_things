package io.github.chrhe894.potionbag.registry;

import io.github.chrhe894.potionbag.PotionBag;
import io.github.chrhe894.potionbag.menu.PotionBagMenu;
import net.fabricmc.fabric.api.menu.v1.ExtendedMenuType;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;

public final class ModMenus {
	public static final ExtendedMenuType<PotionBagMenu, PotionBagMenu.OpenData> POTION_BAG = Registry.register(
		BuiltInRegistries.MENU,
		PotionBag.id("potion_bag"),
		new ExtendedMenuType<>(PotionBagMenu::new, PotionBagMenu.OpenData.STREAM_CODEC)
	);

	private ModMenus() {
	}

	/** Forces the class to load so the menu type is registered. */
	public static void init() {
	}
}
