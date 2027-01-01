package io.github.chrhe894.cardalbums.card;

import io.github.chrhe894.cardalbums.CardAlbums;
import io.github.chrhe894.cardalbums.item.CardItem;
import io.github.chrhe894.cardalbums.record.CardRecord;
import io.github.chrhe894.cardalbums.record.CardRecords;
import io.github.chrhe894.cardalbums.registry.ModComponents;
import io.github.chrhe894.cardalbums.registry.ModItems;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityCombatEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Prediction;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Gives cards: on the first kill of a kind of mob, on the first meal of one of the 40 foods, and again after a death. */
public final class CardGiver {
	private CardGiver() {
	}

	public static void init() {
		// The event gives the player that gets the kill credit, so a boss card goes to one player only.
		ServerEntityCombatEvents.AFTER_KILLED_OTHER_ENTITY.register((level, killer, killed, source) -> {
			if (killer instanceof ServerPlayer player) {
				CardLists.MobEntry entry = CardLists.mob(killed.getType());
				if (entry != null) {
					give(player, new CardId(Album.BESTIARY, entry.id()));
				}
			}
		});
	}

	/** Called by the eat mixin when a server player has eaten something. */
	public static void onEaten(ServerPlayer player, Item item) {
		if (CardLists.isFood(item)) {
			give(player, new CardId(Album.PANTRY, BuiltInRegistries.ITEM.getKey(item)));
		}
	}

	/** Gives the card if the record allows it (never given, or lost by dying), and records it. */
	public static boolean give(ServerPlayer player, CardId card) {
		CardRecord record = CardRecords.get(player);
		if (!record.canGive(card)) {
			return false;
		}
		CardRecords.set(player, record.withGiven(card));
		ItemStack stack = CardItem.create(ModItems.CARD, card);
		// Into the inventory, or at the player's feet when it is full.
		player.getInventory().placeItemBackInInventory(stack, Prediction.SERVER_ONLY);
		player.connection.send(new ClientboundSoundPacket(
			SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, player.getX(), player.getY(), player.getZ(), 1.0F, 1.2F, player.getRandom().nextLong()
		));
		player.sendSystemMessage(Component.translatable("message.cardalbums.new_card", card.displayName()).withStyle(ChatFormatting.GOLD));
		CardAlbums.LOGGER.debug("Gave card {} to {}", card.key(), player.getName().getString());
		return true;
	}

	/** Called by the death mixin just before the inventory drops: the cards carried are recorded as lost. */
	public static void onDropInventory(ServerPlayer player) {
		List<CardId> carried = new ArrayList<>();
		Inventory inventory = player.getInventory();
		for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
			ItemStack stack = inventory.getItem(slot);
			CardId card = stack.get(ModComponents.CARD);
			if (card != null) {
				carried.add(card);
			}
			// The cards in a carried album are lost with it.
			AlbumContents contents = stack.get(ModComponents.ALBUM_CONTENTS);
			if (contents != null) {
				carried.addAll(contents.ids());
			}
		}
		if (!carried.isEmpty()) {
			CardRecords.set(player, CardRecords.get(player).withLost(carried));
		}
	}
}
