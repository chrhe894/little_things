package io.github.chrhe894.dangerindicator.snapshot;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** Checks whether the column below the player is empty all the way to the lowest height. */
final class VoidScanner {
	private VoidScanner() {
	}

	static boolean emptyBelow(Level level, Player player) {
		BlockPos feet = player.blockPosition();
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		for (int y = feet.getY() - 1; y >= level.getMinY(); y--) {
			pos.set(feet.getX(), y, feet.getZ());
			if (!level.getBlockState(pos).isAir()) {
				return false;
			}
		}
		return true;
	}
}
