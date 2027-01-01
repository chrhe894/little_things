package io.github.chrhe894.dangerindicator.snapshot;

import io.github.chrhe894.dangerindicator.DangerIndicatorClient;
import io.github.chrhe894.dangerindicator.bar.DangerState;
import io.github.chrhe894.dangerindicator.engine.DangerEngine;
import io.github.chrhe894.dangerindicator.engine.DangerResult;
import io.github.chrhe894.dangerindicator.engine.WorldSnapshot;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

/**
 * Runs the engine and sets the bar. A full check runs every 10 ticks (half a second), and every tick while the player is in
 * the air, because a fall changes the situation fast.
 */
public final class DangerUpdater {
	private static final int INTERVAL_TICKS = 10;

	private final DangerState state;
	private final SnapshotReader reader = new SnapshotReader();
	private final DangerLog log = new DangerLog();
	private int ticks;
	private DangerResult last;
	private boolean failed;
	/** Recent damage as a share of maximum health. Each hit adds to it, and it fades by 1 percent per tick (about 5 seconds). */
	private double recentHurt;
	private double lastHealth = -1.0;
	private static final double HURT_FADE = 0.99;

	public DangerUpdater(DangerState state) {
		this.state = state;
	}

	/** A line about the home and the closed base search, for the test command. */
	public String baseStatus(Minecraft minecraft) {
		if (minecraft.level == null) {
			return "not in a world";
		}
		var home = DangerIndicatorClient.home().homeFor(minecraft.level);
		String where = home == null ? "none in this dimension" : home.getX() + " " + home.getY() + " " + home.getZ()
			+ (DangerIndicatorClient.home().hasBed() ? " (bed)" : " (world spawn)");
		int area = this.reader.baseArea();
		return "home: " + where + ". Closed base: " + (area > 0 ? "yes, " + area + " places" : "no")
			+ (this.reader.baseRunning() ? " (measuring)" : "");
	}

	/** The latest result, or null before the first check. */
	public DangerResult last() {
		return this.last;
	}

	public void tick(Minecraft minecraft) {
		LocalPlayer player = minecraft.player;
		if (player == null || minecraft.level == null) {
			this.last = null;
			this.lastHealth = -1.0;
			this.recentHurt = 0.0;
			this.ticks = 0;
			return;
		}
		trackDamage(player);
		this.reader.tickBase(player, minecraft.level);
		if (this.state.isManual()) {
			return;
		}
		this.ticks++;
		if (this.ticks < INTERVAL_TICKS && player.onGround()) {
			return;
		}
		this.ticks = 0;
		try {
			WorldSnapshot snapshot = this.reader.read(player, minecraft.level);
			snapshot.recentHurt = this.recentHurt;
			this.last = DangerEngine.compute(snapshot);
			this.state.setTarget((float) this.last.danger());
			this.log.maybeLog(minecraft.level.getGameTime(), snapshot, this.last);
		} catch (RuntimeException e) {
			// Log once, so a bug does not fill the log at twenty lines a second.
			if (!this.failed) {
				this.failed = true;
				DangerIndicatorClient.LOGGER.error("The danger check failed", e);
			}
		}
	}

	/** Adds the health the player just lost to the recent damage, and makes the next check run at once. */
	private void trackDamage(LocalPlayer player) {
		double health = player.getHealth() + player.getAbsorptionAmount();
		if (this.lastHealth >= 0.0 && health < this.lastHealth) {
			this.recentHurt += (this.lastHealth - health) / Math.max(1.0, player.getMaxHealth());
			this.ticks = INTERVAL_TICKS;
		}
		this.lastHealth = health;
		this.recentHurt *= HURT_FADE;
		if (this.recentHurt < 0.001) {
			this.recentHurt = 0.0;
		}
	}
}
