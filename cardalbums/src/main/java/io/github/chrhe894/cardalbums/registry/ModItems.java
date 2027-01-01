package io.github.chrhe894.cardalbums.registry;

import io.github.chrhe894.cardalbums.CardAlbums;
import io.github.chrhe894.cardalbums.card.Album;
import io.github.chrhe894.cardalbums.item.AlbumItem;
import io.github.chrhe894.cardalbums.item.CardItem;
import java.util.function.Function;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;

public final class ModItems {
	/** One item for every card; the card component says which. */
	public static final Item CARD = register("card", CardItem::new, new Item.Properties().stacksTo(16).rarity(Rarity.UNCOMMON));

	/** The red album for the mob cards. */
	public static final Item BESTIARY = register("bestiary", props -> new AlbumItem(Album.BESTIARY, props), new Item.Properties().stacksTo(1).component(ModComponents.ALBUM_CONTENTS, io.github.chrhe894.cardalbums.card.AlbumContents.EMPTY));
	/** The green album for the food cards. */
	public static final Item PANTRY = register("pantry", props -> new AlbumItem(Album.PANTRY, props), new Item.Properties().stacksTo(1).component(ModComponents.ALBUM_CONTENTS, io.github.chrhe894.cardalbums.card.AlbumContents.EMPTY));

	private ModItems() {
	}

	public static void init() {
		// The albums go in the tools tab, where the Book and Quill is.
		net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents.modifyOutputEvent(net.minecraft.world.item.CreativeModeTabs.TOOLS_AND_UTILITIES)
			.register(output -> {
				output.accept(BESTIARY);
				output.accept(PANTRY);
			});
	}

	private static Item register(String name, Function<Item.Properties, Item> factory, Item.Properties properties) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(CardAlbums.MOD_ID, name));
		return Registry.register(BuiltInRegistries.ITEM, key, factory.apply(properties.setId(key)));
	}
}
