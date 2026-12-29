package io.github.chrhe894.potionbag.client;

import io.github.chrhe894.potionbag.component.PotionBagContents;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

/** The grid of potions in the bag's tooltip: the same 4 columns as the bag screen, one cell per pile with its count. */
public class ClientPotionBagTooltip implements ClientTooltipComponent {
	private static final int COLUMNS = 4;
	private static final int CELL_SIZE = 18;
	private static final int MARGIN = 2;
	private static final int CELL_BACKGROUND = 0x66000000;

	private final PotionBagContents contents;

	public ClientPotionBagTooltip(PotionBagContents contents) {
		this.contents = contents;
	}

	private int rows() {
		return Mth.positiveCeilDiv(this.contents.slotCount(), COLUMNS);
	}

	@Override
	public int getHeight(Font font) {
		return this.rows() * CELL_SIZE + MARGIN * 2;
	}

	@Override
	public int getWidth(Font font) {
		return COLUMNS * CELL_SIZE;
	}

	@Override
	public void extractImage(Font font, int x, int y, int w, int h, GuiGraphicsExtractor graphics) {
		int left = x + (w - COLUMNS * CELL_SIZE) / 2;
		int top = y + MARGIN;

		for (int cell = 0; cell < this.contents.slotCount(); cell++) {
			int cellX = left + (cell % COLUMNS) * CELL_SIZE;
			int cellY = top + (cell / COLUMNS) * CELL_SIZE;
			graphics.fill(cellX, cellY, cellX + CELL_SIZE - 1, cellY + CELL_SIZE - 1, CELL_BACKGROUND);

			ItemStack stack = PotionBagContents.displayStack(this.contents.slots().get(cell));
			graphics.item(stack, cellX + 1, cellY + 1);
			graphics.itemDecorations(font, stack, cellX + 1, cellY + 1);
		}
	}
}
