package io.github.chrhe894.cardalbums.item;

import io.github.chrhe894.cardalbums.card.Album;
import io.github.chrhe894.cardalbums.card.AlbumContents;
import io.github.chrhe894.cardalbums.card.CardId;
import io.github.chrhe894.cardalbums.record.CardRecords;
import io.github.chrhe894.cardalbums.registry.ModComponents;
import io.github.chrhe894.cardalbums.registry.ModItems;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Prediction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

/**
 * An album: the Bestiary or the Pantry. The cards put into an album belong to the player, not to the album item, so every
 * Bestiary the player has shows the same cards. Right-click opens it like a book. Cards are put in like into a bundle: pick
 * up a card and click it on the album, or pick up the album and click it on a card. The album screen can also take a
 * card out or put all cards from the inventory in.
 */
public class AlbumItem extends Item {
	private final Album album;

	public AlbumItem(Album album, Properties properties) {
		super(properties);
		this.album = album;
	}

	public Album album() {
		return this.album;
	}

	/** Right-click opens the album screen on the client. The server has nothing to do: the cards are already synced. */
	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		if (level.isClientSide()) {
			ClientHooks.openAlbum(this.album, hand);
		}
		return InteractionResult.SUCCESS;
	}

	/** A card carried by the mouse, clicked on the album. */
	@Override
	public boolean overrideOtherStackedOnMe(ItemStack self, ItemStack other, Slot slot, ClickAction clickAction, Player player, SlotAccess carriedItem) {
		if (clickAction != ClickAction.PRIMARY || !slot.allowModification(player)) {
			return false;
		}
		return insertFrom(player, other);
	}

	/** The album carried by the mouse, clicked on a card in a slot. */
	@Override
	public boolean overrideStackedOnOther(ItemStack self, Slot slot, ClickAction clickAction, Player player) {
		if (clickAction != ClickAction.PRIMARY || !slot.allowModification(player)) {
			return false;
		}
		return insertFrom(player, slot.getItem());
	}

	/**
	 * Puts one card from the stack into the player's albums, if it belongs to this album and is not in yet. True if the
	 * click was used. The change is made on the server; the client only knows the click was used, and gets the new
	 * inventory and cards from the server.
	 */
	public boolean insertFrom(Player player, ItemStack cardStack) {
		CardId card = cardStack.get(ModComponents.CARD);
		if (card == null || card.album() != this.album) {
			return false;
		}
		AlbumContents placed = CardRecords.placed(player);
		if (placed.contains(card)) {
			return false;
		}
		if (player instanceof ServerPlayer serverPlayer) {
			CardRecords.setPlaced(serverPlayer, placed.with(card));
			cardStack.shrink(1);
			playCardSound(serverPlayer);
		}
		return true;
	}

	/**
	 * Albums made by the first version kept their cards in the item. Such cards are moved to the player the first time the
	 * album is in their inventory; a card the player already has placed comes back as a card item.
	 */
	@Override
	public void inventoryTick(ItemStack stack, ServerLevel level, Entity owner, @Nullable EquipmentSlot slot) {
		AlbumContents old = stack.get(ModComponents.ALBUM_CONTENTS);
		if (old == null || !(owner instanceof ServerPlayer player)) {
			return;
		}
		stack.remove(ModComponents.ALBUM_CONTENTS);
		AlbumContents placed = CardRecords.placed(player);
		for (CardId card : old.ids()) {
			if (placed.contains(card)) {
				player.getInventory().placeItemBackInInventory(CardItem.create(ModItems.CARD, card), Prediction.SERVER_ONLY);
			} else {
				placed = placed.with(card);
			}
		}
		CardRecords.setPlaced(player, placed);
	}

	/** The sound of putting in or taking out a card, played where the player is for everyone, the player included. */
	public static void playCardSound(Player player) {
		player.level().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 0.8F, 1.3F);
	}
}
