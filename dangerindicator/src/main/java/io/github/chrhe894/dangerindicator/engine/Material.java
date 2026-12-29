package io.github.chrhe894.dangerindicator.engine;

/** The material scale shared by armor and weapons (see "Gear score" in the specification). */
public enum Material {
	NONE(0.0),
	/** Leather armor, wooden tools. */
	LEATHER(0.15),
	GOLD(0.20),
	/** Chain armor, stone tools. */
	CHAIN(0.30),
	IRON(0.45),
	DIAMOND(0.70),
	NETHERITE(0.85);

	private final double value;

	Material(double value) {
		this.value = value;
	}

	public double value() {
		return value;
	}
}
