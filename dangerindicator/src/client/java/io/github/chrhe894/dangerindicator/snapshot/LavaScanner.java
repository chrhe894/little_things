package io.github.chrhe894.dangerindicator.snapshot;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** Finds the nearest lava within a few blocks of the player. */
final class LavaScanner {
	private LavaScanner() {
	}

	/** The distance in blocks to the nearest lava block, or infinity when there is none within the radius. */
	static double nearest(Level level, Player player, int radius) {
		BlockPos center = player.blockPosition();
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		double best = Double.POSITIVE_INFINITY;
		for (int dx = -radius; dx <= radius; dx++) {
			for (int dy = -radius; dy <= radius; dy++) {
				for (int dz = -radius; dz <= radius; dz++) {
					pos.set(center.getX() + dx, center.getY() + dy, center.getZ() + dz);
					if (level.getFluidState(pos).is(FluidTags.LAVA)) {
						double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);
						best = Math.min(best, distance);
					}
				}
			}
		}
		return best;
	}
}
