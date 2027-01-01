package io.github.chrhe894.dangerindicator.snapshot;

import io.github.chrhe894.dangerindicator.DangerIndicatorClient;
import io.github.chrhe894.dangerindicator.engine.DangerResult;
import io.github.chrhe894.dangerindicator.engine.WorldSnapshot;
import java.util.Locale;
import java.util.stream.Collectors;

/**
 * Writes one line to the game log whenever the danger changes noticeably, and at least every 5 seconds, so a play session
 * can be read afterwards. The lines start with "[danger]" and are in {@code run/logs/latest.log}.
 */
public final class DangerLog {
	private static final double CHANGE = 2.0;
	private static final long MAX_SILENCE_TICKS = 100;

	private static boolean enabled = true;

	private double lastLogged = -100.0;
	private long lastTime = Long.MIN_VALUE / 2;

	public static boolean isEnabled() {
		return enabled;
	}

	public static void setEnabled(boolean value) {
		enabled = value;
	}

	void maybeLog(long gameTime, WorldSnapshot s, DangerResult result) {
		if (!enabled) {
			return;
		}
		boolean changed = Math.abs(result.danger() - this.lastLogged) >= CHANGE;
		boolean old = gameTime - this.lastTime >= MAX_SILENCE_TICKS || gameTime < this.lastTime;
		if (!changed && !old) {
			return;
		}
		this.lastLogged = result.danger();
		this.lastTime = gameTime;
		String mobs = s.mobs.stream()
			.map(m -> String.format(Locale.ROOT, "%s@%.1f%s", m.type(), m.distance(), (m.aggressive() ? "!" : "") + (m.fusing() ? "F" : "") + (m.creepy() ? "C" : "") + (m.drawn() ? "D" : "") + (m.lineOfSight() ? "" : "x")))
			.collect(Collectors.joining(","));
		String factors = result.factors().stream()
			.limit(6)
			.map(f -> f.key() + "=" + Math.round(f.risk()))
			.collect(Collectors.joining(" "));
		DangerIndicatorClient.LOGGER.info(String.format(
			Locale.ROOT,
			"[danger] t=%d danger=%d place=%s hp=%.1f/%.0f food=%d hurt=%.2f dark=%.2f fall=%.0f light=%d/%d ledges=%d home=%s closed=%s mobs=[%s] %s",
			gameTime, Math.round(result.danger()), s.place, s.health + s.absorption, s.maxHealth, s.food,
			s.recentHurt, s.darkShare, s.fallExposure, s.skyLight, s.blockLight, s.darkLedgesAbove, s.nearHome ? String.format(Locale.ROOT, "near(%.2f)", s.homeDarkShare) : "far", s.baseClosed ? String.format(Locale.ROOT, "yes(dark %.2f sky %.2f)", s.baseDarkShare, s.baseOpenSky) : "no", mobs, factors
		));
	}
}
