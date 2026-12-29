package io.github.chrhe894.potionbag.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.PotionItem;
import net.minecraft.world.item.ThrowablePotionItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipProvider;

/**
 * What a potion bag holds: up to {@value #MAX_SLOTS} slots, each with one kind of potion and a count of up to
 * {@value #MAX_PER_SLOT}. The order of the list is the slot order, so the first entry is the first slot.
 *
 * Potions are stored as {@link ItemStackTemplate} (item, count, data) and not as real item stacks, because real stacks
 * of potions cannot be larger than 1. The class is immutable.
 */
public final class PotionBagContents implements TooltipProvider {
	public static final int MAX_SLOTS = 16;
	public static final int MAX_PER_SLOT = 16;

	public static final PotionBagContents EMPTY = new PotionBagContents(List.of());

	public static final Codec<PotionBagContents> CODEC = ItemStackTemplate.CODEC.listOf()
		.flatXmap(PotionBagContents::validate, contents -> DataResult.success(contents.slots));

	public static final StreamCodec<RegistryFriendlyByteBuf, PotionBagContents> STREAM_CODEC = ItemStackTemplate.STREAM_CODEC
		.apply(ByteBufCodecs.list(MAX_SLOTS))
		.map(PotionBagContents::new, contents -> contents.slots);

	private final List<ItemStackTemplate> slots;

	public PotionBagContents(List<ItemStackTemplate> slots) {
		this.slots = List.copyOf(slots);
	}

	private static DataResult<PotionBagContents> validate(List<ItemStackTemplate> slots) {
		if (slots.size() > MAX_SLOTS) {
			return DataResult.error(() -> "A potion bag holds at most " + MAX_SLOTS + " slots, found " + slots.size());
		}
		for (ItemStackTemplate slot : slots) {
			if (slot.count() > MAX_PER_SLOT) {
				return DataResult.error(() -> "A potion bag slot holds at most " + MAX_PER_SLOT + " potions, found " + slot.count());
			}
		}
		return DataResult.success(new PotionBagContents(slots));
	}

	/** Result of {@link #tryInsert}: the new contents and how many potions of the stack were taken. */
	public record InsertResult(PotionBagContents contents, int inserted) {
	}

	/** Result of {@link #removeOne}: the new contents and the single potion that was taken out. */
	public record Removal(PotionBagContents contents, ItemStack potion) {
	}

	/**
	 * One potion of this slot as a normal, valid item stack (count 1).
	 * {@link ItemStackTemplate#create()} must not be used on a slot directly: it refuses a count above the item's
	 * stack size, and potions stack to 1, so it would return an empty stack for any slot with 2 or more potions.
	 */
	public static ItemStack potionOf(ItemStackTemplate slot) {
		return slot.withCount(1).create();
	}

	/**
	 * The potion with the slot's count, for drawing the slot and its count in the screen only. Such a stack is larger
	 * than a potion stack may be, so it is never stored, sent or given to the player.
	 */
	public static ItemStack displayStack(ItemStackTemplate slot) {
		ItemStack stack = potionOf(slot);
		if (!stack.isEmpty()) {
			stack.setCount(slot.count());
		}
		return stack;
	}

	/** True for splash and lingering potions, which are thrown. */
	public static boolean isThrowable(ItemStack stack) {
		return !stack.isEmpty() && stack.getItem() instanceof ThrowablePotionItem;
	}

	/** True for potions that are drunk (not splash or lingering). */
	public static boolean isDrinkable(ItemStack stack) {
		return isAcceptedPotion(stack) && !isThrowable(stack);
	}

	/** The index of the first slot whose potion passes the test, or -1. */
	public int firstSlotWhere(Predicate<ItemStack> test) {
		for (int i = 0; i < this.slots.size(); i++) {
			if (test.test(potionOf(this.slots.get(i)))) {
				return i;
			}
		}
		return -1;
	}

	/** True for drinkable, splash and lingering potions (all are {@link PotionItem}). Tipped arrows are not accepted. */
	public static boolean isAcceptedPotion(ItemStack stack) {
		return !stack.isEmpty() && stack.getItem() instanceof PotionItem;
	}

