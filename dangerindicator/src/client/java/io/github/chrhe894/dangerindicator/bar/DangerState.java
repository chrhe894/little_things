package io.github.chrhe894.dangerindicator.bar;

/**
 * The danger shown on the bar, from 1 (safe) to 100 (critical).
 *
 * The scoring sets a <em>target</em>. The bar shows a <em>displayed</em> value that moves towards the target a little each
 * tick: up quickly, so a new danger is seen at once, and down more slowly, so the player sees that a safe action (like
 * putting on armor) lowers the bar. The number itself is never shown to the player.
 */
public final class DangerState {
	public static final float MIN = 1.0F;
	public static final float MAX = 100.0F;

	/** A rise over the whole scale takes 10 ticks, half a second. */
	private static final float RISE_PER_TICK = 10.0F;
	/** A fall over the whole scale takes 20 ticks, one second. */
	private static final float FALL_PER_TICK = 5.0F;

	private float target = MIN;
	private float displayed = MIN;
	private boolean visible = true;
	private boolean manual;

	/** True while the test command {@code /dangerindicator set} holds the value, so the scoring does not change it. */
	public boolean isManual() {
		return this.manual;
	}

	public void setManual(boolean manual) {
		this.manual = manual;
	}

	public float target() {
		return this.target;
	}

	public float displayed() {
		return this.displayed;
	}

	public boolean isVisible() {
		return this.visible;
	}

	public void setVisible(boolean visible) {
		this.visible = visible;
	}

	public boolean toggleVisible() {
		this.visible = !this.visible;
		return this.visible;
	}

	/** Sets the danger the bar moves towards. The value is kept between {@link #MIN} and {@link #MAX}. */
	public void setTarget(float target) {
		this.target = Math.clamp(target, MIN, MAX);
	}

	/** Moves the displayed value one tick towards the target. */
	public void tick() {
		if (this.displayed < this.target) {
			this.displayed = Math.min(this.target, this.displayed + RISE_PER_TICK);
		} else if (this.displayed > this.target) {
			this.displayed = Math.max(this.target, this.displayed - FALL_PER_TICK);
		}
	}
}
