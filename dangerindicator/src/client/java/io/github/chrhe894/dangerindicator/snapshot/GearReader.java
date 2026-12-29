package io.github.chrhe894.dangerindicator.snapshot;

import io.github.chrhe894.dangerindicator.engine.GearScore.ArmorPiece;
import io.github.chrhe894.dangerindicator.engine.GearScore.Weapon;
import io.github.chrhe894.dangerindicator.engine.Material;
import io.github.chrhe894.dangerindicator.engine.WorldSnapshot;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;

/** Reads armor, weapon and kit from the player, as far as the player can see it in the inventory. */
final class GearReader {
	private GearReader() {
	}

	static void read(Player player, WorldSnapshot snapshot) {
		snapshot.armor = new ArmorPiece[] {
			armor(player.getItemBySlot(EquipmentSlot.HEAD)),
			armor(player.getItemBySlot(EquipmentSlot.CHEST)),
			armor(player.getItemBySlot(EquipmentSlot.LEGS)),
			armor(player.getItemBySlot(EquipmentSlot.FEET))
		};

		Weapon bestWeapon = Weapon.NONE;
		boolean bow = false;
		int arrows = 0;
		boolean shield = false;
		boolean bucket = false;

		Inventory inventory = player.getInventory();
		for (int slot = 0; slot < Inventory.INVENTORY_SIZE; slot++) {
			ItemStack stack = inventory.getItem(slot);
			if (stack.isEmpty()) {
				continue;
			}
			boolean hotbar = Inventory.isHotbarSlot(slot);
			if (hotbar) {
				bestWeapon = better(bestWeapon, weapon(stack));
				shield |= stack.is(Items.SHIELD);
				bucket |= stack.is(Items.WATER_BUCKET);
			}
			bow |= stack.is(Items.BOW) || stack.is(Items.CROSSBOW);
			if (stack.is(ItemTags.ARROWS)) {
				arrows += stack.getCount();
			}
		}
		ItemStack offhand = player.getItemBySlot(EquipmentSlot.OFFHAND);
		bestWeapon = better(bestWeapon, weapon(offhand));
		shield |= offhand.is(Items.SHIELD);
		bucket |= offhand.is(Items.WATER_BUCKET);
		bow |= offhand.is(Items.BOW) || offhand.is(Items.CROSSBOW);
		if (offhand.is(ItemTags.ARROWS)) {
			arrows += offhand.getCount();
		}

		snapshot.weapon = bestWeapon;
		snapshot.hasBow = bow;
		snapshot.arrows = arrows;
		snapshot.hasShield = shield;
		snapshot.hasWaterBucket = bucket;
	}

	/** The level of the best Feather Falling, which only works on boots. */
	static int featherFalling(Player player) {
		return level(player.getItemBySlot(EquipmentSlot.FEET), Enchantments.FEATHER_FALLING);
	}

	private static ArmorPiece armor(ItemStack stack) {
		if (stack.isEmpty()) {
			return ArmorPiece.EMPTY;
		}
		Material material = material(stack);
		if (material == Material.NONE) {
			return ArmorPiece.EMPTY;
		}
		return new ArmorPiece(
			material,
			level(stack, Enchantments.PROTECTION),
			level(stack, Enchantments.BLAST_PROTECTION),
			level(stack, Enchantments.FIRE_PROTECTION),
			level(stack, Enchantments.PROJECTILE_PROTECTION)
		);
	}

	private static Weapon weapon(ItemStack stack) {
		if (stack.isEmpty() || !(stack.is(ItemTags.SWORDS) || stack.is(ItemTags.AXES) || stack.is(ItemTags.SPEARS))) {
			return Weapon.NONE;
		}
		Material material = material(stack);
		if (material == Material.NONE) {
			return Weapon.NONE;
		}
		return new Weapon(material, level(stack, Enchantments.SHARPNESS));
	}

	private static Weapon better(Weapon a, Weapon b) {
		return b.value() > a.value() ? b : a;
	}

	/** The material from the item name, such as "iron_helmet" or "stone_sword". Unknown items give NONE. */
	static Material material(ItemStack stack) {
		String name = BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
		if (name.startsWith("netherite_")) {
			return Material.NETHERITE;
		}
		if (name.startsWith("diamond_")) {
			return Material.DIAMOND;
		}
		if (name.startsWith("iron_")) {
			return Material.IRON;
		}
		if (name.startsWith("golden_")) {
			return Material.GOLD;
		}
		if (name.startsWith("copper_") || name.startsWith("chainmail_") || name.startsWith("stone_")) {
			return Material.CHAIN;
		}
		if (name.startsWith("leather_") || name.startsWith("wooden_") || name.startsWith("turtle_")) {
			return Material.LEATHER;
		}
		return Material.NONE;
	}

	static int level(ItemStack stack, ResourceKey<Enchantment> key) {
		for (var entry : stack.getEnchantments().entrySet()) {
			if (entry.getKey().is(key)) {
				return entry.getIntValue();
			}
		}
		return 0;
	}
}
