package io.github.chrhe894.potionbag.menu;

import io.github.chrhe894.potionbag.component.BagPiles;
import io.github.chrhe894.potionbag.component.PotionBagContents;
import io.github.chrhe894.potionbag.item.PotionBagItem;
import io.github.chrhe894.potionbag.network.BagAction;
import io.github.chrhe894.potionbag.network.BagContentsPayload;
import io.github.chrhe894.potionbag.network.BagSounds;
import io.github.chrhe894.potionbag.registry.ModComponents;
import io.github.chrhe894.potionbag.registry.ModMenus;
import java.util.Optional;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Prediction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import org.jspecify.annotations.Nullable;

/**
 * The potion bag screen. The menu itself only contains the player's inventory. The 16 bag cells are drawn by the
 * client screen and are changed through {@link BagAction} packets, so potions never become real stacks of more than
 * one potion. The server is the only place where the bag is changed. After every change it sends the new contents
 * and the held pile to the client.
 *
 * The "held pile" is the pile of potions the player carries on the cursor inside the bag screen. It only exists while
 * the screen is open. When the screen closes, the potions go back into the bag, or into the inventory, or are dropped.
 *
 * The bag is found through the inventory slot it was opened from, so it keeps working if the selected hotbar slot
 * changes. The menu closes if that slot no longer holds a potion bag.
 */
public class PotionBagMenu extends AbstractContainerMenu {
	public static final int GRID_COLUMNS = 4;
	public static final int GRID_ROWS = 4;

	private static final int PLAYER_SLOT_COUNT = 36;
	private static final int INVENTORY_LEFT = 8;
	private static final int INVENTORY_TOP = 103;

	/** Data sent to the client when the menu opens. */
	public record OpenData(int bagInventorySlot, PotionBagContents contents) {
		public static final StreamCodec<RegistryFriendlyByteBuf, OpenData> STREAM_CODEC = StreamCodec.composite(
			ByteBufCodecs.VAR_INT, OpenData::bagInventorySlot,
			PotionBagContents.STREAM_CODEC, OpenData::contents,
			OpenData::new
		);
	}

	private final Inventory inventory;
	private final int bagInventorySlot;
	private PotionBagContents contents;
	private @Nullable ItemStackTemplate held;

	public PotionBagMenu(int containerId, Inventory inventory, OpenData data) {
		super(ModMenus.POTION_BAG, containerId);
		this.inventory = inventory;
		this.bagInventorySlot = data.bagInventorySlot();
		this.contents = data.contents();

		// Same layout and order as the standard inventory: 27 main slots, then the 9 hotbar slots.
		for (int row = 0; row < 3; row++) {
			for (int column = 0; column < 9; column++) {
				int inventoryIndex = column + (row + 1) * 9;
				this.addSlot(this.createPlayerSlot(inventoryIndex, INVENTORY_LEFT + column * 18, INVENTORY_TOP + row * 18, Slot.Section.INVENTORY));
			}
		}
		for (int column = 0; column < 9; column++) {
			this.addSlot(this.createPlayerSlot(column, INVENTORY_LEFT + column * 18, INVENTORY_TOP + 58, Slot.Section.HOTBAR));
		}
	}

	/** The slot that holds the open bag cannot be picked up or filled, so the bag cannot be moved away. */
	private Slot createPlayerSlot(int inventoryIndex, int x, int y, Slot.Section section) {
		if (inventoryIndex == this.bagInventorySlot) {
			return new Slot(this.inventory, inventoryIndex, x, y, section) {
				@Override
				public boolean mayPickup(Player player) {
					return false;
				}

				@Override
				public boolean mayPlace(ItemStack stack) {
					return false;
				}
			};
		}
		return new Slot(this.inventory, inventoryIndex, x, y, section);
	}

	public PotionBagContents getContents() {
		return this.contents;
	}

	/** The pile on the cursor inside the bag screen, or null. */
	public @Nullable ItemStackTemplate getHeld() {
		return this.held;
	}

	/** Called on the client when the server sends the new state. */
	public void setState(PotionBagContents contents, @Nullable ItemStackTemplate held) {
		this.contents = contents;
		this.held = held;
	}

	private ItemStack findBag(Player player) {
		return player.getInventory().getItem(this.bagInventorySlot);
	}

	@Override
	public boolean stillValid(Player player) {
		return this.findBag(player).getItem() instanceof PotionBagItem;
	}

