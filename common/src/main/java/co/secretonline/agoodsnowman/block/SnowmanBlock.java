package co.secretonline.agoodsnowman.block;

import co.secretonline.agoodsnowman.block.entity.SnowmanBlockEntity;
import co.secretonline.agoodsnowman.decoration.core.SnowmanDecoration;
import co.secretonline.agoodsnowman.decoration.core.DecorationPlacement;
import co.secretonline.agoodsnowman.decoration.core.SnowmanDecorationType;
import co.secretonline.agoodsnowman.helper.SnowballHelper;
import co.secretonline.agoodsnowman.helper.SnowballSize;
import co.secretonline.agoodsnowman.helper.SnowmanInteractionHit;
import co.secretonline.agoodsnowman.item.ModItems;
import co.secretonline.agoodsnowman.item.component.ModComponents;
import co.secretonline.agoodsnowman.item.component.PartialSnowComponent;
import co.secretonline.agoodsnowman.registries.ModRegistries;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.Prediction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;

public class SnowmanBlock extends BaseEntityBlock implements BasePartialSnow {
	private static double DEGREES_PER_HIT = 15;

	public static final EnumProperty<DoubleBlockHalf> HALF = BaseSnowball.HALF;
	public static final BooleanProperty SNOWY = BaseSnowball.SNOWY;

	private final Function<BlockState, VoxelShape> collisionShapes = makeShapes(NORTH, EAST, SOUTH, WEST, SNOWY);
	private final Function<BlockState, VoxelShape> shapes = makeShapes();

