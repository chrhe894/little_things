package io.github.chrhe894.dangerindicator.snapshot;

import io.github.chrhe894.dangerindicator.DangerIndicatorClient;
import io.github.chrhe894.dangerindicator.engine.Place;
import io.github.chrhe894.dangerindicator.engine.WorldSnapshot;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.Difficulty;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.Heightmap;

/** Fills a {@link WorldSnapshot} from the local player and the client world. Nothing here reads what the player cannot know. */
public final class SnapshotReader {
	/** The light map is renewed every second, the mobs every half second. Both stay cached while the player is in the air. */
	private static final int LIGHT_INTERVAL = 20;
	private static final int MOB_INTERVAL = 10;

	private double darkShare = 1.0;
	private int darkLedges;
	private long lightTime = Long.MIN_VALUE / 2;
	private java.util.List<io.github.chrhe894.dangerindicator.engine.MobPerimeter.Sighting> mobs = java.util.List.of();
	private boolean roof;
	private long mobTime = Long.MIN_VALUE / 2;
	private final ClosedBaseScanner baseScanner = new ClosedBaseScanner();
	private double homeDarkShare = 1.0;
	private BlockPos lastHome;
	private long homeTime = Long.MIN_VALUE / 2;
	private static final int HOME_INTERVAL = 100;
	private static final int NEAR_HOME = 32;

	/** Advances the closed base search a little. Called every tick. */
	public void tickBase(net.minecraft.client.player.LocalPlayer player, Level level) {
		this.baseScanner.tick(level, player, level.getGameTime());
	}

	public boolean baseRunning() {
		return this.baseScanner.isRunning();
	}

	/** Size of the last closed area, for the log. */
	public int baseArea() {
		return this.baseScanner.area();
	}
	/** Below the surface by at least this many blocks, with no sky light, counts as underground (a house does not). */
	private static final int UNDERGROUND_DEPTH = 6;
	private static final int LAVA_RADIUS = 3;
	private static final int FIRE_RESISTANCE_INFINITE = Integer.MAX_VALUE;

	public SnapshotReader() {
	}

	public WorldSnapshot read(net.minecraft.client.player.LocalPlayer player, Level level) {
		WorldSnapshot s = new WorldSnapshot();
		BlockPos pos = player.blockPosition();

		s.skyLight = level.getBrightness(LightLayer.SKY, pos);
		s.blockLight = level.getBrightness(LightLayer.BLOCK, pos);
		s.place = place(level, pos, s.skyLight);
		s.thunder = level.isThundering();

		s.health = player.getHealth();
		s.maxHealth = player.getMaxHealth();
		s.absorption = player.getAbsorptionAmount();
		s.food = player.getFoodData().getFoodLevel();
		s.hardDifficulty = level.getDifficulty() == Difficulty.HARD;

		GearReader.read(player, s);

		long now = level.getGameTime();
		if (now - this.lightTime >= LIGHT_INTERVAL || now < this.lightTime) {
			this.darkShare = LightSampler.darkShare(level, player);
			this.darkLedges = DarkAboveScanner.darkLedges(level, player);
			this.lightTime = now;
		}
		if (now - this.mobTime >= MOB_INTERVAL || now < this.mobTime) {
			this.mobs = MobScanner.scan(level, player);
			this.roof = MobScanner.roofAbove(level, player);
			this.mobTime = now;
		}
		s.darkShare = this.darkShare;
		s.darkLedgesAbove = this.darkLedges;

		BlockPos home = DangerIndicatorClient.home().homeFor(level);
		if (home != null) {
			double dx = home.getX() - player.getX();
			double dz = home.getZ() - player.getZ();
			s.nearHome = dx * dx + dz * dz <= NEAR_HOME * NEAR_HOME;
			if (s.nearHome) {
				if (!home.equals(this.lastHome) || now - this.homeTime >= HOME_INTERVAL || now < this.homeTime) {
					this.homeDarkShare = LightSampler.homeDarkShare(level, home);
					this.lastHome = home;
					this.homeTime = now;
				}
				s.homeDarkShare = this.homeDarkShare;
			}
		}
		s.baseClosed = this.baseScanner.isClosed(pos);
		s.baseDarkShare = this.baseScanner.darkShare();
		s.baseOpenSky = s.baseClosed ? this.baseScanner.openSky() : 0.0;
		s.mobs = this.mobs;
		s.roofAbove = this.roof;

		s.headUnderwater = player.isEyeInFluid(FluidTags.WATER);
		int maxAir = Math.max(1, player.getMaxAirSupply());
		s.airFraction = Math.clamp((double) player.getAirSupply() / maxAir, 0.0, 1.0);
		s.darknessEffect = player.hasEffect(MobEffects.DARKNESS);
		s.waterBreathing = player.hasEffect(MobEffects.WATER_BREATHING) || player.hasEffect(MobEffects.CONDUIT_POWER);

		s.lavaDistance = player.isInLava() ? 0.0 : LavaScanner.nearest(level, player, LAVA_RADIUS);
		MobEffectInstance fireResistance = player.getEffect(MobEffects.FIRE_RESISTANCE);
		if (fireResistance != null) {
			s.fireResistanceTicks = fireResistance.isInfiniteDuration() ? FIRE_RESISTANCE_INFINITE : fireResistance.getDuration();
		}

		s.falling = !player.onGround() && player.getDeltaMovement().y < -0.1;
		s.belowMinHeight = player.getY() < level.getMinY();
		boolean flying = player.getAbilities().flying || player.isFallFlying();
		s.voidBelow = !player.onGround() && !flying && VoidScanner.emptyBelow(level, player);
		s.fallExposure = FallScanner.exposure(player, level, s.falling);
		return s;
	}

	private static Place place(Level level, BlockPos pos, int skyLight) {
		if (level.dimension() == Level.NETHER) {
			return Place.NETHER;
		}
		if (level.dimension() == Level.END) {
			return Place.END;
		}
		if (level.getBiome(pos).is(Biomes.DEEP_DARK)) {
			return Place.DEEP_DARK;
		}
		int surface = level.getHeight(Heightmap.Types.WORLD_SURFACE, pos.getX(), pos.getZ());
		if (skyLight == 0 && surface - pos.getY() >= UNDERGROUND_DEPTH) {
			return Place.UNDERGROUND;
		}
		return level.isDarkOutside() ? Place.SURFACE_NIGHT : Place.SURFACE_DAY;
	}
}
