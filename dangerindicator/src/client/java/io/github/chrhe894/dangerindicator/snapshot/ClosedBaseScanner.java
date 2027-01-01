package io.github.chrhe894.dangerindicator.snapshot;

import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Finds out whether the walkable area around the player is closed. Starting where the player stands, it spreads over every
 * place a zombie could walk to (a step of one block up, any drop of up to 32 blocks down, not through water or lava or
 * walls), a few hundred places per tick. If it spreads 64 blocks away, or into a part of the world that is not loaded, the
 * area is open. If it runs out, the area is closed. The check starts again every 10 seconds, and at once when the player
 * leaves the measured area.
 */
final class ClosedBaseScanner {
	private static final int RADIUS = 64;
	/** Places handled per tick. A full search of a big open field then takes a few seconds and never a slow frame. */
	private static final int BUDGET = 150;
	private static final int MAX_CELLS = 15000;
	private static final int MAX_DROP = 32;
	private static final long RESTART_TICKS = 200;
	private static final long RESTART_OUTSIDE_TICKS = 40;
	private static final int NONE = Integer.MIN_VALUE;
	private static final double STEP_HEIGHT = 0.6;
	private static final int DARK_LIGHT = 7;
	private static final int SAMPLES = 150;

	private boolean running;
	private BlockPos start = BlockPos.ZERO;
	private LongOpenHashSet visited = new LongOpenHashSet();
	private LongArrayList queue = new LongArrayList();
	private int head;
	private boolean open;

	private boolean resultValid;
	private boolean resultClosed;
	private double resultDarkShare = 1.0;
	private double resultOpenSky;
	private LongOpenHashSet resultCells = new LongOpenHashSet();
	private long lastStart = Long.MIN_VALUE / 2;

	/** Is the player's place inside a closed area? */
	boolean isClosed(BlockPos feet) {
		return this.resultValid && this.resultClosed && covers(feet);
	}

	/** The dark share inside the closed area. */
	double darkShare() {
		return this.resultDarkShare;
	}

	/** The share of the closed area open to the sky. */
	double openSky() {
		return this.resultOpenSky;
	}

	/** Number of places in the last closed area, for the log. */
	int area() {
		return this.resultClosed ? this.resultCells.size() : 0;
	}

	boolean isRunning() {
		return this.running;
	}

	private boolean covers(BlockPos feet) {
		return this.resultCells.contains(feet.asLong()) || this.resultCells.contains(feet.above().asLong())
			|| this.resultCells.contains(feet.below().asLong());
	}

	void tick(Level level, Player player, long now) {
		if (this.running) {
			step(level);
			return;
		}
		boolean covered = this.resultValid && this.resultClosed && covers(player.blockPosition());
		long wait = covered ? RESTART_TICKS : RESTART_OUTSIDE_TICKS;
		if (now - this.lastStart < wait && now >= this.lastStart) {
			return;
		}
		this.lastStart = now;
		if (!player.onGround() || player.isInWater()) {
			return;
		}
		BlockPos feet = player.blockPosition();
		if (!standable(level, feet.getX(), feet.getY(), feet.getZ())) {
			return;
		}
		this.start = feet;
		this.visited = new LongOpenHashSet();
		this.queue = new LongArrayList();
		this.head = 0;
		this.open = false;
		this.visited.add(feet.asLong());
		this.queue.add(feet.asLong());
		this.running = true;
	}

	private void step(Level level) {
		int done = 0;
		while (done < BUDGET && this.head < this.queue.size() && !this.open) {
			BlockPos cell = BlockPos.of(this.queue.getLong(this.head++));
			expand(level, cell);
			done++;
		}
		if (this.open || this.visited.size() > MAX_CELLS) {
			finish(level, false);
		} else if (this.head >= this.queue.size()) {
			finish(level, true);
		}
	}

