package io.github.chrhe894.cardalbums.client;

import io.github.chrhe894.cardalbums.card.Album;
import io.github.chrhe894.cardalbums.card.CardId;
import io.github.chrhe894.cardalbums.item.AlbumItem;
import io.github.chrhe894.cardalbums.record.CardRecords;
import io.github.chrhe894.cardalbums.registry.ModComponents;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.fabricmc.fabric.api.client.rendering.v1.ExtractItemDecorationsCallback;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;

/**
 * Draws the 3D mob on a mob card wherever the card is shown in a screen slot (inventory, hotbar, chests). The card's own
 * model shows only the frame there. If the mob cannot be made, the spawn egg is drawn instead.
 */
final class CardIcons {
	private CardIcons() {
	}

	static void init() {
		// The album tooltip: how many cards the player has put in.
		ItemTooltipCallback.EVENT.register((stack, context, flag, lines) -> {
			Minecraft minecraft = Minecraft.getInstance();
			if (stack.getItem() instanceof AlbumItem album && minecraft.player != null) {
				long count = CardRecords.placed(minecraft.player).count(album.album());
				lines.add(Math.min(1, lines.size()), Component.translatable("item.cardalbums.album.count", count).withStyle(ChatFormatting.GRAY));
			}
		});
		ExtractItemDecorationsCallback.EVENT.register((graphics, font, stack, x, y) -> {
			CardId card = stack.get(ModComponents.CARD);
			if (card == null || card.album() != Album.BESTIARY) {
				return;
			}
			EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getValue(card.id());
			if (type == null) {
				return;
			}
			if (!MobPortraits.shared().draw(graphics, type, x, y, x + 16, y + 16, true)) {
				SpawnEggItem.byId(type).ifPresent(egg -> graphics.item(new ItemStack(egg), x, y));
			}
		});
	}
}
