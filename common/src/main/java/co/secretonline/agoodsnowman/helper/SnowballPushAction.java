package co.secretonline.agoodsnowman.helper;

import co.secretonline.agoodsnowman.block.BasePartialSnow;
import co.secretonline.agoodsnowman.block.BaseSnowball;
import co.secretonline.agoodsnowman.block.ModBlocks;
import co.secretonline.agoodsnowman.item.component.SnowballsComponent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.gameevent.GameEvent;
import org.jspecify.annotations.Nullable;

public record SnowballPushAction(BlockPos startPos, BlockState newStartState,
																 BlockPos destinationPos, BlockState newDestinationState,
																 Behavior behavior) {

	public static @Nullable SnowballPushAction tryPush(LevelReader level, BlockPos lowerBlockPos, Direction pushDirection) {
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

		Behavior pushBehavior = Behavior.PLACE;

		// If this snowball is on top of another, then we also need to check the block in front and above to make sure it's free to move.
		// If it's an existing snowball block whether it fits is checked below.
		if (BaseSnowball.getNumberOfSnowballs(lowerState) > 1) {
			// This specifically uses the pushed position, so we're checking the neighbor of the upper half of the current block.
			BlockState pushedUpperState = level.getBlockState(pushedPos.above());
			if (!(pushedUpperState.canBeReplaced() || pushedUpperState.is(ModBlocks.SNOWBALL_BLOCK.get()))) {
				return null;
			}
		}

		// The current block with either be a snowball block with fewer snowballs, or empty (and become a partial layer).
		BlockState newLowerState = lowerState
			.setValue(sizeToRemove.getProperty(), false)
			.setValue(BasePartialSnow.PROPERTY_BY_DIRECTION.get(pushDirection), false);
		if (BaseSnowball.getNumberOfSnowballs(newLowerState) == 0) {
			if (newLowerState.getValue(BaseSnowball.SNOWY)) {
				newLowerState = SnowballHelper.addPartialSnowProperties(
					ModBlocks.PARTIAL_SNOW_LAYER_BLOCK.get().defaultBlockState(),
					newLowerState);
			} else {
				newLowerState = Blocks.AIR.defaultBlockState();
			}
		}

		BlockState newDestinationState;
		if (destinationState.canBeReplaced()) {
			newDestinationState = SnowballHelper.addPartialSnowProperties(ModBlocks.SNOWBALL_BLOCK.get().defaultBlockState(), destinationState);

			// If pushing onto a snow layer, increase the size.
			if (destinationState.is(Blocks.SNOW)) {
				if (destinationState.getValue(SnowLayerBlock.LAYERS) > 1) {
					return null;
				}

				sizeToAdd = sizeToRemove.next();
			}

			// Override new properties based on the push.
			newDestinationState = newDestinationState
				.setValue(BasePartialSnow.PROPERTY_BY_DIRECTION.get(pushDirection.getOpposite()), false)
				.setValue(sizeToAdd.getProperty(), true);

			// The new state MUST be final at this point.
			// Check to see whether the block should fall/break instead. This happens if the block below the destination
			// is empty, or is the top half of snowballs.
			BlockState belowDestinationState = level.getBlockState(destinationPos.below());
			if (FallingBlock.isFree(belowDestinationState)
				|| (belowDestinationState.is(ModBlocks.SNOWBALL_BLOCK.get()) && belowDestinationState.getValue(BaseSnowball.HALF) == DoubleBlockHalf.UPPER)) {
				pushBehavior = Behavior.FALL;
			} else if (!newDestinationState.canSurvive(level, destinationPos)) {
				pushBehavior = Behavior.BREAK;
			}
		} else if (destinationState.is(ModBlocks.SNOWBALL_BLOCK.get()) && destinationState.getValue(BaseSnowball.HALF) == DoubleBlockHalf.LOWER) {
			// Make sure the block above can actually accept it.
			if (!BaseSnowball.hasMultipleSnowballs(destinationState) && !SnowballHelper.canFitUpperHalf(level, destinationPos)) {
				return null;
			}

			// And make sure that the block above the current snowball's base is either part of this snowball or replaceable.
			if (!shouldAddToBelow) {
				if (!BaseSnowball.hasMultipleSnowballs(lowerState) && !SnowballHelper.canFitUpperHalf(level, lowerBlockPos)) {
					return null;
				}
			}

			newDestinationState = SnowballHelper.tryStackSnowballs(destinationState, SnowballsComponent.ofSize(sizeToAdd));
			if (newDestinationState == null) {
				return null;
			}

			if (!shouldAddToBelow) {
				newDestinationState = newDestinationState
					.setValue(BasePartialSnow.PROPERTY_BY_DIRECTION.get(pushDirection.getOpposite()), false);
			}
		} else {
			return null;
		}

		return new SnowballPushAction(lowerBlockPos, newLowerState, destinationPos, newDestinationState, pushBehavior);
	}

	private static boolean canStackOnBelowBlock(LevelReader level, BlockPos destinationPos, SnowballSize size) {
		BlockState destinationState = level.getBlockState(destinationPos);
		BlockState belowState = level.getBlockState(destinationPos.below());

		return (destinationState.canBeReplaced() || destinationState.is(ModBlocks.SNOWBALL_BLOCK.get()))
			&& belowState.is(ModBlocks.SNOWBALL_BLOCK.get())
			&& belowState.getValue(BaseSnowball.HALF) == DoubleBlockHalf.LOWER
			&& SnowballHelper.tryStackSnowballs(belowState, SnowballsComponent.ofSize(size)) != null;
	}

	public void apply(Level level, Player player) {
		// Update current block
		level.setBlockAndUpdate(this.startPos, this.newStartState);
		if (BaseSnowball.getNumberOfSnowballs(this.newStartState) == 1) {
			level.setBlockAndUpdate(this.startPos.above(), Blocks.AIR.defaultBlockState());
		}
		level.gameEvent(GameEvent.BLOCK_CHANGE, this.startPos, GameEvent.Context.of(player, this.newStartState));

		// Update destination block
		switch (this.behavior) {
			case PLACE -> {
				SnowballHelper.placeStackedBlockState(level, this.destinationPos, this.newDestinationState, player);

				SoundEvents.SNOW.placeSound().ifPresent(sound -> level.playSound(null, this.destinationPos, sound,
					SoundSource.BLOCKS, 1.0F, 1.0F));
				level.gameEvent(GameEvent.BLOCK_CHANGE, this.destinationPos, GameEvent.Context.of(player, this.newDestinationState));
			}
			case FALL -> {
				FallingBlockEntity entity = FallingBlockEntity.fall(level, this.destinationPos, this.newDestinationState);
				// Disable item drops, as it drops an item in an invalid state by default (no snowballs at all) and turn off
				// placement after the entity lands so we can update the state manually in the breaking code.
				entity.dropItem = false;
				entity.disableDrop();

				SoundEvents.SNOW.breakSound().ifPresent(sound -> level.playSound(null, this.destinationPos, sound,
					SoundSource.BLOCKS, 1.0F, 1.0F));
			}
			case BREAK -> {
				level.setBlockAndUpdate(this.destinationPos, this.newDestinationState);
				level.destroyBlock(this.destinationPos, true, player);
			}
		}
	}

	public enum Behavior {
		PLACE,
		FALL,
		BREAK
	}
}
