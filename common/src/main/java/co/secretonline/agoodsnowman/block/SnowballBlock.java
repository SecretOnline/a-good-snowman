package co.secretonline.agoodsnowman.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.NonNull;

import java.util.Arrays;
import java.util.function.Function;

public class SnowballBlock extends Block implements BasePartialSnow, BaseSnowball {

	private final Function<BlockState, VoxelShape> collisionShapes = makeShapes(NORTH, EAST, SOUTH, WEST, SNOWY);
	private final Function<BlockState, VoxelShape> shapes = makeShapes();

	public SnowballBlock(Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any()
			.setValue(NORTH, true)
			.setValue(EAST, true)
			.setValue(SOUTH, true)
			.setValue(WEST, true)
			.setValue(SNOWBALL_1, true)
			.setValue(SNOWBALL_2, true)
			.setValue(SNOWBALL_3, true));
	}

	protected Function<BlockState, VoxelShape> makeShapes(Property<?>... ignoredProperties) {
		boolean ignoreSnow = Arrays.asList(ignoredProperties).contains(SNOWY);

		return this.getShapeForEachState(state -> {
			VoxelShape shape = BaseSnowball.getSnowballVoxelShape(state);

			if (!ignoreSnow && state.getValue(SNOWY)) {
				shape = Shapes.or(shape, BasePartialSnow.getPartialSnowVoxelShape(state));
			}

			return shape;
		}, ignoredProperties);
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
		return collisionShapes.apply(state);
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
	protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(NORTH, EAST, SOUTH, WEST, SNOWY, SNOWBALL_1, SNOWBALL_2, SNOWBALL_3);
	}
}
