package io.github.chrhe894.cardalbums.record;

import io.github.chrhe894.cardalbums.CardAlbums;
import io.github.chrhe894.cardalbums.item.AlbumItem;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Prediction;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

/**
 * Albums survive death: when a player dies, the albums are taken out of the inventory before it drops, kept with the
 * player (saved with the world, in case the game is closed on the death screen), and given back on respawn.
 */
public final class KeptAlbums {
	private static final AttachmentType<List<ItemStack>> KEPT = AttachmentRegistry.create(
		Identifier.fromNamespaceAndPath(CardAlbums.MOD_ID, "kept_albums"),
		builder -> builder.persistent(ItemStack.CODEC.listOf()).copyOnDeath()
	);

	private KeptAlbums() {
	}

	public static void init() {
		ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> giveBack(newPlayer));
		// Also when joining, in case the player left on the death screen and the respawn happened without this event.
		ServerPlayerEvents.JOIN.register(KeptAlbums::giveBack);
	}

	/** Moves every album from the dying player's inventory to the kept list. */
	public static void takeFrom(ServerPlayer player) {
		List<ItemStack> kept = new ArrayList<>(player.getAttachedOrElse(KEPT, List.of()));
		Inventory inventory = player.getInventory();
		for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
			ItemStack stack = inventory.getItem(slot);
			if (stack.getItem() instanceof AlbumItem) {
				kept.add(stack.copy());
				inventory.setItem(slot, ItemStack.EMPTY);
			}
		}
		if (!kept.isEmpty()) {
			player.setAttached(KEPT, List.copyOf(kept));
		}
	}

	private static void giveBack(ServerPlayer player) {
		if (player.isDeadOrDying()) {
			return;
		}
		List<ItemStack> kept = player.getAttached(KEPT);
		if (kept == null || kept.isEmpty()) {
			return;
		}
		player.removeAttached(KEPT);
		for (ItemStack album : kept) {
			player.getInventory().placeItemBackInInventory(album.copy(), Prediction.SERVER_ONLY);
		}
	}
}
