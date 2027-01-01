package io.github.chrhe894.cardalbums.network;

import io.github.chrhe894.cardalbums.card.AlbumContents;
import io.github.chrhe894.cardalbums.card.CardId;
import io.github.chrhe894.cardalbums.item.AlbumItem;
import io.github.chrhe894.cardalbums.item.CardItem;
import io.github.chrhe894.cardalbums.registry.ModComponents;
import io.github.chrhe894.cardalbums.registry.ModItems;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Prediction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

/** The album screen's actions, checked and done on the server. */
public final class AlbumNetworking {
	private AlbumNetworking() {
	}

	public static void init() {
		PayloadTypeRegistry.serverboundPlay().register(AlbumActionPayload.TYPE, AlbumActionPayload.CODEC);
		ServerPlayNetworking.registerGlobalReceiver(AlbumActionPayload.TYPE, (payload, context) -> handle(context.player(), payload));
	}

	private static void handle(ServerPlayer player, AlbumActionPayload payload) {
		ItemStack albumStack = player.getItemInHand(payload.offhand() ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND);
		if (!(albumStack.getItem() instanceof AlbumItem albumItem)) {
			return;
		}
		if (payload.action() == AlbumActionPayload.PUT_IN_ALL) {
			boolean any = false;
			Inventory inventory = player.getInventory();
			for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
				ItemStack stack = inventory.getItem(slot);
				// A stack of several identical cards gives one; the rest stay in the inventory.
				if (!stack.isEmpty() && stack != albumStack && albumItem.insertFrom(albumStack, stack, player)) {
					any = true;
				}
			}
			if (any) {
				AlbumItem.playCardSound(player);
			}
		} else if (payload.action() == AlbumActionPayload.TAKE_OUT) {
			CardId card = CardId.parse(payload.card());
			AlbumContents contents = AlbumItem.contents(albumStack);
			if (card == null || !contents.contains(card)) {
				return;
			}
			albumStack.set(ModComponents.ALBUM_CONTENTS, contents.without(card));
			player.getInventory().placeItemBackInInventory(CardItem.create(ModItems.CARD, card), Prediction.SERVER_ONLY);
			AlbumItem.playCardSound(player);
		}
	}
}
