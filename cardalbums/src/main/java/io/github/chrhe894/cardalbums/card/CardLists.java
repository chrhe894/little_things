package io.github.chrhe894.cardalbums.card;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SpawnEggItem;

/**
 * What the albums contain.
 *
 * <ul>
 * <li>The Bestiary: every kind of mob that has a spawn egg, read from the game registry, so mobs added by other mods are
 * included. Grouped into bosses, hostile (the "monster" category) and passive (the rest).</li>
 * <li>The Pantry: the 40 foods of the advancement "A Balanced Diet", in the same order.</li>
 * </ul>
 */
public final class CardLists {
	/** The groups of the Bestiary, in the order the album shows them. */
	public enum Group {
		HOSTILE,
		PASSIVE,
		BOSS
	}

	/** One Bestiary entry. */
	public record MobEntry(Identifier id, EntityType<?> type, Group group) {
	}

	private static final Set<String> BOSSES = Set.of("minecraft:ender_dragon", "minecraft:wither", "minecraft:elder_guardian", "minecraft:warden");

	/** The foods of "A Balanced Diet" (the list EDIBLE_ITEMS in the game's VanillaHusbandryAdvancements), in its order. */
	private static final List<Item> FOODS = List.of(
		Items.APPLE, Items.MUSHROOM_STEW, Items.BREAD, Items.PORKCHOP, Items.COOKED_PORKCHOP, Items.GOLDEN_APPLE,
		Items.ENCHANTED_GOLDEN_APPLE, Items.COD, Items.SALMON, Items.TROPICAL_FISH, Items.PUFFERFISH, Items.COOKED_COD,
		Items.COOKED_SALMON, Items.COOKIE, Items.MELON_SLICE, Items.BEEF, Items.COOKED_BEEF, Items.CHICKEN, Items.COOKED_CHICKEN,
		Items.ROTTEN_FLESH, Items.SPIDER_EYE, Items.CARROT, Items.POTATO, Items.BAKED_POTATO, Items.POISONOUS_POTATO,
		Items.GOLDEN_CARROT, Items.PUMPKIN_PIE, Items.RABBIT, Items.COOKED_RABBIT, Items.RABBIT_STEW, Items.MUTTON,
		Items.COOKED_MUTTON, Items.CHORUS_FRUIT, Items.BEETROOT, Items.BEETROOT_SOUP, Items.DRIED_KELP, Items.SUSPICIOUS_STEW,
		Items.SWEET_BERRIES, Items.HONEY_BOTTLE, Items.GLOW_BERRIES
	);

	private static List<MobEntry> mobs;

	private CardLists() {
	}

	public static List<Item> foods() {
		return FOODS;
	}

	public static boolean isFood(Item item) {
		return FOODS.contains(item);
	}

	/** The Bestiary, built the first time it is asked for (the registries are complete by then). Sorted by group, then name. */
	public static synchronized List<MobEntry> mobs() {
		if (mobs == null) {
			List<MobEntry> list = new ArrayList<>();
			for (EntityType<?> type : BuiltInRegistries.ENTITY_TYPE) {
				// Only real spawn eggs: boats, minecarts and armor stands also carry the entity they place.
				if (SpawnEggItem.byId(type).filter(egg -> egg.value() instanceof SpawnEggItem).isEmpty()) {
					continue;
				}
				Identifier id = BuiltInRegistries.ENTITY_TYPE.getKey(type);
				list.add(new MobEntry(id, type, groupOf(id, type)));
			}
			list.sort(Comparator.comparing((MobEntry e) -> e.group()).thenComparing(e -> e.id().getPath()));
			mobs = List.copyOf(list);
		}
		return mobs;
	}

	/** The Bestiary entry for this kind of mob, or null if it has no card. */
	public static MobEntry mob(EntityType<?> type) {
		for (MobEntry entry : mobs()) {
			if (entry.type() == type) {
				return entry;
			}
		}
		return null;
	}

	/** Every card of an album, in album order. */
	public static List<CardId> cards(Album album) {
		List<CardId> cards = new ArrayList<>();
		if (album == Album.BESTIARY) {
			for (MobEntry entry : mobs()) {
				cards.add(new CardId(album, entry.id()));
			}
		} else {
			for (Item food : FOODS) {
				cards.add(new CardId(album, BuiltInRegistries.ITEM.getKey(food)));
			}
		}
		return cards;
	}

	public static boolean exists(CardId card) {
		return cards(card.album()).contains(card);
	}

	private static Group groupOf(Identifier id, EntityType<?> type) {
		if (BOSSES.contains(id.toString())) {
			return Group.BOSS;
		}
		return type.getCategory() == MobCategory.MONSTER ? Group.HOSTILE : Group.PASSIVE;
	}
}
