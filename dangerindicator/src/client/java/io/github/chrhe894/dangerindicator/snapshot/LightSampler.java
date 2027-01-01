package io.github.chrhe894.dangerindicator.snapshot;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * Samples the floor places around the player and tells how many of them are dark. A sample of every third column within
 * 20 blocks is about 150 columns, which is cheap and enough to see a lit base or a dark cave.
 */
final class LightSampler {
	static final int RADIUS = 20;
	/** The radius around the home. */
	static final int HOME_RADIUS = 32;
	private static final int STEP = 3;
	private static final int HOME_STEP = 4;
	/** Light level 7 or lower lets hostile mobs spawn. */
	private static final int DARK_LIGHT = 7;
	private static final int SEARCH_UP = 3;
	private static final int SEARCH_DOWN = 6;

	private LightSampler() {
	}

	/** The share of dark floor places from 0 to 1. When no floor is found at all it is 1 (no protection from light). */
	static double darkShare(Level level, Player player) {
		return darkShare(level, player.blockPosition(), RADIUS, STEP);
	}

	/** The same measure around the home, within 32 blocks. */
	static double homeDarkShare(Level level, BlockPos home) {
		return darkShare(level, home, HOME_RADIUS, HOME_STEP);
	}

	private static double darkShare(Level level, BlockPos center, int radius, int step) {
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		int skyDarken = level.getSkyDarken();
		int floors = 0;
		int dark = 0;
		for (int dx = -radius; dx <= radius; dx += step) {
			for (int dz = -radius; dz <= radius; dz += step) {
				if (dx * dx + dz * dz > radius * radius) {
					continue;
				}
				int x = center.getX() + dx;
				int z = center.getZ() + dz;
				int floorY = findFloor(level, pos, x, center.getY(), z);
				if (floorY == Integer.MIN_VALUE) {
					continue;
				}
				floors++;
				pos.set(x, floorY + 1, z);
				if (level.getRawBrightness(pos, skyDarken) <= DARK_LIGHT) {
					dark++;
				}
			}
		}
		return floors == 0 ? 1.0 : (double) dark / floors;
	}

	/** The y of a solid block with two free blocks above it, near the player's height. */
	private static int findFloor(Level level, BlockPos.MutableBlockPos pos, int x, int y, int z) {
		for (int dy = SEARCH_UP; dy >= -SEARCH_DOWN; dy--) {
			pos.set(x, y + dy, z);
			if (!isSolid(level, pos)) {
				continue;
			}
			pos.set(x, y + dy + 1, z);
			if (isSolid(level, pos)) {
				continue;
			}
			pos.set(x, y + dy + 2, z);
			if (!isSolid(level, pos)) {
				return y + dy;
			}
		}
		return Integer.MIN_VALUE;
	}

	static boolean isSolid(Level level, BlockPos pos) {
		var state = level.getBlockState(pos);
		return !state.isAir() && !state.getCollisionShape(level, pos).isEmpty();
	}
}
