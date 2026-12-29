package io.github.chrhe894.potionbag.item;

import io.github.chrhe894.potionbag.component.PotionBagContents;
import net.minecraft.world.inventory.tooltip.TooltipComponent;

/** The data for the picture part of the bag's tooltip: a grid of the potions inside. Drawn by the client. */
public record PotionBagTooltip(PotionBagContents contents) implements TooltipComponent {
}