	/** Shift-click on an inventory slot: potions go into the bag, other items move between main inventory and hotbar. */
	@Override
	public ItemStack quickMoveStack(Player player, int slotIndex) {
		if (slotIndex < 0 || slotIndex >= PLAYER_SLOT_COUNT) {
			return ItemStack.EMPTY;
		}
		Slot slot = this.slots.get(slotIndex);
		ItemStack stack = slot.getItem();
		if (stack.isEmpty() || !slot.mayPickup(player)) {
			return ItemStack.EMPTY;
		}

		if (PotionBagContents.isAcceptedPotion(stack)) {
			// Only the server changes the bag. The client waits for the result.
			if (player instanceof ServerPlayer serverPlayer) {
				ItemStack bag = this.findBag(player);
				if (bag.getItem() instanceof PotionBagItem) {
					PotionBagContents.InsertResult result = PotionBagItem.getContents(bag).tryInsert(stack);
					if (result.inserted() > 0) {
						stack.shrink(result.inserted());
						slot.setChanged();
						this.commit(serverPlayer, bag, new BagPiles.State(result.contents(), this.held));
						this.playSound(serverPlayer, true);
					}
				}
			}
			return ItemStack.EMPTY;
		}

		boolean inHotbar = slotIndex >= 27;
		if (inHotbar) {
			this.moveItemStackTo(stack, 0, 27, false);
		} else {
			this.moveItemStackTo(stack, 27, PLAYER_SLOT_COUNT, false);
		}
		slot.setChanged();
		return ItemStack.EMPTY;
	}

	/**
	 * Clicks on the inventory slots while a pile is held. The held pile is not a real item, so the normal cursor logic
	 * must not run: it would pick up the item under the mouse and leave the pile floating along with it. Instead:
	 * <ul>
	 *   <li>a click on an empty slot puts one potion of the pile there,</li>
	 *   <li>a click on a potion bag puts the held potions into that bag, as far as they fit,</li>
	 *   <li>every other click does nothing.</li>
	 * </ul>
	 * The client skips the normal logic too and waits for the server's answer.
	 */
	@Override
	public void clicked(int slotIndex, int buttonNum, ContainerInput containerInput, Player player) {
		if (this.held != null && this.getCarried().isEmpty() && slotIndex >= 0 && slotIndex < PLAYER_SLOT_COUNT) {
			if (containerInput == ContainerInput.PICKUP && player instanceof ServerPlayer serverPlayer) {
				this.placeHeldOnInventorySlot(serverPlayer, slotIndex);
			}
			return;
		}
		super.clicked(slotIndex, buttonNum, containerInput, player);
	}

	private void placeHeldOnInventorySlot(ServerPlayer player, int slotIndex) {
		ItemStackTemplate pile = this.held;
		if (pile == null) {
			return;
		}
		Slot slot = this.slots.get(slotIndex);
		ItemStack target = slot.getItem();

		if (target.getItem() instanceof PotionBagItem) {
			PotionBagContents.InsertResult result = PotionBagItem.getContents(target).tryInsert(PotionBagContents.displayStack(pile));
			if (result.inserted() == 0) {
				BagSounds.playToAll(player, SoundEvents.BUNDLE_INSERT_FAIL, 1.0F, 1.0F);
				return;
			}
			int left = pile.count() - result.inserted();
			ItemStackTemplate newHeld = left > 0 ? pile.withCount(left) : null;
			target.set(ModComponents.BAG_CONTENTS, result.contents());
			if (target == this.findBag(player)) {
				this.contents = result.contents();
			}
			this.held = newHeld;
			slot.setChanged();
			this.sendState(player);
			this.playSound(player, true);
			return;
		}

		if (!target.isEmpty()) {
			return;
		}
		ItemStack potion = PotionBagContents.potionOf(pile);
		if (potion.isEmpty() || !slot.mayPlace(potion)) {
			return;
		}
		slot.setByPlayer(potion);
		this.held = pile.count() > 1 ? pile.withCount(pile.count() - 1) : null;
		this.sendState(player);
		this.playSound(player, false);
	}

