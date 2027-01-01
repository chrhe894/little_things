package io.github.chrhe894.cardalbums.item;

import io.github.chrhe894.cardalbums.card.CardId;
import io.github.chrhe894.cardalbums.registry.ModComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** A card. Which mob or food it stands for is in the card component; the name follows it ("Creeper Card"). */
public class CardItem extends Item {
	public CardItem(Properties properties) {
		super(properties);
	}

	@Override
	public Component getName(ItemStack stack) {
		CardId card = stack.get(ModComponents.CARD);
		if (card == null) {
			return super.getName(stack);
		}
		return Component.translatable("item.cardalbums.card.named", card.displayName());
	}

	/** A card stack for this card. */
	public static ItemStack create(Item cardItem, CardId card) {
		ItemStack stack = new ItemStack(cardItem);
		stack.set(ModComponents.CARD, card);
		return stack;
	}
}
