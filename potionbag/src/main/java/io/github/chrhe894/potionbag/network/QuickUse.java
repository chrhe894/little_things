package io.github.chrhe894.potionbag.network;

import io.github.chrhe894.potionbag.component.PotionBagContents;
import io.github.chrhe894.potionbag.item.PotionBagItem;
import io.github.chrhe894.potionbag.menu.PotionBagMenu;
import io.github.chrhe894.potionbag.registry.ModComponents;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.Prediction;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownLingeringPotion;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownSplashPotion;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.LingeringPotionItem;
import net.minecraft.world.item.component.Consumable;

/**
 * The quick drink and quick throw keys. Everything happens on the server. The client only says which key was pressed.
 *
 * The bag is the one in the selected hotbar slot, else the one in the offhand, else the first one in the inventory (see
 * {@code findBag}). The potion is the first slot that holds a suitable potion: drinkable for the drink key, splash or
 * lingering for the throw key.
 *
 * Throwing is instant. Drinking takes as long as a normal potion (see {@link QuickDrinking}): the key starts the drink,
 * and the potion is taken out of the bag and used when the drink is finished. Both keys share one cooldown, which also
 * shows on the bag item. The cooldown starts when the drink starts, and is removed if the drink is cancelled.
 */
public final class QuickUse {
	/** Cooldown shared by quick drink and quick throw, in ticks. 60 ticks is 3 seconds. */
	public static final int COOLDOWN_TICKS = 60;

	private QuickUse() {
	}

	public static void handle(ServerPlayer player, QuickAction action) {
		if (!player.isAlive() || player.isSpectator() || player.containerMenu instanceof PotionBagMenu) {
			return;
		}
		if (!(player.level() instanceof ServerLevel level)) {
			return;
		}
		ItemStack bag = findBag(player);
		if (bag.isEmpty() || player.getCooldowns().isOnCooldown(bag) || QuickDrinking.isDrinking(player)) {
			return;
		}

		PotionBagContents contents = PotionBagItem.getContents(bag);
		int index = contents.firstSlotWhere(action == QuickAction.DRINK ? PotionBagContents::isDrinkable : PotionBagContents::isThrowable);
		if (index < 0) {
			String key = action == QuickAction.DRINK ? "message.potionbag.no_drinkable" : "message.potionbag.no_throwable";
			player.sendOverlayMessage(Component.translatable(key));
			return;
		}

		if (action == QuickAction.DRINK) {
			// The potion stays in the bag until the drink is finished, so a cancelled drink loses nothing.
			ItemStack potion = PotionBagContents.potionOf(contents.slots().get(index));
			if (QuickDrinking.start(player, potion)) {
				player.getCooldowns().addCooldown(bag, COOLDOWN_TICKS);
				return;
			}
		}

		PotionBagContents.Removal removal = contents.removeOneAt(index);
		if (removal == null) {
			return;
		}
		if (action == QuickAction.DRINK) {
			drink(level, player, removal.potion());
		} else {
			throwPotion(level, player, removal.potion());
		}
		bag.set(ModComponents.BAG_CONTENTS, removal.contents());
		player.getCooldowns().addCooldown(bag, COOLDOWN_TICKS);
	}

	/**
	 * Called when the drinking delay is over. Takes one potion of the same kind out of the bag (found again now, since
	 * the bag may have changed during the drink) and applies it. If the bag or the potion is gone, nothing happens.
	 */
	static void completeDrink(ServerPlayer player, ItemStack drinking) {
		if (!(player.level() instanceof ServerLevel level)) {
			return;
		}
		ItemStack bag = findBag(player);
		if (bag.isEmpty()) {
			QuickDrinking.cancel(player);
			return;
		}
		PotionBagContents contents = PotionBagItem.getContents(bag);
		int index = contents.firstSlotWhere(candidate -> ItemStack.isSameItemSameComponents(candidate, drinking));
		PotionBagContents.Removal removal = index < 0 ? null : contents.removeOneAt(index);
		if (removal == null) {
			player.sendOverlayMessage(Component.translatable("message.potionbag.drink_cancelled"));
			clearCooldown(player);
			return;
		}
		drink(level, player, removal.potion());
		bag.set(ModComponents.BAG_CONTENTS, removal.contents());
	}

	/** Removes the shared cooldown from the bag the keys would use. */
	static void clearCooldown(Player player) {
		ItemStack bag = findBag(player);
		if (!bag.isEmpty()) {
			player.getCooldowns().removeCooldown(player.getCooldowns().getCooldownGroup(bag));
		}
	}

	/** Uses a potion like vanilla: effects, drinking sound and statistics. The empty bottle goes to the player. */
	private static void drink(ServerLevel level, ServerPlayer player, ItemStack potion) {
		Consumable consumable = potion.get(DataComponents.CONSUMABLE);
		ItemStack remainder = potion.finishUsingItem(level, player);
		// Vanilla plays the sound at the end of the drink to the other players only, so the player's own copy is added.
		if (consumable != null) {
			BagSounds.playDrinkingToPlayerOnly(player, consumable);
		}
		// In creative mode vanilla does not consume the potion, and the "remainder" is the unchanged potion itself.
		// It must not be handed to the player. Only in survival is the remainder the empty glass bottle.
		if (!remainder.isEmpty() && !player.hasInfiniteMaterials()) {
			player.getInventory().placeItemBackInInventory(remainder, Prediction.SERVER_ONLY);
		}
	}

	/**
	 * The bag the keys use, in this order: the bag in the selected hotbar slot, then the bag in the offhand, then the
	 * first bag anywhere in the main inventory. With several bags, hold the one you want.
	 */
	private static ItemStack findBag(Player player) {
		Inventory inventory = player.getInventory();

		ItemStack selected = inventory.getItem(inventory.getSelectedSlot());
		if (selected.getItem() instanceof PotionBagItem) {
			return selected;
		}
		ItemStack offhand = inventory.getItem(Inventory.SLOT_OFFHAND);
		if (offhand.getItem() instanceof PotionBagItem) {
			return offhand;
		}
		for (int i = 0; i < 36; i++) {
			if (inventory.getItem(i).getItem() instanceof PotionBagItem) {
				return inventory.getItem(i);
			}
		}
		return ItemStack.EMPTY;
	}

	/** Throws the potion like a normal throw: same speed, angle and sound as the vanilla potion items. */
	private static void throwPotion(ServerLevel level, ServerPlayer player, ItemStack potion) {
		boolean lingering = potion.getItem() instanceof LingeringPotionItem;
		float pitch = 0.4F / (level.getRandom().nextFloat() * 0.4F + 0.8F);
		level.playSound(
			null, player.getX(), player.getY(), player.getZ(),
			lingering ? SoundEvents.LINGERING_POTION_THROW : SoundEvents.SPLASH_POTION_THROW,
			lingering ? SoundSource.NEUTRAL : SoundSource.PLAYERS,
			0.5F, pitch
		);
		if (lingering) {
			Projectile.spawnProjectileFromRotation(ThrownLingeringPotion::new, level, potion, player, -20.0F, 0.5F, 1.0F);
		} else {
			Projectile.spawnProjectileFromRotation(ThrownSplashPotion::new, level, potion, player, -20.0F, 0.5F, 1.0F);
		}
		player.awardStat(Stats.ITEM_USED.get(potion.getItem()));
	}
}
