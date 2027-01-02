package co.secretonline.agoodsnowman.block;

import co.secretonline.agoodsnowman.helper.SnowballHelper;
import co.secretonline.agoodsnowman.helper.SnowballSize;
import co.secretonline.agoodsnowman.item.ModItems;
import co.secretonline.agoodsnowman.item.component.ModComponents;
import co.secretonline.agoodsnowman.item.component.PartialSnowComponent;
import co.secretonline.agoodsnowman.item.component.SnowballsComponent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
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
import java.util.Optional;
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
			.setValue(NORTH, true)
			.setValue(EAST, true)
			.setValue(SOUTH, true)
			.setValue(WEST, true)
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

		// Check to see if the push can actually happen. The block being pushed to must be replaceable, and if this is an upper
		// snowball then the block above the destination must also be replaceable (even if it doesn't get replaced) and must not
		// contain a snowball of the current size.
		BlockState lowerState = level.getBlockState(lowerBlockPos);
		SnowballSize sizeToRemove = BaseSnowball.getSmallestSize(lowerState);
		SnowballSize sizeToAdd = sizeToRemove;

		BlockPos pushedPos = lowerBlockPos.relative(pushDirection);
		boolean shouldAddToBelow = canStackOnBelowBlock(level, pushedPos, sizeToRemove);
		BlockPos destinationPos = shouldAddToBelow ? pushedPos.below() : pushedPos;
		BlockState destinationState = level.getBlockState(destinationPos);
		BlockPos destinationUpperPos = destinationPos.above();
		BlockState destinationUpperState = level.getBlockState(destinationUpperPos);

		boolean shouldFallAtDestination = false;
		boolean survivesAtDestination = true;

		// If this snowball is on top of another, then we also need to check the block in front and above to make sure it's free to move.
		// If it's an existing snowball block whether it fits is checked below.
		if (BaseSnowball.getNumberOfSnowballs(lowerState) > 1) {
			// This specifically uses the pushed position, so we're checking the neighbor of the upper half of the current block.
			BlockState pushedUpperState = level.getBlockState(pushedPos.above());
			if (!(pushedUpperState.canBeReplaced() || pushedUpperState.is(this))) {
				return InteractionResult.PASS;
			}
		}

		// The current block with either be a snowball block with fewer snowballs, or empty (and become a partial layer).
		BlockState newLowerState = lowerState
			.setValue(sizeToRemove.getProperty(), false)
			.setValue(PROPERTY_BY_DIRECTION.get(pushDirection), false);
		if (BaseSnowball.getNumberOfSnowballs(newLowerState) == 0) {
			if (newLowerState.getValue(SNOWY)) {
				newLowerState = ModBlocks.PARTIAL_SNOW_LAYER_BLOCK.get()
					.defaultBlockState()
					.setValue(NORTH, newLowerState.getValue(NORTH))
					.setValue(EAST, newLowerState.getValue(EAST))
					.setValue(SOUTH, newLowerState.getValue(SOUTH))
					.setValue(WEST, newLowerState.getValue(WEST));
			} else {
				newLowerState = Blocks.AIR.defaultBlockState();
			}
		}

		BlockState newDestinationState;
		if (destinationState.canBeReplaced()) {
			// In order for snow to be replaced, it must be a single layer.
			newDestinationState = defaultBlockState()
				.setValue(NORTH, false)
				.setValue(EAST, false)
				.setValue(SOUTH, false)
				.setValue(WEST, false)
				.setValue(HALF, DoubleBlockHalf.LOWER)
				.setValue(SNOWY, false)
				.setValue(SNOWBALL_SMALL, false)
				.setValue(SNOWBALL_MEDIUM, false)
				.setValue(SNOWBALL_LARGE, false);

			if (destinationState.getBlock() == Blocks.SNOW) {
				sizeToAdd = sizeToRemove.next();
				newDestinationState = newDestinationState
					.setValue(NORTH, true)
					.setValue(EAST, true)
					.setValue(SOUTH, true)
					.setValue(WEST, true)
					.setValue(SNOWY, true);
			}

			if (destinationState.getBlock() == ModBlocks.PARTIAL_SNOW_LAYER_BLOCK.get()) {
				newDestinationState = newDestinationState
					.setValue(NORTH, destinationState.getValue(NORTH))
					.setValue(EAST, destinationState.getValue(EAST))
					.setValue(SOUTH, destinationState.getValue(SOUTH))
					.setValue(WEST, destinationState.getValue(WEST))
					.setValue(SNOWY, true);
			}

			// Override new properties based on the push.
			newDestinationState = newDestinationState
				.setValue(PROPERTY_BY_DIRECTION.get(pushDirection.getOpposite()), false)
				.setValue(sizeToAdd.getProperty(), true);

			// The new state MUST be final at this point.
			// Check to see whether the block should fall/break instead. This happens if the block below the destination
			// is empty, or is the top half of snowballs.
			BlockState belowDestinationState = level.getBlockState(destinationPos.below());
			if (FallingBlock.isFree(belowDestinationState)
				|| (belowDestinationState.is(this) && belowDestinationState.getValue(HALF) == DoubleBlockHalf.UPPER)) {
				shouldFallAtDestination = true;
				survivesAtDestination = false;
			} else if (!this.canSurvive(newDestinationState, level, destinationPos)) {
				survivesAtDestination = false;
			}
		} else if (destinationState.is(this) && destinationState.getValue(HALF) == DoubleBlockHalf.LOWER) {
			// Make sure the block above can actually accept it.
			if (destinationUpperState.is(this)) {
				if (destinationUpperState.getValue(HALF) == DoubleBlockHalf.LOWER) {
					// The block above is a snowball but is not the upper half, this is invalid and should not happen.
					return InteractionResult.PASS;
				}
			} else if (!destinationUpperState.canBeReplaced()) {
				// The block above is not a snowball but can't be replaced, so we can't replace it.
				return InteractionResult.PASS;
			}

			// And make sure that the block above the current snowball's base is either part of this snowball or replaceable.
			if (!shouldAddToBelow) {
				BlockState upperState = level.getBlockState(lowerBlockPos.above());
				if (upperState.is(this)) {
					if (upperState.getValue(HALF) == DoubleBlockHalf.LOWER) {
						return InteractionResult.PASS;
					}
				} else if (!upperState.canBeReplaced()) {
					return InteractionResult.PASS;
				}
			}

			newDestinationState = SnowballHelper.stackSnowballs(destinationState, SnowballsComponent.ofSize(sizeToAdd));
			if (newDestinationState == null) {
				return InteractionResult.PASS;
			}

			if (!shouldAddToBelow) {
				newDestinationState = newDestinationState
					.setValue(PROPERTY_BY_DIRECTION.get(pushDirection.getOpposite()), false);
			}
		} else {
			return InteractionResult.PASS;
		}

		if (level.isClientSide()) {
			return InteractionResult.SUCCESS;
		}

		// Update current block
		level.setBlockAndUpdate(lowerBlockPos, newLowerState);
		if (BaseSnowball.getNumberOfSnowballs(newLowerState) == 1) {
			level.setBlockAndUpdate(lowerBlockPos.above(), Blocks.AIR.defaultBlockState());
		}

		// Update destination block
		if (shouldFallAtDestination) {
			FallingBlockEntity entity = FallingBlockEntity.fall(level, destinationPos, newDestinationState);
			// Disable item drops, as it drops an item in an invalid state by default (no snowballs at all) and turn off
			// placement after the entity lands so we can update the state manually in the breaking code.
			entity.dropItem = false;
			entity.disableDrop();
		} else if (newDestinationState.is(ModBlocks.SNOWMAN_BLOCK.get())) {
			SnowballHelper.placeSnowman(level, destinationPos, newDestinationState, player);

			SoundEvents.SNOW.placeSound().ifPresent(sound -> level.playSound(null, destinationPos, sound,
				SoundSource.BLOCKS, 1.0F, 1.0F));

			level.gameEvent(GameEvent.BLOCK_CHANGE, lowerBlockPos, GameEvent.Context.of(player, newLowerState));
			level.gameEvent(GameEvent.BLOCK_CHANGE, destinationPos, GameEvent.Context.of(player, newDestinationState));

			return InteractionResult.SUCCESS_SERVER;
		} else {
			level.setBlockAndUpdate(destinationPos, newDestinationState);
			if (!survivesAtDestination) {
				level.destroyBlock(destinationPos, true, player);
			}
			if (survivesAtDestination && BaseSnowball.getNumberOfSnowballs(newDestinationState) > 1) {
				level.setBlockAndUpdate(destinationUpperPos, newDestinationState.setValue(HALF, DoubleBlockHalf.UPPER));
			}
		}

		// Play sounds and game events
		Optional<Holder<SoundEvent>> soundHolder = survivesAtDestination ? SoundEvents.SNOW.placeSound() : SoundEvents.SNOW.breakSound();
		soundHolder.ifPresent(sound -> level.playSound(null, destinationPos, sound,
			SoundSource.BLOCKS, 1.0F, 1.0F));
		if (survivesAtDestination) {
			level.gameEvent(GameEvent.BLOCK_CHANGE, destinationPos, GameEvent.Context.of(player, newDestinationState));
		}
		level.gameEvent(GameEvent.BLOCK_CHANGE, lowerBlockPos, GameEvent.Context.of(player, newLowerState));

		return InteractionResult.SUCCESS_SERVER;
	}

	private boolean canStackOnBelowBlock(Level level, BlockPos destinationPos, SnowballSize size) {
		BlockState destinationState = level.getBlockState(destinationPos);
		BlockState belowState = level.getBlockState(destinationPos.below());

		return (destinationState.canBeReplaced() || destinationState.is(this))
			&& belowState.is(this)
			&& belowState.getValue(HALF) == DoubleBlockHalf.LOWER
			&& SnowballHelper.stackSnowballs(belowState, SnowballsComponent.ofSize(size)) != null;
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

			if (currentState.is(Blocks.SNOW)) {
				fallingState = fallingState
					.setValue(NORTH, true)
					.setValue(EAST, true)
					.setValue(SOUTH, true)
					.setValue(WEST, true)
					.setValue(SNOWY, true);
			} else if (currentState.is(ModBlocks.PARTIAL_SNOW_LAYER_BLOCK.get())) {
				fallingState = fallingState
					.setValue(NORTH, currentState.getValue(NORTH))
					.setValue(EAST, currentState.getValue(EAST))
					.setValue(SOUTH, currentState.getValue(SOUTH))
					.setValue(WEST, currentState.getValue(WEST))
					.setValue(SNOWY, true);
			}

			return canLand && level.setBlockAndUpdate(pos, fallingState);
		}

		BlockPos lowerPos = SnowballHelper.getLowerPos(currentState, pos);
		BlockPos upperPos = lowerPos.above();
		BlockState lowerState = level.getBlockState(lowerPos);

		boolean hasRoom = BaseSnowball.hasMultipleSnowballs(lowerState)
			|| (lowerPos.getY() < level.getMaxY() && level.getBlockState(upperPos).canBeReplaced());
		if (!hasRoom) {
			return false;
		}

		BlockState newState = SnowballHelper.stackSnowballs(lowerState, SnowballsComponent.fromBlockState(fallingState));
		if (newState == null) {
			return false;
		}

		if (newState.is(ModBlocks.SNOWMAN_BLOCK.get())) {
			SnowballHelper.placeSnowman(level, lowerPos, newState, null);
		} else {
			level.setBlockAndUpdate(lowerPos, newState);
			level.setBlockAndUpdate(upperPos, newState.setValue(HALF, DoubleBlockHalf.UPPER));
		}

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

		BlockState newState = SnowballHelper.stackSnowballs(state, component);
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

		boolean hasRoomAbove = pos.getY() < level.getMaxY()
			&& level.getBlockState(pos.above()).canBeReplaced(context);

		if (currentState.is(this)) {
			SnowballsComponent addedComponent = item.get(ModComponents.SNOWBALLS.get());
			if (addedComponent == null || !(BaseSnowball.hasMultipleSnowballs(currentState) || hasRoomAbove)) {
				return null;
			}

			return SnowballHelper.stackSnowballs(currentState, addedComponent);
		}

		if (pos.getY() < level.getMaxY() && level.getBlockState(pos.above()).canBeReplaced(context)) {
			BlockState newState = this.defaultBlockState()
				.setValue(HALF, DoubleBlockHalf.LOWER)
				.setValue(SNOWY, false);

			if (item.has(ModComponents.PARTIAL_SNOW.get())) {
				newState = Objects.requireNonNull(item.get(ModComponents.PARTIAL_SNOW.get()))
					.applyToBlockState(newState)
					.setValue(SNOWY, true);
			}
			if (item.has(ModComponents.SNOWBALLS.get())) {
				newState = Objects.requireNonNull(item.get(ModComponents.SNOWBALLS.get())).applyToBlockState(newState);
			}

			if (currentState.is(Blocks.SNOW)) {
				newState = newState.setValue(SNOWY, true);
			} else if (currentState.is(ModBlocks.PARTIAL_SNOW_LAYER_BLOCK.get())) {
				newState = newState
					.setValue(SNOWY, true)
					.setValue(NORTH, currentState.getValue(NORTH))
					.setValue(EAST, currentState.getValue(EAST))
					.setValue(SOUTH, currentState.getValue(SOUTH))
					.setValue(WEST, currentState.getValue(WEST));
			}

			return BaseSnowball.getNumberOfSnowballs(newState) == 0 ? null : newState;
		} else {
			return null;
		}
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
