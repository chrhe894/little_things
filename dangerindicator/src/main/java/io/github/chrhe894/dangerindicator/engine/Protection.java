package io.github.chrhe894.dangerindicator.engine;

/** Combining protections. */
public final class Protection {
	/** Several protections together never go above this. Gear reaches 1.0 only through the background rule. */
	public static final double CAP = 0.9;

	private Protection() {
	}

	/** {@code 1 - product of (1 - strength)}, capped at {@link #CAP}. Strengths are clamped to 0..1. */
	public static double combine(double... strengths) {
		double remaining = 1.0;
		for (double strength : strengths) {
			remaining *= 1.0 - Math.clamp(strength, 0.0, 1.0);
		}
		return Math.min(CAP, 1.0 - remaining);
	}
}
