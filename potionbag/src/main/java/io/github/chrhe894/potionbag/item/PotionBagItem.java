package io.github.chrhe894.potionbag.item;

import io.github.chrhe894.potionbag.component.PotionBagContents;
import io.github.chrhe894.potionbag.registry.ModComponents;
import io.github.chrhe894.potionbag.menu.PotionBagMenu;
import net.fabricmc.fabric.api.menu.v1.ExtendedMenuProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import java.util.Optional;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * The potion bag. Its contents are in the {@link ModComponents#BAG_CONTENTS} component.
 *
 * Like a bundle, it reacts to inventory clicks:
 * <ul>
 *   <li>Click a potion onto the bag (bag in a slot, potion on the cursor): the potion goes into the bag.</li>
 *   <li>Right-click the bag with an empty cursor: one potion comes out onto the cursor.</li>
 *   <li>Click a potion in a slot while holding the bag on the cursor: the potion goes into the bag.</li>
 *   <li>Right-click an empty slot while holding the bag on the cursor: one potion is put in the slot.</li>
 * </ul>
 * Potions are taken out of the last slot. Right-click with the bag in hand opens the 16-slot screen, where the order
 * of the slots can be changed.
 */
public class PotionBagItem extends Item {
	public PotionBagItem(Item.Properties properties) {
		super(properties);
	}

	public static PotionBagContents getContents(ItemStack bag) {
		return bag.getOrDefault(ModComponents.BAG_CONTENTS, PotionBagContents.EMPTY);
	}

	/** Right-click with the bag in hand opens the screen. */
	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		if (player instanceof ServerPlayer serverPlayer) {
			int inventorySlot = hand == InteractionHand.MAIN_HAND ? player.getInventory().getSelectedSlot() : Inventory.SLOT_OFFHAND;
			PotionBagMenu.OpenData data = new PotionBagMenu.OpenData(inventorySlot, getContents(player.getItemInHand(hand)));
			serverPlayer.openMenu(new ExtendedMenuProvider<PotionBagMenu.OpenData>() {
				@Override
				public PotionBagMenu.OpenData getScreenOpeningData(ServerPlayer opener) {
					return data;
				}

				@Override
				public Component getDisplayName() {
					return Component.translatable("item.potionbag.potion_bag");
				}

				@Override
				public @Nullable AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player menuPlayer) {
					return new PotionBagMenu(containerId, inventory, data);
				}
			});
		}
		return InteractionResult.SUCCESS;
	}

	/** The grid of potions shown in the tooltip. An empty bag has no picture. */
	@Override
	public Optional<TooltipComponent> getTooltipImage(ItemStack itemStack) {
		PotionBagContents contents = getContents(itemStack);
		return contents.isEmpty() ? Optional.empty() : Optional.of(new PotionBagTooltip(contents));
	}

	/** The bag is on the cursor and was clicked onto a slot. {@code self} is the bag, the slot holds the other item. */
	@Override
	public boolean overrideStackedOnOther(ItemStack self, Slot slot, ClickAction clickAction, Player player) {
		ItemStack other = slot.getItem();

		if (clickAction == ClickAction.PRIMARY && PotionBagContents.isAcceptedPotion(other)) {
			if (!slot.allowModification(player)) {
				playFailSound(player);
				return true;
			}
			PotionBagContents.InsertResult result = getContents(self).tryInsert(other);
			if (result.inserted() == 0) {
				playFailSound(player);
				return true;
			}
			slot.tryRemove(result.inserted(), result.inserted(), player);
			self.set(ModComponents.BAG_CONTENTS, result.contents());
			playInsertSound(player);
			refreshMenu(player);
			return true;
		}

		if (clickAction == ClickAction.SECONDARY && other.isEmpty()) {
			PotionBagContents.Removal removal = getContents(self).removeOne();
			if (removal == null) {
				return false;
			}
			ItemStack leftover = slot.safeInsert(removal.potion());
			if (!leftover.isEmpty()) {
				playFailSound(player);
				return true;
			}
			self.set(ModComponents.BAG_CONTENTS, removal.contents());
			playRemoveSound(player);
			refreshMenu(player);
			return true;
		}

		return false;
	}

	/** The bag is in a slot and the cursor item was clicked onto it. {@code self} is the bag, {@code other} the cursor item. */
	@Override
	public boolean overrideOtherStackedOnMe(ItemStack self, ItemStack other, Slot slot, ClickAction clickAction, Player player, SlotAccess carriedItem) {
		if (clickAction == ClickAction.PRIMARY && PotionBagContents.isAcceptedPotion(other)) {
			if (!slot.allowModification(player)) {
				playFailSound(player);
				return true;
			}
			PotionBagContents.InsertResult result = getContents(self).tryInsert(other);
			if (result.inserted() == 0) {
				playFailSound(player);
				return true;
			}
			other.shrink(result.inserted());
			self.set(ModComponents.BAG_CONTENTS, result.contents());
			playInsertSound(player);
			refreshMenu(player);
			return true;
		}

		if (clickAction == ClickAction.SECONDARY && other.isEmpty() && slot.allowModification(player)) {
			PotionBagContents.Removal removal = getContents(self).removeOne();
			if (removal == null) {
				return false;
			}
			carriedItem.set(removal.potion());
			self.set(ModComponents.BAG_CONTENTS, removal.contents());
			playRemoveSound(player);
			refreshMenu(player);
			return true;
		}

		return false;
	}

	private static void playInsertSound(Player player) {
		player.playSound(SoundEvents.BOTTLE_FILL, 0.8F, 0.8F + player.level().getRandom().nextFloat() * 0.4F);
	}

	private static void playRemoveSound(Player player) {
		player.playSound(SoundEvents.BOTTLE_EMPTY, 0.8F, 0.8F + player.level().getRandom().nextFloat() * 0.4F);
	}

	private static void playFailSound(Player player) {
		player.playSound(SoundEvents.BUNDLE_INSERT_FAIL);
	}

	/** Tells the open menu that an inventory slot changed so it is sent to the client. */
	private static void refreshMenu(Player player) {
		if (player.containerMenu != null) {
			player.containerMenu.slotsChanged(player.getInventory());
		}
	}
}
