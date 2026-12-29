package io.github.chrhe894.dangerindicator.engine;

import java.util.List;

/**
 * The outcome of one calculation.
 *
 * @param danger  from 1 to 100
 * @param factors what made it up, strongest first, for the death recap
 */
public record DangerResult(double danger, List<Factor> factors) {
	/**
	 * One reason. {@code key} names it (for example "dark_cave"). {@code risk} is the remaining risk after protection, and
	 * {@code unprotectedRisk} what it would have been with no protection at all.
	 */
	public record Factor(String key, double risk, double unprotectedRisk) {
	}
}