	/** Server side only. Applies one action on a cell from the screen. */
	public void handleAction(ServerPlayer player, BagAction action, int cell) {
		ItemStack bag = this.findBag(player);
		if (!(bag.getItem() instanceof PotionBagItem)) {
			player.closeContainer();
			return;
		}
		PotionBagContents current = PotionBagItem.getContents(bag);
		BagPiles.State before = new BagPiles.State(current, this.held);
		ItemStack carried = this.getCarried();

		BagPiles.State after;
		switch (action) {
			case LEFT_CLICK, RIGHT_CLICK -> {
				if (!carried.isEmpty()) {
					this.insertCarried(player, bag, before, carried);
					return;
				}
				after = action == BagAction.LEFT_CLICK ? BagPiles.leftClick(before, cell) : BagPiles.rightClick(before, cell);
			}
			case SCROLL_UP -> after = carried.isEmpty() ? BagPiles.takeOne(before, cell) : before;
			case SCROLL_DOWN -> after = carried.isEmpty() ? BagPiles.placeOne(before, cell) : before;
			case QUICK_TAKE -> {
				this.quickTake(player, bag, before, cell);
				return;
			}
			default -> {
				return;
			}
		}

		if (!after.equals(before)) {
			int potionsBefore = before.contents().potionCount();
			int potionsAfter = after.contents().potionCount();
			this.commit(player, bag, after);
			if (potionsAfter != potionsBefore) {
				this.playSound(player, potionsAfter > potionsBefore);
			}
		}
	}

	/** A single potion on the normal cursor is put into the bag. */
	private void insertCarried(ServerPlayer player, ItemStack bag, BagPiles.State before, ItemStack carried) {
		PotionBagContents.InsertResult result = before.contents().tryInsert(carried);
		if (result.inserted() > 0) {
			carried.shrink(result.inserted());
			this.setCarried(carried.isEmpty() ? ItemStack.EMPTY : carried);
			this.commit(player, bag, new BagPiles.State(result.contents(), before.held()));
			this.playSound(player, true);
		} else if (PotionBagContents.isAcceptedPotion(carried)) {
			BagSounds.playToAll(player, SoundEvents.BUNDLE_INSERT_FAIL, 1.0F, 1.0F);
		}
	}

	/** One potion from a pile goes straight into the inventory. Not possible while a pile is held. */
	private void quickTake(ServerPlayer player, ItemStack bag, BagPiles.State before, int cell) {
		if (before.held() != null) {
			return;
		}
		PotionBagContents.Removal removal = before.contents().removeOneAt(cell);
		if (removal == null) {
			return;
		}
		ItemStack potion = removal.potion();
		this.moveItemStackTo(potion, 0, PLAYER_SLOT_COUNT, true);
		if (potion.isEmpty()) {
			this.commit(player, bag, new BagPiles.State(removal.contents(), null));
			this.playSound(player, false);
		} else {
			BagSounds.playToAll(player, SoundEvents.BUNDLE_INSERT_FAIL, 1.0F, 1.0F);
		}
	}

	/** Saves the contents in the bag item, remembers the state for this menu, and tells the client. */
	private void commit(ServerPlayer player, ItemStack bag, BagPiles.State state) {
		bag.set(ModComponents.BAG_CONTENTS, state.contents());
		this.contents = state.contents();
		this.held = state.held();
		this.sendState(player);
	}

	/** Sends the current contents and held pile to the client, and syncs the inventory slots. */
	private void sendState(ServerPlayer player) {
		ServerPlayNetworking.send(player, new BagContentsPayload(this.containerId, this.contents, Optional.ofNullable(this.held)));
		this.broadcastChanges();
	}

	private void playSound(ServerPlayer player, boolean insert) {
		float pitch = 0.8F + player.getRandom().nextFloat() * 0.4F;
		BagSounds.playToAll(player, insert ? SoundEvents.BOTTLE_FILL : SoundEvents.BOTTLE_EMPTY, 0.8F, pitch);
	}

	/** When the screen closes, the held pile goes back into the bag. Whatever does not fit goes to the player. */
	@Override
	public void removed(Player player) {
		super.removed(player);
		if (!(player instanceof ServerPlayer serverPlayer) || this.held == null) {
			return;
		}

		ItemStackTemplate pile = this.held;
		this.held = null;
		int remaining = pile.count();

		ItemStack bag = this.findBag(player);
		if (bag.getItem() instanceof PotionBagItem) {
			PotionBagContents.InsertResult result = PotionBagItem.getContents(bag).tryInsert(PotionBagContents.displayStack(pile));
			if (result.inserted() > 0) {
				bag.set(ModComponents.BAG_CONTENTS, result.contents());
				this.contents = result.contents();
				remaining -= result.inserted();
			}
		}

		boolean playerGone = serverPlayer.hasDisconnected()
			|| (serverPlayer.isRemoved() && serverPlayer.getRemovalReason() != Entity.RemovalReason.CHANGED_DIMENSION);
		for (int i = 0; i < remaining; i++) {
			ItemStack potion = PotionBagContents.potionOf(pile);
			if (playerGone) {
				serverPlayer.drop(potion, false, Prediction.SERVER_ONLY);
			} else {
				serverPlayer.getInventory().placeItemBackInInventory(potion, Prediction.SERVER_ONLY);
			}
		}
	}
}
