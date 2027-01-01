package io.github.chrhe894.dangerindicator.snapshot;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * Counts dark ledges above the player in a cave or a ravine: places from 4 to 16 blocks up where a mob can spawn and then
 * drop down behind the player. Every third column within 12 blocks is checked by looking straight up through the open air
 * from the player's height to the first solid block. If that block has room for a mob on top and is dark (light 7 or
 * lower), it is a dark ledge.
 *
 * It only runs when the player is well below the land around (at least two of four points 12 blocks away are 8 or more
 * blocks higher), so the roof of a house or a tree top on flat land does not count.
 */
final class DarkAboveScanner {
	private static final int RADIUS = 12;
	private static final int STEP = 3;
	private static final int MIN_UP = 4;
	private static final int MAX_UP = 16;
	private static final int BELOW_LAND = 8;
	private static final int DARK_LIGHT = 7;

	private DarkAboveScanner() {
	}

	/** The number of dark ledges above the player. */
	static int darkLedges(Level level, Player player) {
		BlockPos feet = player.blockPosition();
		if (!belowTheLand(level, feet)) {
			return 0;
		}
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		int skyDarken = level.getSkyDarken();
		int count = 0;
		for (int dx = -RADIUS; dx <= RADIUS; dx += STEP) {
			for (int dz = -RADIUS; dz <= RADIUS; dz += STEP) {
				if (dx * dx + dz * dz > RADIUS * RADIUS) {
					continue;
				}
				if (isDarkLedge(level, pos, feet.getX() + dx, feet.getY(), feet.getZ() + dz, skyDarken)) {
					count++;
				}
			}
		}
		return count;
	}

	private static boolean isDarkLedge(Level level, BlockPos.MutableBlockPos pos, int x, int y, int z, int skyDarken) {
		// Start just above head height and go up through the air. The first solid block ends the search.
		for (int up = 2; up <= MAX_UP; up++) {
			pos.set(x, y + up, z);
			BlockState state = level.getBlockState(pos);
			if (state.getCollisionShape(level, pos).isEmpty()) {
				continue;
			}
			if (up < MIN_UP || state.is(BlockTags.LEAVES) || !state.isFaceSturdy(level, pos, Direction.UP)) {
				return false;
			}
			pos.set(x, y + up + 1, z);
			if (!level.getBlockState(pos).getCollisionShape(level, pos).isEmpty()) {
				return false;
			}
			if (level.getRawBrightness(pos, skyDarken) > DARK_LIGHT) {
				return false;
			}
			pos.set(x, y + up + 2, z);
			return level.getBlockState(pos).getCollisionShape(level, pos).isEmpty();
		}
		return false;
	}

	private static boolean belowTheLand(Level level, BlockPos feet) {
		int[][] points = {{RADIUS, 0}, {-RADIUS, 0}, {0, RADIUS}, {0, -RADIUS}};
		int higher = 0;
		for (int[] p : points) {
			int surface = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, feet.getX() + p[0], feet.getZ() + p[1]);
			if (surface - feet.getY() >= BELOW_LAND) {
				higher++;
			}
		}
		return higher >= 2;
	}
}
