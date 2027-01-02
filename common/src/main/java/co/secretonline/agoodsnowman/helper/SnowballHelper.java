package co.secretonline.agoodsnowman.helper;

import co.secretonline.agoodsnowman.block.BasePartialSnow;
import co.secretonline.agoodsnowman.block.BaseSnowball;
import co.secretonline.agoodsnowman.block.ModBlocks;
import co.secretonline.agoodsnowman.block.entity.SnowmanBlockEntity;
import co.secretonline.agoodsnowman.item.component.SnowballsComponent;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

public class SnowballHelper {
	public static BlockPos getLowerPos(BlockState blockState, BlockPos pos) {
		return blockState.getValue(BaseSnowball.HALF) == DoubleBlockHalf.LOWER ? pos : pos.below();
	}

	public static boolean canFitUpperHalf(LevelReader level, BlockPos lowerPos) {
		return lowerPos.getY() < level.getMaxY()
			&& level.getBlockState(lowerPos.above()).canBeReplaced();
	}

	public static VoxelShape getSnowballVoxelShape(boolean hasSmall, boolean hasMedium, boolean hasLarge, boolean isLower) {
		VoxelShape shape = Shapes.empty();

		double baseY = isLower ? 0 : -16;

		if (hasLarge) {
			shape = Shapes.or(shape, Block.column(SnowballSize.LARGE.getSize(), baseY, baseY + SnowballSize.LARGE.getSize()));
			baseY += SnowballSize.LARGE.getSize();
		}
		if (hasMedium) {
			shape = Shapes.or(shape, Block.column(SnowballSize.MEDIUM.getSize(), baseY, baseY + SnowballSize.MEDIUM.getSize()));
			baseY += SnowballSize.MEDIUM.getSize();
		}
		if (hasSmall) {
			shape = Shapes.or(shape, Block.column(SnowballSize.SMALL.getSize(), baseY, baseY + SnowballSize.SMALL.getSize()));
			baseY += SnowballSize.SMALL.getSize();
		}

		return shape;
	}

	public static BlockState addPartialSnowProperties(BlockState currentState, BlockState previousState) {
		if (previousState.is(Blocks.SNOW)) {
			return currentState
				.setValue(BasePartialSnow.NORTH, true)
				.setValue(BasePartialSnow.EAST, true)
				.setValue(BasePartialSnow.SOUTH, true)
				.setValue(BasePartialSnow.WEST, true)
				.trySetValue(BaseSnowball.SNOWY, true);
		}
		if (previousState.is(ModBlocks.PARTIAL_SNOW_LAYER_BLOCK.get())) {
			return currentState
				.setValue(BasePartialSnow.NORTH, previousState.getValue(BasePartialSnow.NORTH))
				.setValue(BasePartialSnow.EAST, previousState.getValue(BasePartialSnow.EAST))
				.setValue(BasePartialSnow.SOUTH, previousState.getValue(BasePartialSnow.SOUTH))
				.setValue(BasePartialSnow.WEST, previousState.getValue(BasePartialSnow.WEST))
				.trySetValue(BaseSnowball.SNOWY, true);
		}
		if (previousState.is(ModBlocks.SNOWBALL_BLOCK.get()) ||
			previousState.is(ModBlocks.SNOWMAN_BLOCK.get())) {
			return currentState
				.setValue(BasePartialSnow.NORTH, previousState.getValue(BasePartialSnow.NORTH))
				.setValue(BasePartialSnow.EAST, previousState.getValue(BasePartialSnow.EAST))
				.setValue(BasePartialSnow.SOUTH, previousState.getValue(BasePartialSnow.SOUTH))
				.setValue(BasePartialSnow.WEST, previousState.getValue(BasePartialSnow.WEST))
				.trySetValue(BaseSnowball.SNOWY, previousState.getOptionalValue(BaseSnowball.SNOWY).orElse(false));
		}

		return currentState;
	}

	public static @Nullable BlockState tryStackSnowballs(BlockState currentState, SnowballsComponent added) {
		if (!currentState.is(ModBlocks.SNOWBALL_BLOCK.get())) {
			return null;
		}

		SnowballSize currentSmallest = SnowballsComponent.fromBlockState(currentState).getSmallestSnowball();
		SnowballSize addedLargest = added.getLargestSnowball();
		if (addedLargest == null) {
			return null;
		}

		if (currentSmallest != null && !addedLargest.smallerThan(currentSmallest)) {
			return null;
		}

		BlockState newState = added.applyToBlockState(currentState, true);
		if (SnowballsComponent.fromBlockState(newState).isFull()) {
			newState = addPartialSnowProperties(ModBlocks.SNOWMAN_BLOCK.get().defaultBlockState(), newState);
		}

		return newState;
	}

	public static void placeStackedBlockState(Level level, BlockPos pos, BlockState state, @Nullable Player player) {
		if (state.is(ModBlocks.SNOWMAN_BLOCK.get())) {
			placeSnowman(level, pos, state, player);
			return;
		}

		level.setBlockAndUpdate(pos, state);
		if (BaseSnowball.hasMultipleSnowballs(state)) {
			level.setBlockAndUpdate(pos.above(), state.setValue(BaseSnowball.HALF, DoubleBlockHalf.UPPER));
		}
	}

	public static void placeSnowman(Level level, BlockPos pos, BlockState blockState, @Nullable Player player) {
		level.setBlock(pos, blockState, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
		level.setBlock(pos.above(), blockState.setValue(BaseSnowball.HALF, DoubleBlockHalf.UPPER), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
		level.updateNeighborsAt(pos, ModBlocks.SNOWMAN_BLOCK.get());
		level.updateNeighborsAt(pos.above(), ModBlocks.SNOWMAN_BLOCK.get());

		// Set the snowman to be facing the player.
		if (player != null && level.getBlockEntity(pos) instanceof SnowmanBlockEntity snowmanBlockEntity) {
			Vec3 toPlayer = player.position().subtract(Vec3.atBottomCenterOf(pos));
			double angleToPlayer = Math.toDegrees(Math.atan2(toPlayer.x, toPlayer.z));
			double snappedAngle = Mth.wrapDegrees((Math.round(angleToPlayer / 15.0) * 15.0) + 180);

			snowmanBlockEntity.setRotation(SnowballSize.SMALL, snappedAngle);
			snowmanBlockEntity.setRotation(SnowballSize.MEDIUM, snappedAngle);
			snowmanBlockEntity.setRotation(SnowballSize.LARGE, snappedAngle);
		}

		level.playSound(null, pos, SoundEvents.PLAYER_LEVELUP,
			SoundSource.BLOCKS, 1.0F, 2.0F);
	}

}
