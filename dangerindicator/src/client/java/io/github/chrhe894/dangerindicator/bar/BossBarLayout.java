package io.github.chrhe894.dangerindicator.bar;

import io.github.chrhe894.dangerindicator.mixin.BossHealthOverlayAccessor;
import net.minecraft.client.Minecraft;

/**
 * Where the danger bar goes: directly under the last boss bar.
 *
 * Vanilla draws the first boss bar at y 12, each next one 19 pixels lower, and stops after the bar that brings the next
 * position to one third of the screen height or lower. This repeats that rule, so the danger bar sits where the next boss
 * bar would have been.
 */
public final class BossBarLayout {
	private static final int FIRST_BAR_Y = 12;
	private static final int BAR_STEP = 19;

	private BossBarLayout() {
	}

	/** The y position of the top of the danger bar. */
	public static int dangerBarY(Minecraft minecraft, int guiHeight) {
		int bossBars = ((BossHealthOverlayAccessor) minecraft.gui.hud.getBossOverlay()).dangerindicator$getEvents().size();
		return positionAfter(bossBars, guiHeight);
	}

	/** The position below the given number of boss bars, following the vanilla rule. */
	static int positionAfter(int bossBars, int guiHeight) {
		int y = FIRST_BAR_Y;
		for (int i = 0; i < bossBars; i++) {
			y += BAR_STEP;
			if (y >= guiHeight / 3) {
				break;
			}
		}
		return y;
	}
}
