package co.secretonline.agoodsnowman.item;

import co.secretonline.agoodsnowman.block.BaseSnowball;
import co.secretonline.agoodsnowman.block.ModBlocks;
import co.secretonline.agoodsnowman.helper.SnowballHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

public class SnowballBlockItem extends BlockItem {
	public SnowballBlockItem(Block block, Properties properties) {
		super(block, properties);
	}

	@Override
	public @Nullable BlockPlaceContext updatePlacementContext(@NonNull BlockPlaceContext context) {
		BlockPos clickedPos = context.getClickedPos();
		BlockState clickedBlockState = context.getClickedBlockState();

		// If a snowball is clicked on an upper half (i.e. placing a small snowball onto a medium that's on a large)
		// then redirect the placement to the lower half.
		if (clickedBlockState.is(this.getBlock())) {
			if (clickedBlockState.getValue(BaseSnowball.HALF) == DoubleBlockHalf.UPPER) {
				return BlockPlaceContext.at(context, clickedPos.below(), Direction.UP);
			}
		}

		return context;
	}

	@Override
	protected boolean placeBlock(@NonNull BlockPlaceContext context, @NonNull BlockState placementState) {
		// If this placement caused the block to convert to a snowman, then we need to force the placement to prevent issues.
		if (placementState.is(ModBlocks.SNOWMAN_BLOCK.get())) {
			SnowballHelper.placeSnowman(context.getLevel(), context.getClickedPos(), placementState, context.getPlayer());
			return true;
		}

		return super.placeBlock(context, placementState);
	}
}