	protected SnowmanBlock(Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any()
			.setValue(NORTH, false)
			.setValue(EAST, false)
			.setValue(SOUTH, false)
			.setValue(WEST, false)
			.setValue(HALF, DoubleBlockHalf.LOWER)
			.setValue(SNOWY, false));
	}

	protected Function<BlockState, VoxelShape> makeShapes(Property<?>... ignoredProperties) {
		boolean ignoreSnow = Arrays.asList(ignoredProperties).contains(SNOWY);

		return this.getShapeForEachState(state -> {
			VoxelShape shape = SnowballHelper.getSnowballVoxelShape(
				true, true, true,
				state.getValue(HALF) == DoubleBlockHalf.LOWER);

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
	protected @NonNull InteractionResult useItemOn(@NonNull ItemStack itemStack, @NonNull BlockState state, @NonNull Level level, @NonNull BlockPos pos, @NonNull Player player, @NonNull InteractionHand hand, @NonNull BlockHitResult hitResult) {
		BlockPos lowerPos = SnowballHelper.getLowerPos(state, pos);
		BlockState lowerState = level.getBlockState(lowerPos);

		if (!(level.getBlockEntity(lowerPos) instanceof SnowmanBlockEntity snowmanBlockEntity)) {
			return super.useItemOn(itemStack, state, level, pos, player, hand, hitResult);
		}

		SnowmanInteractionHit hit = raycastInteractionHit(lowerState, level, lowerPos, player, hitResult);
		if (hit == null) {
			return super.useItemOn(itemStack, state, level, pos, player, hand, hitResult);
		}

		if (itemStack.is(ModItems.SNOWBALL_MITTEN_ITEM.get())) {
			rotateSnowball(player, snowmanBlockEntity, hit, lowerPos);

			playSoundAndChangeEvent(state, level, player, lowerPos, SoundEvents.ITEM_FRAME_ROTATE_ITEM);
			return InteractionResult.SUCCESS;
		}

		InteractionResult wearItemResult = tryWearItem(itemStack, player, snowmanBlockEntity, hit);
		if (wearItemResult != null) {
			if (wearItemResult.consumesAction()) {
				playSoundAndChangeEvent(state, level, player, lowerPos, SoundEvents.ITEM_FRAME_ADD_ITEM);
			}
			return wearItemResult;
		}

		InteractionResult addDecorationResult = tryAddDecoration(itemStack, player, snowmanBlockEntity, hit);
		if (addDecorationResult != null) {
			playSoundAndChangeEvent(state, level, player, lowerPos, SoundEvents.ITEM_FRAME_ADD_ITEM);
			return addDecorationResult;
		}

		if (itemStack.isEmpty()) {
			InteractionResult removeDecorationResult = tryRemoveDecoration(level, player, snowmanBlockEntity, hit);
			if (removeDecorationResult != null) {
				playSoundAndChangeEvent(state, level, player, lowerPos, SoundEvents.ITEM_FRAME_REMOVE_ITEM);
				return removeDecorationResult;
			}

			InteractionResult removeWornItemResult = tryRemoveWornItem(level, player, snowmanBlockEntity, hit);
			if (removeWornItemResult != null) {
				playSoundAndChangeEvent(state, level, player, lowerPos, SoundEvents.ITEM_FRAME_REMOVE_ITEM);
				return removeWornItemResult;
			}
		}

		return super.useItemOn(itemStack, state, level, pos, player, hand, hitResult);
	}

	private static void rotateSnowball(@NonNull Player player, SnowmanBlockEntity snowmanBlockEntity, SnowmanInteractionHit hit, BlockPos lowerPos) {
		double currentRotation = snowmanBlockEntity.getRotation(hit.ball());

		Vec3 hitOffset = hit.localPos().yRot((float) Math.toRadians(hit.rotation()));
		Vec3 toCentre = Vec3.atBottomCenterOf(lowerPos).subtract(player.getEyePosition());
		double cross = toCentre.x * hitOffset.z - toCentre.z * hitOffset.x;

		if (cross >= 0) {
			snowmanBlockEntity.setRotation(hit.ball(), Mth.wrapDegrees(currentRotation + DEGREES_PER_HIT));
		} else {
			snowmanBlockEntity.setRotation(hit.ball(), Mth.wrapDegrees(currentRotation - DEGREES_PER_HIT));
		}
	}

	private static @Nullable InteractionResult tryWearItem(@NonNull ItemStack itemStack, @NonNull Player player, SnowmanBlockEntity snowmanBlockEntity, SnowmanInteractionHit hit) {
		for (SnowballSize snowballSize : SnowballSize.values()) {
			if (hit.ball() == snowballSize && itemStack.is(snowballSize.getItemTagKey())) {
				if (!snowmanBlockEntity.getItem(hit.ball()).isEmpty()) {
					return InteractionResult.PASS;
				}

				ItemStack splitStack = itemStack.consumeAndReturn(1, player);
				snowmanBlockEntity.setItem(hit.ball(), splitStack);

				return InteractionResult.SUCCESS;
			}
		}
		return null;
	}

	private static @Nullable InteractionResult tryRemoveWornItem(@NonNull Level level, @NonNull Player player, SnowmanBlockEntity snowmanBlockEntity, SnowmanInteractionHit hit) {
		ItemStack currentSnowballItemStack = snowmanBlockEntity.getItem(hit.ball());
		if (!currentSnowballItemStack.isEmpty()) {
			if (!level.isClientSide()) {
				player.getInventory().placeItemBackInInventory(currentSnowballItemStack, Prediction.PREDICTED);
			}
			snowmanBlockEntity.setItem(hit.ball(), ItemStack.EMPTY);

			return InteractionResult.SUCCESS;
		}
		return null;
	}

	private static @Nullable InteractionResult tryAddDecoration(@NonNull ItemStack itemStack, @NonNull Player player, SnowmanBlockEntity snowmanBlockEntity, SnowmanInteractionHit hit) {
		for (SnowmanDecorationType<? extends SnowmanDecoration> decorationType : ModRegistries.SNOWMAN_DECORATION_TYPE) {
			var result = decorationType.tryPlaceItem(itemStack, hit);
			if (result.isPresent()) {
				var placement = result.get();
				itemStack.consume(placement.decoration().getDrop().count(), player);

				snowmanBlockEntity.addDecoration(placement);

				return InteractionResult.SUCCESS;
			}
		}
		return null;
	}

	private static @Nullable InteractionResult tryRemoveDecoration(@NonNull Level level, @NonNull Player player, SnowmanBlockEntity snowmanBlockEntity, SnowmanInteractionHit hit) {
		DecorationPlacement placement = snowmanBlockEntity.getDecorationForHit(hit);
		if (placement != null) {
			if (!level.isClientSide()) {
				player.getInventory().placeItemBackInInventory(placement.decoration().getDrop(), Prediction.PREDICTED);
			}
			snowmanBlockEntity.removeDecoration(placement);

			return InteractionResult.SUCCESS;
		}
		return null;
	}

	private static void playSoundAndChangeEvent(@NonNull BlockState state, @NonNull Level level, @NonNull Player player, BlockPos lowerPos, SoundEvent sound) {
		level.playSound(null, lowerPos, sound,
			SoundSource.BLOCKS, 1.0F, 1.0F);
		level.gameEvent(GameEvent.BLOCK_CHANGE, lowerPos, GameEvent.Context.of(player, state));
	}

	@Override
	protected @NonNull List<ItemStack> getDrops(@NonNull BlockState state, LootParams.@NonNull Builder params) {
		if (state.getValue(HALF) == DoubleBlockHalf.UPPER) {
			return Collections.emptyList();
		}

		List<ItemStack> items = new ArrayList<>(super.getDrops(state, params));

		BlockEntity blockEntity = params.getOptionalParameter(LootContextParams.BLOCK_ENTITY);
		if (blockEntity instanceof SnowmanBlockEntity snowmanBlockEntity) {
			for (SnowballSize snowballSize : SnowballSize.values()) {
				ItemStack snowballItem = snowmanBlockEntity.getItem(snowballSize);
				if (!snowballItem.isEmpty()) {
					items.add(snowballItem);
				}

				for (DecorationPlacement decorationPlacement : snowmanBlockEntity.getDecorationsForSnowball(snowballSize)) {
					ItemStack decorationItem = decorationPlacement.decoration().getDrop();
					if (!decorationItem.isEmpty()) {
						items.add(decorationItem);
					}
				}
			}
		}

		return items;
	}

	@Override
	protected boolean canSurvive(final @NonNull BlockState state, final LevelReader level, final BlockPos pos) {
		BlockState belowState = level.getBlockState(pos.below());
		if (state.getValue(HALF).equals(DoubleBlockHalf.UPPER)) {
			return belowState.is(ModBlocks.SNOWMAN_BLOCK.get());
		}

		return SnowballHelper.canSurvive(level, pos);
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
			if (level.getBlockState(pos.above()).getBlock() != ModBlocks.SNOWMAN_BLOCK.get()) {
				return Blocks.AIR.defaultBlockState();
			}

			return super.updateShape(state, level, ticks, pos, directionToNeighbour, neighbourPos, neighbourState, random);
		}
		// If this is the upper block, copy its state.
		if (state.getValue(HALF) == DoubleBlockHalf.UPPER && level.getBlockState(pos.below()).getBlock() == ModBlocks.SNOWMAN_BLOCK.get()) {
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

		if (SnowballHelper.canFitUpperHalf(level, pos)) {
			BlockState newState = defaultBlockState();

			ItemStack item = context.getItemInHand();
			if (item.has(ModComponents.PARTIAL_SNOW.get())) {
				newState = Objects.requireNonNull(item.get(ModComponents.PARTIAL_SNOW.get()))
					.applyToBlockState(newState)
					.setValue(SNOWY, true);
			}

			newState = SnowballHelper.addPartialSnowProperties(newState, currentState);

			return newState;
		} else {
			return null;
		}
	}

	@Override
	protected @NonNull ItemStack getCloneItemStack(@NonNull LevelReader level, @NonNull BlockPos pos, @NonNull BlockState state, boolean includeData) {
		BlockPos lowerPos = SnowballHelper.getLowerPos(state, pos);
		BlockState lowerState = level.getBlockState(lowerPos);

		ItemStack item = super.getCloneItemStack(level, lowerPos, lowerState, includeData);

		if (includeData) {
			DataComponentPatch.Builder builder = DataComponentPatch.builder();

			if (state.getValue(SNOWY)) {
				builder.set(ModComponents.PARTIAL_SNOW.get(), PartialSnowComponent.fromBlockState(lowerState));
			}

			item.applyComponents(builder.build());
		}

		return item;
	}

	@Override
	public void setPlacedBy(final @NonNull Level level, final @NonNull BlockPos pos, final @NonNull BlockState state, final LivingEntity by, final @NonNull ItemStack itemStack) {
		level.setBlockAndUpdate(pos.above(), state.setValue(HALF, DoubleBlockHalf.UPPER));
	}

	@Override
	protected void randomTick(final @NonNull BlockState state, final @NonNull ServerLevel level, final @NonNull BlockPos pos, final @NonNull RandomSource random) {
		if (state.getValue(HALF) == DoubleBlockHalf.UPPER) {
			return;
		}

		SnowballHelper.randomTickSnowy(state, level, pos, pos.above());
	}

	@Override
	public @Nullable BlockEntity newBlockEntity(@NonNull BlockPos blockPos, @NonNull BlockState blockState) {
		return new SnowmanBlockEntity(blockPos, blockState);
	}

	@Override
	protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(NORTH, EAST, SOUTH, WEST, HALF, SNOWY);
	}

	private static @Nullable SnowmanInteractionHit raycastInteractionHit(@NonNull BlockState state, @NonNull Level level, @NonNull BlockPos pos, @NonNull Player player, @NonNull BlockHitResult hitResult) {
		BlockPos lowerPos = SnowballHelper.getLowerPos(state, pos);

		if (!(level.getBlockEntity(lowerPos) instanceof SnowmanBlockEntity snowmanBlockEntity)) {
			return null;
		}

		Vec3 lookFrom = player.getEyePosition();
		Vec3 lookDirection = hitResult.getLocation().subtract(lookFrom).normalize();
		Vec3 lookTo = lookFrom.add(lookDirection.scale(player.blockInteractionRange() + 1));

		SnowmanInteractionHit currentHit = null;
		double currentDistance = Double.MAX_VALUE;
		double bottomHeight = 0;

		for (SnowballSize snowballSize : SnowballSize.VALUES_REVERSE) {
			double size = snowballSize.getSize() / 16.0;
			Vec3 bottomCentre = Vec3.atBottomCenterOf(lowerPos).add(0, bottomHeight + (size / 2), 0);
			bottomHeight += size;

			double rotation = snowmanBlockEntity.getRotation(snowballSize);
			// The negative rotation here seems to make everything work.
			Vec3 localFrom = lookFrom.subtract(bottomCentre).yRot((float) Math.toRadians(-rotation));
			Vec3 localTo = lookTo.subtract(bottomCentre).yRot((float) Math.toRadians(-rotation));

			Optional<Vec3> clip = AABB.ofSize(Vec3.ZERO, size, size, size).clip(localFrom, localTo);
			if (clip.isEmpty()) {
				continue;
			}

			Vec3 intersection = clip.get();
			Vec3 intersectionAbs = new Vec3(Math.abs(intersection.x), Math.abs(intersection.y), Math.abs(intersection.z));
			double distance = intersection.distanceTo(localFrom);
			if (distance >= currentDistance) {
				continue;
			}
			currentDistance = distance;

			Direction face;
			if (intersectionAbs.y >= intersectionAbs.x && intersectionAbs.y >= intersectionAbs.z) {
				face = intersection.y > 0 ? Direction.UP : Direction.DOWN;
			} else if (intersectionAbs.x >= intersectionAbs.z) {
				face = intersection.x > 0 ? Direction.EAST : Direction.WEST;
			} else {
				face = intersection.z > 0 ? Direction.SOUTH : Direction.NORTH;
			}

			Vec3 localDirection = lookDirection.yRot((float) Math.toRadians(-rotation));

			currentHit = new SnowmanInteractionHit(snowballSize, rotation, face, hitResult.getDirection(), intersection, localDirection, lookDirection);
		}

		return currentHit;
	}
}
