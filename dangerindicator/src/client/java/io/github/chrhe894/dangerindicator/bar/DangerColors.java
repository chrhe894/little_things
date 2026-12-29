package io.github.chrhe894.dangerindicator.bar;

/**
 * The color of the bar for a danger value: green (safe), yellow (careful), orange (danger) and red (critical), blending
 * smoothly between them. At 90 and above the bar also pulses.
 */
public final class DangerColors {
	/** The value at which the pulsing starts. */
	public static final float PULSE_FROM = 90.0F;

	private static final float[] STOP_VALUES = {1.0F, 35.0F, 62.0F, 90.0F};
	private static final int[][] STOP_COLORS = {
		{46, 200, 58},   // green
		{235, 214, 48},  // yellow
		{240, 140, 36},  // orange
		{220, 40, 40},   // red
	};

	private DangerColors() {
	}

	/** The color as an opaque ARGB number. {@code timeMillis} only matters from {@link #PULSE_FROM} up, when the color pulses. */
	public static int color(float value, long timeMillis) {
		float[] rgb = blend(value);
		if (value >= PULSE_FROM) {
			// Between 75 and 100 percent of the brightness, about three times a second.
			float pulse = 0.875F + 0.125F * (float) Math.sin(timeMillis / 160.0);
			rgb[0] *= pulse;
			rgb[1] *= pulse;
			rgb[2] *= pulse;
		}
		return 0xFF000000 | toByte(rgb[0]) << 16 | toByte(rgb[1]) << 8 | toByte(rgb[2]);
	}

	/** The plain color with no pulse, for testing and for the settings later. */
	static float[] blend(float value) {
		if (value <= STOP_VALUES[0]) {
			return toFloats(STOP_COLORS[0]);
		}
		for (int i = 1; i < STOP_VALUES.length; i++) {
			if (value <= STOP_VALUES[i]) {
				float t = (value - STOP_VALUES[i - 1]) / (STOP_VALUES[i] - STOP_VALUES[i - 1]);
				float[] from = toFloats(STOP_COLORS[i - 1]);
				float[] to = toFloats(STOP_COLORS[i]);
				return new float[] {
					from[0] + (to[0] - from[0]) * t,
					from[1] + (to[1] - from[1]) * t,
					from[2] + (to[2] - from[2]) * t,
				};
			}
		}
		return toFloats(STOP_COLORS[STOP_COLORS.length - 1]);
	}

	private static float[] toFloats(int[] color) {
		return new float[] {color[0], color[1], color[2]};
	}

	private static int toByte(float value) {
		return Math.max(0, Math.min(255, Math.round(value)));
	}
}
