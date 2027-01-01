package io.github.chrhe894.cardalbums.card;

import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipProvider;

/**
 * Which card: the album and the mob or food it stands for, such as the Bestiary card for {@code minecraft:creeper}. It is
 * stored as the text {@code bestiary/minecraft:creeper}. As an item component it adds the album to the tooltip.
 */
public record CardId(Album album, Identifier id) implements TooltipProvider {
	public String key() {
		return album.key() + "/" + id;
	}

	/** Reads a key made by {@link #key()}, or returns null if it is not valid. */
	public static CardId parse(String key) {
		int slash = key.indexOf('/');
		if (slash <= 0) {
			return null;
		}
		Album album = Album.byKey(key.substring(0, slash));
		Identifier id = Identifier.tryParse(key.substring(slash + 1));
		return album == null || id == null ? null : new CardId(album, id);
	}

	/** The name of the mob or the food, such as "Creeper" or "Baked Potato". */
	public Component displayName() {
		if (album == Album.BESTIARY) {
			EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getValue(id);
			return type != null ? type.getDescription() : Component.literal(id.toString());
		}
		Item item = BuiltInRegistries.ITEM.getValue(id);
		return item != null ? new ItemStack(item).getHoverName() : Component.literal(id.toString());
	}

	@Override
	public void addToTooltip(Item.TooltipContext context, Consumer<Component> consumer, TooltipFlag flag, DataComponentGetter components) {
		consumer.accept(Component.translatable("item.cardalbums.card.album." + album.key()).withStyle(ChatFormatting.GRAY));
	}
}
