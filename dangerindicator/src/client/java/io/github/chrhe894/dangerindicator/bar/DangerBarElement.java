package io.github.chrhe894.dangerindicator.bar;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/**
 * Draws the danger bar: 182 pixels wide like a boss bar, and no number and no text. The length and the color show the
 * danger. It is drawn right after the vanilla boss bars, directly under the last one.
 */
public class DangerBarElement implements HudElement {
	private static final int BAR_WIDTH = 182;
	private static final int BAR_HEIGHT = 5;

	private static final int BORDER_COLOR = 0xFF000000;
	private static final int EMPTY_COLOR = 0xFF2B2B2B;

	private final DangerState state;

	public DangerBarElement(DangerState state) {
		this.state = state;
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics) {
		if (!this.state.isVisible()) {
			return;
		}

		Minecraft minecraft = Minecraft.getInstance();
		int x = graphics.guiWidth() / 2 - BAR_WIDTH / 2;
		int y = BossBarLayout.dangerBarY(minecraft, graphics.guiHeight());

		float value = this.state.displayed();
		int filled = Math.round(BAR_WIDTH * value / DangerState.MAX);

		graphics.fill(x - 1, y - 1, x + BAR_WIDTH + 1, y + BAR_HEIGHT + 1, BORDER_COLOR);
		graphics.fill(x, y, x + BAR_WIDTH, y + BAR_HEIGHT, EMPTY_COLOR);
		graphics.fill(x, y, x + filled, y + BAR_HEIGHT, DangerColors.color(value, System.currentTimeMillis()));
	}
}