	private void expand(Level level, BlockPos cell) {
		int[][] directions = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
		for (int[] d : directions) {
			int nx = cell.getX() + d[0];
			int nz = cell.getZ() + d[1];
			if (Math.abs(nx - this.start.getX()) > RADIUS || Math.abs(nz - this.start.getZ()) > RADIUS) {
				this.open = true;
				return;
			}
			if (!level.isLoaded(new BlockPos(nx, cell.getY(), nz))) {
				this.open = true;
				return;
			}
			int ny = moveTo(level, cell.getX(), cell.getY(), cell.getZ(), nx, nz);
			if (ny == NONE) {
				continue;
			}
			long packed = BlockPos.asLong(nx, ny, nz);
			if (this.visited.add(packed)) {
				this.queue.add(packed);
			}
		}
	}

	/** The height at which a mob standing at (x, y, z) ends up when it walks to the next column, or NONE. */
	private static int moveTo(Level level, int x, int y, int z, int nx, int nz) {
		if (standable(level, nx, y, nz)) {
			return y;
		}
		if (standable(level, nx, y + 1, nz) && passable(level, x, y + 2, z)) {
			return y + 1;
		}
		if (lowPassable(level, nx, y, nz) && passable(level, nx, y + 1, nz)) {
			for (int k = 1; k <= MAX_DROP; k++) {
				int yy = y - k;
				if (standable(level, nx, yy, nz)) {
					return yy;
				}
				if (!lowPassable(level, nx, yy, nz)) {
					return NONE;
				}
			}
		}
		return NONE;
	}

	/** Free feet and head, and a solid floor. */
	private static boolean standable(Level level, int x, int y, int z) {
		return lowPassable(level, x, y, z) && passable(level, x, y + 1, z) && solid(level, x, y - 1, z);
	}

	private static boolean passable(Level level, int x, int y, int z) {
		BlockPos pos = new BlockPos(x, y, z);
		BlockState state = level.getBlockState(pos);
		return state.getFluidState().isEmpty() && state.getCollisionShape(level, pos).isEmpty();
	}

	/**
	 * The foot space: free, or holding something a mob steps over, such as a carpet, a pressure plate or a half block (0.6
	 * blocks high or less).
	 */
	private static boolean lowPassable(Level level, int x, int y, int z) {
		BlockPos pos = new BlockPos(x, y, z);
		BlockState state = level.getBlockState(pos);
		if (!state.getFluidState().isEmpty()) {
			return false;
		}
		var shape = state.getCollisionShape(level, pos);
		return shape.isEmpty() || shape.max(net.minecraft.core.Direction.Axis.Y) <= STEP_HEIGHT;
	}

	private static boolean solid(Level level, int x, int y, int z) {
		BlockPos pos = new BlockPos(x, y, z);
		return !level.getBlockState(pos).getCollisionShape(level, pos).isEmpty();
	}

	private void finish(Level level, boolean closed) {
		this.running = false;
		this.resultValid = true;
		this.resultClosed = closed;
		if (closed) {
			this.resultCells = this.visited;
			this.resultDarkShare = sampleDarkShare(level, this.visited);
			this.resultOpenSky = openSkyShare(level, this.visited);
		} else {
			this.resultCells = new LongOpenHashSet();
			this.resultDarkShare = 1.0;
			this.resultOpenSky = 0.0;
		}
		this.visited = new LongOpenHashSet();
		this.queue = new LongArrayList();
	}

	/** The share of places in the closed area that can see the sky. Every place is checked; the heightmap makes it cheap. */
	private static double openSkyShare(Level level, LongOpenHashSet cells) {
		if (cells.isEmpty()) {
			return 0.0;
		}
		int open = 0;
		LongIterator it = cells.iterator();
		while (it.hasNext()) {
			if (level.canSeeSky(BlockPos.of(it.nextLong()).above())) {
				open++;
			}
		}
		return (double) open / cells.size();
	}

	/** The share of dark places among about 150 places inside the closed area. */
	private static double sampleDarkShare(Level level, LongOpenHashSet cells) {
		int every = Math.max(1, cells.size() / SAMPLES);
		int skyDarken = level.getSkyDarken();
		int index = 0;
		int total = 0;
		int dark = 0;
		LongIterator it = cells.iterator();
		while (it.hasNext()) {
			long packed = it.nextLong();
			if (index++ % every != 0) {
				continue;
			}
			total++;
			if (level.getRawBrightness(BlockPos.of(packed), skyDarken) <= DARK_LIGHT) {
				dark++;
			}
		}
		return total == 0 ? 1.0 : (double) dark / total;
	}
}
