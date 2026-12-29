package io.github.chrhe894.dangerindicator.snapshot;

import io.github.chrhe894.dangerindicator.engine.FallRisk;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Measures the drop in the 7 by 7 columns around the player (3 blocks in every direction), down to
 * {@link FallRisk#SEARCH_DEPTH} blocks, and gives the exposure from {@link FallRisk}. Only the fall right next to the player
 * is judged, not mountains.
 */
final class FallScanner {
	private static final int RADIUS = 3;
	private static final int SIDE = 2 * RADIUS + 1;

	private FallScanner() {
	}

	/** The exposure from 0 to 100. Gliding with an elytra, flying and slow falling give 0. */
	static double exposure(Player player, Level level, boolean falling) {
		if (player.isFallFlying() || player.getAbilities().flying || player.hasEffect(MobEffects.SLOW_FALLING)) {
			return 0.0;
		}
		BlockPos feet = player.blockPosition();
		int[] drops = new int[SIDE * SIDE];
		int[] distances = new int[SIDE * SIDE];
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		int i = 0;
		for (int dx = -RADIUS; dx <= RADIUS; dx++) {
			for (int dz = -RADIUS; dz <= RADIUS; dz++) {
				drops[i] = drop(level, pos, feet.getX() + dx, feet.getY(), feet.getZ() + dz);
				distances[i] = Math.max(Math.abs(dx), Math.abs(dz));
				i++;
			}
		}
		FallRisk.Input input = new FallRisk.Input(
			player.getHealth() + player.getAbsorptionAmount(),
			player.getAttributeValue(Attributes.SAFE_FALL_DISTANCE),
			player.getAttributeValue(Attributes.FALL_DAMAGE_MULTIPLIER),
			reduction(player),
			player.fallDistance,
			falling
		);
		return FallRisk.exposure(drops, distances, input);
	}

	/** The blocks to fall from the player's feet level in one column. */
	private static int drop(Level level, BlockPos.MutableBlockPos pos, int x, int feetY, int z) {
		int bottom = level.getMinY();
		for (int depth = 0; depth < FallRisk.SEARCH_DEPTH; depth++) {
			int y = feetY - 1 - depth;
			if (y < bottom) {
				return FallRisk.BOTTOMLESS;
			}
			pos.set(x, y, z);
			BlockState state = level.getBlockState(pos);
			if (state.isAir()) {
				continue;
			}
			if (isSoftLanding(state)) {
				return FallRisk.SOFT_LANDING;
			}
			if (!state.getFluidState().isEmpty() || !state.getCollisionShape(level, pos).isEmpty()) {
				return depth;
			}
		}
		return FallRisk.BOTTOMLESS;
	}

	/** Water, hay, slime, cobweb, powder snow, and anything climbable such as a ladder or a vine. */
	private static boolean isSoftLanding(BlockState state) {
		return state.getFluidState().is(FluidTags.WATER)
			|| state.is(Blocks.HAY_BLOCK)
			|| state.is(Blocks.SLIME_BLOCK)
			|| state.is(Blocks.COBWEB)
			|| state.is(Blocks.POWDER_SNOW)
			|| state.is(BlockTags.CLIMBABLE);
	}

	/** The share of fall damage removed by Feather Falling (boots) and Resistance. */
	private static double reduction(Player player) {
		double epf = Math.min(20.0, 3.0 * GearReader.featherFalling(player));
		double byEnchantment = epf / 25.0;
		double byEffect = 0.0;
		MobEffectInstance resistance = player.getEffect(MobEffects.RESISTANCE);
		if (resistance != null) {
			byEffect = Math.min(1.0, 0.2 * (resistance.getAmplifier() + 1));
		}
		return 1.0 - (1.0 - byEnchantment) * (1.0 - byEffect);
	}
}
