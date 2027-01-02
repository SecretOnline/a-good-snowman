package co.secretonline.agoodsnowman.block;

import co.secretonline.agoodsnowman.helper.SnowballHelper;
import co.secretonline.agoodsnowman.helper.SnowballPushAction;
import co.secretonline.agoodsnowman.helper.SnowballSize;
import co.secretonline.agoodsnowman.item.ModItems;
import co.secretonline.agoodsnowman.item.component.ModComponents;
import co.secretonline.agoodsnowman.item.component.PartialSnowComponent;
import co.secretonline.agoodsnowman.item.component.SnowballsComponent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.DirectionalPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Fallable;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.NonNull;

import java.util.Arrays;
import java.util.Objects;
import java.util.function.Function;

public class SnowballBlock extends Block implements BasePartialSnow, BaseSnowball, Fallable {
	// Angles for pushing.
	private static final double MAX_FACING_ANGLE_COS = Math.cos(Math.toRadians(30));
	private static final double MAX_APPROACH_ANGLE_COS = Math.cos(Math.toRadians(50));

	private final Function<BlockState, VoxelShape> collisionShapes = makeShapes(NORTH, EAST, SOUTH, WEST, SNOWY);
	private final Function<BlockState, VoxelShape> shapes = makeShapes();

	public SnowballBlock(Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any()
			.setValue(NORTH, false)
			.setValue(EAST, false)
			.setValue(SOUTH, false)
			.setValue(WEST, false)
			.setValue(HALF, DoubleBlockHalf.LOWER)
			.setValue(SNOWY, false)
			.setValue(SNOWBALL_SMALL, false)
			.setValue(SNOWBALL_MEDIUM, false)
			.setValue(SNOWBALL_LARGE, false));
	}

	protected Function<BlockState, VoxelShape> makeShapes(Property<?>... ignoredProperties) {
		boolean ignoreSnow = Arrays.asList(ignoredProperties).contains(SNOWY);

		return this.getShapeForEachState(state -> {
			VoxelShape shape = BaseSnowball.getSnowballVoxelShape(state);

			if (!ignoreSnow && state.getValue(SNOWY)) {
				VoxelShape snowShape = BasePartialSnow.getPartialSnowVoxelShape(state);
				if (state.getValue(HALF) == DoubleBlockHalf.UPPER) {
					snowShape = snowShape.move(0, -1, 0);
				}
				shape = Shapes.or(shape, snowShape);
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
	protected @NonNull InteractionResult useItemOn(ItemStack itemStack, @NonNull BlockState state, @NonNull Level level, @NonNull BlockPos pos, @NonNull Player player, @NonNull InteractionHand hand, @NonNull BlockHitResult hitResult) {
		if (!itemStack.is(ModItems.SNOWBALL_MITTEN_ITEM.get())) {
			return super.useItemOn(itemStack, state, level, pos, player, hand, hitResult);
		}

		return doSnowballPushInteraction(state, level, pos, player);
	}

	private @NonNull InteractionResult doSnowballPushInteraction(@NonNull BlockState state, @NonNull Level level, @NonNull BlockPos pos, @NonNull Player player) {
		BlockPos lowerBlockPos = SnowballHelper.getLowerPos(state, pos);
		Direction pushDirection = player.getDirection();
		Vec3 push = Vec3.atLowerCornerOf(pushDirection.getUnitVec3i());

		Vec3 facing = Vec3.directionFromRotation(0, player.getYRot());
		Vec3 toBlock = Vec3.atCenterOf(lowerBlockPos).subtract(player.position()).multiply(1, 0, 1).normalize();

		if (facing.dot(push) < MAX_FACING_ANGLE_COS || toBlock.dot(push) < MAX_APPROACH_ANGLE_COS) {
			return InteractionResult.PASS;
		}

		SnowballPushAction pushAction = SnowballPushAction.tryPush(level, lowerBlockPos, pushDirection);
		if (pushAction == null) {
			return InteractionResult.PASS;
		}

		if (level.isClientSide()) {
			return InteractionResult.SUCCESS;
		}

		pushAction.apply(level, player);
		return InteractionResult.SUCCESS_SERVER;
	}

	@Override
	public void onBrokenAfterFall(@NonNull Level level, @NonNull BlockPos pos, @NonNull FallingBlockEntity entity) {
		if (tryPlaceFallingEntity(level, pos, entity)) {
			SoundEvents.SNOW.placeSound()
				.ifPresent(sound -> level.playSound(null, pos, sound,
					SoundSource.BLOCKS, 1.0F, 1.0F));
		} else {
			level.levelEvent(LevelEvent.PARTICLES_AND_SOUND_DESTROY_BLOCK, pos, Block.getId(entity.getBlockState()));
		}
	}

	private boolean tryPlaceFallingEntity(Level level, BlockPos pos, FallingBlockEntity entity) {
		BlockState currentState = level.getBlockState(pos);
		BlockState fallingState = entity.getBlockState();

		if (!currentState.is(this)) {
			DirectionalPlaceContext context = new DirectionalPlaceContext(level, pos, Direction.DOWN, ItemStack.EMPTY, Direction.UP);
			boolean canLand = currentState.canBeReplaced(context)
				&& !FallingBlock.isFree(level.getBlockState(pos.below()))
				&& fallingState.canSurvive(level, pos);

			fallingState = SnowballHelper.addPartialSnowProperties(fallingState, currentState);

			return canLand && level.setBlockAndUpdate(pos, fallingState);
		}

		BlockPos lowerPos = SnowballHelper.getLowerPos(currentState, pos);
		BlockState lowerState = level.getBlockState(lowerPos);

		boolean hasRoom = BaseSnowball.hasMultipleSnowballs(lowerState)
			|| SnowballHelper.canFitUpperHalf(level, lowerPos);
		if (!hasRoom) {
			return false;
		}

		BlockState newState = SnowballHelper.tryStackSnowballs(lowerState, SnowballsComponent.fromBlockState(fallingState));
		if (newState == null) {
			return false;
		}

		SnowballHelper.placeStackedBlockState(level, lowerPos, newState, null);

		return true;
	}

	@Override
	protected boolean canSurvive(final @NonNull BlockState state, final LevelReader level, final BlockPos pos) {
		BlockState belowState = level.getBlockState(pos.below());
		if (state.getValue(HALF).equals(DoubleBlockHalf.UPPER)) {
			return belowState.is(this);
		}

		if (belowState.is(BlockTags.CANNOT_SUPPORT_SNOW_LAYER)) {
			return false;
		} else {
			return belowState.is(BlockTags.SUPPORT_OVERRIDE_SNOW_LAYER)
				? true
				: Block.isFaceFull(belowState.getCollisionShape(level, pos.below()), Direction.UP);
		}
	}

	@Override
	protected boolean canBeReplaced(@NonNull BlockState state, BlockPlaceContext context) {
		if (context.isSecondaryUseActive() || !context.getItemInHand().is(this.asItem())) {
			return super.canBeReplaced(state, context);
		}

		SnowballsComponent component = context.getItemInHand().get(ModComponents.SNOWBALLS.get());
		if (component == null) {
			return super.canBeReplaced(state, context);
		}

		BlockState newState = SnowballHelper.tryStackSnowballs(state, component);
		if (newState != null) {
			return true;
		}

		return super.canBeReplaced(state, context);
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
		if (!state.canSurvive(level, pos)) {
			return Blocks.AIR.defaultBlockState();
		}

		// Check to see if the above block was destroyed.
		if (state.getValue(HALF) == DoubleBlockHalf.LOWER && directionToNeighbour == Direction.UP) {
			if (BaseSnowball.hasMultipleSnowballs(state) && !level.getBlockState(pos.above()).is(this)) {
				return Blocks.AIR.defaultBlockState();
			}

			return super.updateShape(state, level, ticks, pos, directionToNeighbour, neighbourPos, neighbourState, random);
		}
		// If this is the upper block, copy its state.
		if (state.getValue(HALF) == DoubleBlockHalf.UPPER && level.getBlockState(pos.below()).is(this)) {
			return level.getBlockState(pos.below())
				.setValue(HALF, DoubleBlockHalf.UPPER);
		}

		return super.updateShape(state, level, ticks, pos, directionToNeighbour, neighbourPos, neighbourState, random);
	}

	@Override
	public BlockState getStateForPlacement(final BlockPlaceContext context) {
		BlockPos pos = context.getClickedPos();
		Level level = context.getLevel();
		BlockState currentState = level.getBlockState(pos);
		ItemStack item = context.getItemInHand();

		boolean hasRoomAbove = SnowballHelper.canFitUpperHalf(level, pos);

		if (currentState.is(this)) {
			SnowballsComponent addedComponent = item.get(ModComponents.SNOWBALLS.get());
			if (addedComponent == null || !(BaseSnowball.hasMultipleSnowballs(currentState) || hasRoomAbove)) {
				return null;
			}

			return SnowballHelper.tryStackSnowballs(currentState, addedComponent);
		}

		BlockState newState = defaultBlockState();

		if (item.has(ModComponents.PARTIAL_SNOW.get())) {
			newState = Objects.requireNonNull(item.get(ModComponents.PARTIAL_SNOW.get()))
				.applyToBlockState(newState)
				.setValue(SNOWY, true);
		}
		if (item.has(ModComponents.SNOWBALLS.get())) {
			newState = Objects.requireNonNull(item.get(ModComponents.SNOWBALLS.get())).applyToBlockState(newState);
		}

		newState = SnowballHelper.addPartialSnowProperties(newState, currentState);


		int numSnowballsInNewState = BaseSnowball.getNumberOfSnowballs(newState);
		if (numSnowballsInNewState == 0 || (numSnowballsInNewState > 1 && !hasRoomAbove)) {
			return null;
		}

		return newState;
	}

	@Override
	protected @NonNull ItemStack getCloneItemStack(@NonNull LevelReader level, @NonNull BlockPos pos, @NonNull BlockState state, boolean includeData) {
		BlockPos lowerPos = SnowballHelper.getLowerPos(state, pos);
		BlockState lowerState = level.getBlockState(lowerPos);

		ItemStack item = super.getCloneItemStack(level, lowerPos, lowerState, includeData);
		DataComponentPatch.Builder builder = DataComponentPatch.builder();

		if (includeData) {
			builder.set(ModComponents.SNOWBALLS.get(), SnowballsComponent.fromBlockState(lowerState));
			if (state.getValue(SNOWY)) {
				builder.set(ModComponents.PARTIAL_SNOW.get(), PartialSnowComponent.fromBlockState(lowerState));
			}

		} else {
			SnowballSize smallest = SnowballsComponent.fromBlockState(lowerState).getSmallestSnowball();
			if (smallest != null) {
				builder.set(ModComponents.SNOWBALLS.get(), SnowballsComponent.ofSize(smallest));
			}
		}

		item.applyComponents(builder.build());
		return item;
	}

	@Override
	public void setPlacedBy(final @NonNull Level level, final @NonNull BlockPos pos, final @NonNull BlockState state, final LivingEntity by, final @NonNull ItemStack itemStack) {
		if (BaseSnowball.hasMultipleSnowballs(state)) {
			level.setBlockAndUpdate(pos.above(), state.setValue(HALF, DoubleBlockHalf.UPPER));
		}
	}

	@Override
	protected void randomTick(final @NonNull BlockState state, final @NonNull ServerLevel level, final @NonNull BlockPos pos, final @NonNull RandomSource random) {
		if (state.getValue(HALF) == DoubleBlockHalf.UPPER) {
			return;
		}

		BlockPos upperPos = BaseSnowball.hasMultipleSnowballs(state) ? pos.above() : pos;

		if (level.getBrightness(LightLayer.BLOCK, pos) > 11 && state.getValue(SNOWY)) {
			level.setBlock(
				pos,
				state.setValue(SNOWY, false),
				Block.UPDATE_ALL);
			level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(state));
		} else if (level.precipitationAt(upperPos) == Biome.Precipitation.SNOW && !state.getValue(SNOWY)) {
			level.setBlock(
				pos,
				state
					.setValue(NORTH, true)
					.setValue(EAST, true)
					.setValue(SOUTH, true)
					.setValue(WEST, true)
					.setValue(SNOWY, true),
				Block.UPDATE_ALL);
			level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(state));
		}
	}

	@Override
	protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(NORTH, EAST, SOUTH, WEST, HALF, SNOWY, SNOWBALL_SMALL, SNOWBALL_MEDIUM, SNOWBALL_LARGE);
	}
}
