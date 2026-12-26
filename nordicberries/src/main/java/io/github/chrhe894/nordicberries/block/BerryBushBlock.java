package io.github.chrhe894.nordicberries.block;

import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BonemealSource;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A berry bush that grows through four stages and can be harvested from stage 2.
 * Unlike the vanilla sweet berry bush it does not hurt or slow down entities.
 * Used for both blueberries and lingonberries.
 */
public class BerryBushBlock extends VegetationBlock implements BonemealableBlock {
	public static final int MAX_AGE = 3;
	public static final IntegerProperty AGE = BlockStateProperties.AGE_3;

	/** Age the bush is reset to after harvesting. */
	private static final int AGE_AFTER_HARVEST = 1;
	/** Minimum age at which berries can be picked. */
	private static final int MIN_HARVEST_AGE = 2;

	private static final VoxelShape SHAPE_SAPLING = Block.column(10.0, 0.0, 8.0);
	private static final VoxelShape SHAPE_GROWING = Block.column(14.0, 0.0, 16.0);

	private final ResourceKey<LootTable> harvestLootTable;
	private final Supplier<Item> berryItem;

	public BerryBushBlock(BlockBehaviour.Properties properties, ResourceKey<LootTable> harvestLootTable, Supplier<Item> berryItem) {
		super(properties);
		this.harvestLootTable = harvestLootTable;
		this.berryItem = berryItem;
		this.registerDefaultState(this.stateDefinition.any().setValue(AGE, 0));
	}

	@Override
	protected ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state, boolean includeData) {
		return new ItemStack(this.berryItem.get());
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return switch (state.getValue(AGE)) {
			case 0 -> SHAPE_SAPLING;
			case MAX_AGE -> Shapes.block();
			default -> SHAPE_GROWING;
		};
	}

	@Override
	protected boolean isRandomlyTicking(BlockState state) {
		return state.getValue(AGE) < MAX_AGE;
	}

	@Override
	protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		int age = state.getValue(AGE);
		if (age < MAX_AGE && random.nextInt(5) == 0 && level.getRawBrightness(pos.above(), 0) >= 9) {
			BlockState newState = state.setValue(AGE, age + 1);
			level.setBlock(pos, newState, Block.UPDATE_CLIENTS);
			level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(newState));
		}
	}

	@Override
	protected InteractionResult useItemOn(
		ItemStack itemStack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult
	) {
		// Let bone meal grow a young bush instead of harvesting it.
		if (state.getValue(AGE) < MAX_AGE && itemStack.is(Items.BONE_MEAL)) {
			return InteractionResult.PASS;
		}
		return super.useItemOn(itemStack, state, level, pos, player, hand, hitResult);
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
		if (state.getValue(AGE) < MIN_HARVEST_AGE) {
			return super.useWithoutItem(state, level, pos, player, hitResult);
		}

		if (level instanceof ServerLevel serverLevel) {
			Block.dropFromBlockInteractLootTable(
				serverLevel,
				this.harvestLootTable,
				pos,
				state,
				level.getBlockEntity(pos),
				null,
				player,
				(lvl, stack) -> Block.popResource(lvl, pos, stack)
			);
			serverLevel.playSound(
				null, pos, SoundEvents.SWEET_BERRY_BUSH_PICK_BERRIES, SoundSource.BLOCKS, 1.0F, 0.8F + serverLevel.getRandom().nextFloat() * 0.4F
			);
			BlockState newState = state.setValue(AGE, AGE_AFTER_HARVEST);
			serverLevel.setBlock(pos, newState, Block.UPDATE_CLIENTS);
			serverLevel.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, newState));
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(AGE);
	}

	@Override
	public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state, BonemealSource source) {
		return state.getValue(AGE) < MAX_AGE;
	}

	@Override
	public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state, BonemealSource source) {
		return true;
	}

	@Override
	public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state, BonemealSource source) {
		int newAge = Math.min(MAX_AGE, state.getValue(AGE) + 1);
		level.setBlock(pos, state.setValue(AGE, newAge), Block.UPDATE_CLIENTS);
	}
}
