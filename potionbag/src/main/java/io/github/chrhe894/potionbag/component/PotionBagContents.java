package io.github.chrhe894.potionbag.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStackTemplate;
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
		for (ItemStackTemplate slot : this.slots) {
			consumer.accept(Component.translatable("item.potionbag.potion_bag.slot", slot.count(), slot.create().getHoverName()).withStyle(ChatFormatting.DARK_GRAY));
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
