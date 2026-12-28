package io.github.chrhe894.potionbag.client;

import io.github.chrhe894.potionbag.PotionBag;
import io.github.chrhe894.potionbag.component.PotionBagContents;
import io.github.chrhe894.potionbag.menu.PotionBagMenu;
import io.github.chrhe894.potionbag.network.BagAction;
import io.github.chrhe894.potionbag.network.BagActionPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;

/**
 * The potion bag screen: the player's inventory below, and a 4 by 4 grid of bag slots above. The grid works like
 * a chest, with a pile of up to 16 identical potions in each cell. All decisions are made by the server
 * (see {@link io.github.chrhe894.potionbag.component.BagPiles}). This screen only sends clicks and draws the result.
 *
 * Mouse use in the grid:
 * <ul>
 *   <li>Left-click a pile: pick up the whole pile. Left-click again to put it down, merge it or swap it.</li>
 *   <li>Right-click a pile: pick up one potion. With a pile held, right-click puts down one potion.</li>
 *   <li>Mouse wheel up over a pile: take one potion into the held pile. Wheel down: put one potion down.</li>
 *   <li>Shift-left-click a pile: move one potion straight into the inventory.</li>
 *   <li>Left-click with a single potion on the normal cursor: put it into the bag.</li>
 * </ul>
 * A gold line under a pile marks the first drinkable potion (the quick drink key) and a blue line marks the first
 * splash or lingering potion (the quick throw key).
 */
public class PotionBagScreen extends AbstractContainerScreen<PotionBagMenu> {
	private static final Identifier BACKGROUND = PotionBag.id("textures/gui/potion_bag.png");

	private static final int CELL_SIZE = 18;
	/** Position of the first cell, relative to the top left corner of the screen image. */
	private static final int GRID_LEFT = 53;
	private static final int GRID_TOP = 18;

	private static final int COLOR_HOVER = 0x80FFFFFF;
	private static final int COLOR_FIRST_DRINKABLE = 0xFFE8B800;
	private static final int COLOR_FIRST_THROWABLE = 0xFF3C9DFF;
	private static final int COLOR_LABEL = 0xFF404040;

	public PotionBagScreen(PotionBagMenu menu, Inventory inventory, Component title) {
		super(menu, inventory, title, 176, 186);
		this.inventoryLabelY = this.imageHeight - 94;
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics) {
		super.extractBackground(graphics);
		graphics.blit(GuiPipeline.TEXTURED, BACKGROUND, this.leftPos, this.topPos, 0.0F, 0.0F, this.imageWidth, this.imageHeight, 256, 256);
	}

	@Override
	protected void extractLabels(GuiGraphicsExtractor graphics) {
		graphics.text(this.font, this.title, this.titleLabelX, this.titleLabelY, COLOR_LABEL, false);
		graphics.text(this.font, this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY, COLOR_LABEL, false);
	}

	@Override
	public void extractContents(GuiGraphicsExtractor graphics) {
		super.extractContents(graphics);
		this.extractBagCells(graphics);
	}

	private void extractBagCells(GuiGraphicsExtractor graphics) {
		PotionBagContents contents = this.menu.getContents();
		int hovered = this.cellAt(graphics.mouseX(), graphics.mouseY());
		int firstDrinkable = contents.firstSlotWhere(PotionBagContents::isDrinkable);
		int firstThrowable = contents.firstSlotWhere(PotionBagContents::isThrowable);

		for (int cell = 0; cell < PotionBagContents.MAX_SLOTS; cell++) {
			int x = this.leftPos + GRID_LEFT + (cell % PotionBagMenu.GRID_COLUMNS) * CELL_SIZE;
			int y = this.topPos + GRID_TOP + (cell / PotionBagMenu.GRID_COLUMNS) * CELL_SIZE;

			if (cell < contents.slotCount()) {
				ItemStack stack = PotionBagContents.displayStack(contents.slots().get(cell));
				graphics.item(stack, x, y);
				graphics.itemDecorations(this.font, stack, x, y);
			}
			if (cell == firstDrinkable) {
				// A thin gold line marks the pile the quick drink key uses.
				graphics.fill(x, y + 16, x + 16, y + 17, COLOR_FIRST_DRINKABLE);
			} else if (cell == firstThrowable) {
				// A thin blue line marks the pile the quick throw key uses.
				graphics.fill(x, y + 16, x + 16, y + 17, COLOR_FIRST_THROWABLE);
			}
			if (cell == hovered) {
				graphics.fill(x, y, x + 16, y + 16, COLOR_HOVER);
			}
		}

		boolean cursorFree = this.menu.getCarried().isEmpty() && this.menu.getHeld() == null;
		if (cursorFree && hovered >= 0 && hovered < contents.slotCount()) {
			ItemStack stack = PotionBagContents.displayStack(contents.slots().get(hovered));
			graphics.setTooltipForNextFrame(this.font, stack, graphics.mouseX(), graphics.mouseY());
		}
	}

	/** Draws the held pile at the mouse, above everything else, like the normal cursor item. */
	@Override
	public void extractCarriedItem(GuiGraphicsExtractor graphics) {
		super.extractCarriedItem(graphics);
		ItemStackTemplate held = this.menu.getHeld();
		if (held != null) {
			ItemStack stack = PotionBagContents.displayStack(held);
			graphics.nextStratum();
			int x = graphics.mouseX() - 8;
			int y = graphics.mouseY() - 8;
			graphics.item(stack, x, y);
			graphics.itemDecorations(this.font, stack, x, y);
		}
	}

	/** The grid cell under the mouse, or -1. */
	private int cellAt(double mouseX, double mouseY) {
		double relativeX = mouseX - this.leftPos - GRID_LEFT;
		double relativeY = mouseY - this.topPos - GRID_TOP;
		if (relativeX < 0 || relativeY < 0) {
			return -1;
		}
		int column = (int) (relativeX / CELL_SIZE);
		int row = (int) (relativeY / CELL_SIZE);
		if (column >= PotionBagMenu.GRID_COLUMNS || row >= PotionBagMenu.GRID_ROWS) {
			return -1;
		}
		return row * PotionBagMenu.GRID_COLUMNS + column;
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		int cell = this.cellAt(event.x(), event.y());
		if (cell < 0) {
			return super.mouseClicked(event, doubleClick);
		}
		if (event.isLeftMouse()) {
			this.send(event.hasShiftDown() ? BagAction.QUICK_TAKE : BagAction.LEFT_CLICK, cell);
		} else if (event.isRightMouse()) {
			this.send(BagAction.RIGHT_CLICK, cell);
		}
		return true;
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
		int cell = this.cellAt(mouseX, mouseY);
		if (cell >= 0 && scrollY != 0.0) {
			this.send(scrollY > 0.0 ? BagAction.SCROLL_UP : BagAction.SCROLL_DOWN, cell);
			return true;
		}
		return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
	}

	private void send(BagAction action, int cell) {
		ClientPlayNetworking.send(new BagActionPayload(this.menu.containerId, action.id(), cell));
	}
}
