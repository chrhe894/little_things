package io.github.chrhe894.cardalbums.registry;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import io.github.chrhe894.cardalbums.CardAlbums;
import io.github.chrhe894.cardalbums.card.AlbumContents;
import io.github.chrhe894.cardalbums.card.CardId;
import net.fabricmc.fabric.api.item.v1.ItemComponentTooltipProviderRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.Identifier;

public final class ModComponents {
	/** Which mob or food a card stands for. Stored as the card key, such as "bestiary/minecraft:creeper". */
	public static final Codec<CardId> CARD_CODEC = Codec.STRING.comapFlatMap(
		key -> {
			CardId card = CardId.parse(key);
			return card != null ? DataResult.success(card) : DataResult.error(() -> "Not a card: " + key);
		},
		CardId::key
	);

	public static final DataComponentType<CardId> CARD = Registry.register(
		BuiltInRegistries.DATA_COMPONENT_TYPE,
		Identifier.fromNamespaceAndPath(CardAlbums.MOD_ID, "card"),
		DataComponentType.<CardId>builder()
			.persistent(CARD_CODEC)
			.networkSynchronized(ByteBufCodecs.STRING_UTF8.map(CardId::parse, CardId::key))
			.build()
	);

	/**
	 * The cards in an album item, as stored by the first version. It is only read to move such cards to the player (see
	 * AlbumItem.inventoryTick); it stays registered so that old albums still load.
	 */
	public static final DataComponentType<AlbumContents> ALBUM_CONTENTS = Registry.register(
		BuiltInRegistries.DATA_COMPONENT_TYPE,
		Identifier.fromNamespaceAndPath(CardAlbums.MOD_ID, "album_contents"),
		DataComponentType.<AlbumContents>builder()
			.persistent(AlbumContents.CODEC)
			.networkSynchronized(AlbumContents.STREAM_CODEC)
			.build()
	);

	private ModComponents() {
	}

	public static void init() {
		ItemComponentTooltipProviderRegistry.addLast(CARD);
	}
}
