package io.github.chrhe894.cardalbums.item;

import io.github.chrhe894.cardalbums.card.Album;
import io.github.chrhe894.cardalbums.card.AlbumContents;
import io.github.chrhe894.cardalbums.card.CardId;
import io.github.chrhe894.cardalbums.registry.ModComponents;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * An album: the Bestiary or the Pantry. Right-click opens it like a book. Cards are put in from the inventory like into a
 * bundle: pick up a card and click it on the album, or pick up the album and click it on a card. The album screen can
 * also take a card out or put all cards from the inventory in.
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

	public static AlbumContents contents(ItemStack album) {
		return album.getOrDefault(ModComponents.ALBUM_CONTENTS, AlbumContents.EMPTY);
	}

	/** Right-click opens the album screen on the client. The server has nothing to do: the record is already synced. */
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
		return insertFrom(self, other, player);
	}

	/** The album carried by the mouse, clicked on a card in a slot. */
	@Override
	public boolean overrideStackedOnOther(ItemStack self, Slot slot, ClickAction clickAction, Player player) {
		if (clickAction != ClickAction.PRIMARY || !slot.allowModification(player)) {
			return false;
		}
		return insertFrom(self, slot.getItem(), player);
	}

	/** Moves one card from the stack into the album, if it belongs there and is not in it yet. True if the click was used. */
	public boolean insertFrom(ItemStack albumStack, ItemStack cardStack, Player player) {
		CardId card = cardStack.get(ModComponents.CARD);
		if (card == null || card.album() != this.album) {
			return false;
		}
		AlbumContents contents = contents(albumStack);
		if (contents.contains(card)) {
			return false;
		}
		albumStack.set(ModComponents.ALBUM_CONTENTS, contents.with(card));
		cardStack.shrink(1);
		player.playSound(SoundEvents.BOOK_PAGE_TURN.value(), 0.8F, 1.3F);
		return true;
	}

	/** The sound of putting in or taking out a card, played where the player is for everyone, the player included. */
	public static void playCardSound(Player player) {
		player.level().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 0.8F, 1.3F);
	}
}
