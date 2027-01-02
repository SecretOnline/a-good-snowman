package co.secretonline.agoodsnowman.block;

import co.secretonline.agoodsnowman.helper.SnowballHelper;
import co.secretonline.agoodsnowman.helper.SnowballSize;
import co.secretonline.agoodsnowman.item.component.SnowballsComponent;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.NonNull;

public interface BaseSnowball {
	EnumProperty<DoubleBlockHalf> HALF = BlockStateProperties.DOUBLE_BLOCK_HALF;
	BooleanProperty SNOWY = BlockStateProperties.SNOWY;
	BooleanProperty SNOWBALL_SMALL = BooleanProperty.create("snowball_small");
	BooleanProperty SNOWBALL_MEDIUM = BooleanProperty.create("snowball_medium");
	BooleanProperty SNOWBALL_LARGE = BooleanProperty.create("snowball_large");

	static boolean hasMultipleSnowballs(BlockState state) {
		return getNumberOfSnowballs(state) > 1;
	}

	static int getNumberOfSnowballs(BlockState state) {
		int count = 0;
		for (SnowballSize size : SnowballSize.values()) {
			if (state.getValueOrElse(size.getProperty(), false)) {
				count++;
			}
		}

		return count;
	}

	static VoxelShape getSnowballVoxelShape(BlockState state) {
		return SnowballHelper.getSnowballVoxelShape(
			state.getValue(SNOWBALL_SMALL),
			state.getValue(SNOWBALL_MEDIUM),
			state.getValue(SNOWBALL_LARGE),
			state.getValue(HALF) == DoubleBlockHalf.LOWER);
	}

	static @NonNull SnowballSize getSmallestSize(BlockState state) {
		SnowballsComponent component = SnowballsComponent.fromBlockState(state);
		SnowballSize size = component.getSmallestSnowball();

		if (size == null) {
			throw new IllegalStateException("Snowball has no snowballs");
		}

		return size;
	}
}