	/**
	 * Adds as many potions of the stack as fit. Potions go first into an existing slot with an identical potion
	 * that is not full, and then into a new slot if there are fewer than {@value #MAX_SLOTS}.
	 * The stack itself is not changed. The caller removes {@code inserted} potions from it.
	 */
	public InsertResult tryInsert(ItemStack potion) {
		if (!isAcceptedPotion(potion)) {
			return new InsertResult(this, 0);
		}

		List<ItemStackTemplate> updated = new ArrayList<>(this.slots);
		int remaining = potion.getCount();
		int inserted = 0;

		for (int i = 0; i < updated.size() && remaining > 0; i++) {
			ItemStackTemplate slot = updated.get(i);
			if (slot.count() < MAX_PER_SLOT && ItemStack.isSameItemSameComponents(potionOf(slot), potion)) {
				int add = Math.min(remaining, MAX_PER_SLOT - slot.count());
				updated.set(i, slot.withCount(slot.count() + add));
				remaining -= add;
				inserted += add;
			}
		}
		while (remaining > 0 && updated.size() < MAX_SLOTS) {
			int add = Math.min(remaining, MAX_PER_SLOT);
			updated.add(ItemStackTemplate.fromNonEmptyStack(potion, add));
			remaining -= add;
			inserted += add;
		}

		return inserted == 0 ? new InsertResult(this, 0) : new InsertResult(new PotionBagContents(updated), inserted);
	}

	/** Takes one potion out of the last slot, or returns null if the bag is empty. */
	public Removal removeOne() {
		return this.removeOneAt(this.slots.size() - 1);
	}

	/** Takes one potion out of the given slot, or returns null if there is no such slot. */
	public Removal removeOneAt(int index) {
		if (index < 0 || index >= this.slots.size()) {
			return null;
		}
		ItemStackTemplate slot = this.slots.get(index);
		ItemStack potion = potionOf(slot);

		List<ItemStackTemplate> updated = new ArrayList<>(this.slots);
		if (slot.count() <= 1) {
			updated.remove(index);
		} else {
			updated.set(index, slot.withCount(slot.count() - 1));
		}
		return new Removal(new PotionBagContents(updated), potion);
	}

	/** The slots in order. The first entry is the first slot. */
	public List<ItemStackTemplate> slots() {
		return this.slots;
	}

	public boolean isEmpty() {
		return this.slots.isEmpty();
	}

	public int slotCount() {
		return this.slots.size();
	}

	/** Total number of potions in all slots. */
	public int potionCount() {
		int total = 0;
		for (ItemStackTemplate slot : this.slots) {
			total += slot.count();
		}
		return total;
	}

	/** Tooltip lines: a summary, then one line per slot. */
	@Override
	public void addToTooltip(Item.TooltipContext context, Consumer<Component> consumer, TooltipFlag flag, DataComponentGetter components) {
		consumer.accept(Component.translatable("item.potionbag.potion_bag.summary", this.potionCount(), this.slotCount(), MAX_SLOTS).withStyle(ChatFormatting.GRAY));

		// The potions the quick keys would use right now. The grid under the text shows everything in the bag.
		int firstDrinkable = this.firstSlotWhere(PotionBagContents::isDrinkable);
		if (firstDrinkable >= 0) {
			consumer.accept(Component.translatable("item.potionbag.potion_bag.quick_drink", potionOf(this.slots.get(firstDrinkable)).getHoverName())
				.withStyle(ChatFormatting.DARK_GRAY));
		}
		int firstThrowable = this.firstSlotWhere(PotionBagContents::isThrowable);
		if (firstThrowable >= 0) {
			consumer.accept(Component.translatable("item.potionbag.potion_bag.quick_throw", potionOf(this.slots.get(firstThrowable)).getHoverName())
				.withStyle(ChatFormatting.DARK_GRAY));
		}
	}

	@Override
	public boolean equals(Object other) {
		return this == other || (other instanceof PotionBagContents contents && this.slots.equals(contents.slots));
	}

	@Override
	public int hashCode() {
		return this.slots.hashCode();
	}
}
