package co.secretonline.agoodsnowman.block;

import co.secretonline.agoodsnowman.item.component.ModComponents;
import co.secretonline.agoodsnowman.item.component.PartialSnowComponent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.Objects;
import java.util.function.Function;

public class PartialSnowLayerBlock extends Block implements BasePartialSnow {

	private final Function<BlockState, VoxelShape> shapes = makeShapes();

	protected PartialSnowLayerBlock(final Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any()
			.setValue(NORTH, true)
			.setValue(EAST, true)
			.setValue(SOUTH, true)
			.setValue(WEST, true));
	}

	protected Function<BlockState, VoxelShape> makeShapes() {
		return this.getShapeForEachState(BasePartialSnow::getPartialSnowVoxelShape);
	}

	@Override
	protected boolean isPathfindable(final @NonNull BlockState state, final @NonNull PathComputationType type) {
		return type == PathComputationType.LAND;
	}

	@Override
	protected @NonNull VoxelShape getShape(final @NonNull BlockState state, final @NonNull BlockGetter level, final @NonNull BlockPos pos, final @NonNull CollisionContext context) {
		return shapes.apply(state);
	}

	@Override
	protected @NonNull VoxelShape getCollisionShape(final @NonNull BlockState state, final @NonNull BlockGetter level, final @NonNull BlockPos pos, final @NonNull CollisionContext context) {
		return Shapes.empty();
	}

	@Override
	protected @NonNull VoxelShape getBlockSupportShape(final @NonNull BlockState state, final @NonNull BlockGetter level, final @NonNull BlockPos pos) {
		return shapes.apply(state);
	}

	@Override
	protected @NonNull VoxelShape getVisualShape(final @NonNull BlockState state, final @NonNull BlockGetter level, final @NonNull BlockPos pos, final @NonNull CollisionContext context) {
		return shapes.apply(state);
	}

	@Override
	protected boolean useShapeForLightOcclusion(final @NonNull BlockState state) {
		return true;
	}

	@Override
	protected boolean canSurvive(final @NonNull BlockState state, final LevelReader level, final BlockPos pos) {
		BlockState belowState = level.getBlockState(pos.below());
		if (belowState.is(BlockTags.CANNOT_SUPPORT_SNOW_LAYER)) {
			return false;
		} else {
			return belowState.is(BlockTags.SUPPORT_OVERRIDE_SNOW_LAYER)
				? true
				: Block.isFaceFull(belowState.getCollisionShape(level, pos.below()), Direction.UP);
		}
	}

	@Override
	protected @NonNull BlockState updateShape(
		final BlockState state,
		final @NonNull LevelReader level,
		final @NonNull ScheduledTickAccess ticks,
		final @NonNull BlockPos pos,
		final @NonNull Direction directionToNeighbour,
		final @NonNull BlockPos neighbourPos,
		final @NonNull BlockState neighbourState,
		final @NonNull RandomSource random
	) {
		return !state.canSurvive(level, pos)
			? Blocks.AIR.defaultBlockState()
			: super.updateShape(state, level, ticks, pos, directionToNeighbour, neighbourPos, neighbourState, random);
	}

	@Override
	public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
		BlockState newState = this.defaultBlockState();

		ItemStack item = context.getItemInHand();
		if (item.has(ModComponents.PARTIAL_SNOW.get())) {
			newState = Objects.requireNonNull(item.get(ModComponents.PARTIAL_SNOW.get())).applyToBlockState(newState);
		}

		return newState;
	}

	@Override
	protected @NonNull ItemStack getCloneItemStack(@NonNull LevelReader level, @NonNull BlockPos pos, @NonNull BlockState state, boolean includeData) {
		ItemStack item = super.getCloneItemStack(level, pos, state, includeData);

		if (includeData) {
			item.applyComponents(DataComponentPatch.builder()
				.set(ModComponents.PARTIAL_SNOW.get(), PartialSnowComponent.fromBlockState(state))
				.build());
		}

		return item;
	}

	@Override
	protected void randomTick(final @NonNull BlockState state, final ServerLevel level, final @NonNull BlockPos pos, final @NonNull RandomSource random) {
		if (level.getBrightness(LightLayer.BLOCK, pos) > 11) {
			dropResources(state, level, pos);
			level.removeBlock(pos, false);
			level.gameEvent(GameEvent.BLOCK_DESTROY, pos, GameEvent.Context.of(state));
		} else if (level.precipitationAt(pos) == Biome.Precipitation.SNOW) {
			level.setBlock(pos, Blocks.SNOW.defaultBlockState(), Block.UPDATE_ALL);
			level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(state));
		}
	}

	@Override
	protected boolean canBeReplaced(final @NonNull BlockState state, final @NonNull BlockPlaceContext context) {
		return true;
	}

	@Override
	protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(NORTH, EAST, SOUTH, WEST);
	}
}
