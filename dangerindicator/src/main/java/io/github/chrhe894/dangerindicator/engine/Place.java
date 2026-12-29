package io.github.chrhe894.dangerindicator.engine;

/** The kind of place and time the player is in. It sets the background danger, the gear threshold and the readiness scale. */
public enum Place {
	SURFACE_DAY(5.0, 0.5, 0.45),
	SURFACE_NIGHT(30.0, 1.0, 0.45),
	UNDERGROUND(25.0, 0.9, 0.45),
	DEEP_DARK(40.0, 0.9, 0.45),
	NETHER(40.0, 1.0, 0.70),
	END(45.0, 1.0, 0.70);

	private final double background;
	private final double readinessScale;
	private final double gearThreshold;

	Place(double background, double readinessScale, double gearThreshold) {
		this.background = background;
		this.readinessScale = readinessScale;
		this.gearThreshold = gearThreshold;
	}

	/** The background danger from 0 to 100, before any protection. */
	public double background() {
		return background;
	}

	/** How much of the "not ready" risks count here. */
	public double readinessScale() {
		return readinessScale;
	}

	/** The gear score that removes 60 percent of the related danger: full iron in the Overworld, full diamond below. */
	public double gearThreshold() {
		return gearThreshold;
	}

	public boolean isSurface() {
		return this == SURFACE_DAY || this == SURFACE_NIGHT;
	}

	public boolean isUnderground() {
		return this == UNDERGROUND || this == DEEP_DARK;
	}
}
