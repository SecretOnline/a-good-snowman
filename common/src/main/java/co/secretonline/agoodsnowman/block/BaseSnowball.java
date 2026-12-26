package co.secretonline.agoodsnowman.block;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public interface BaseSnowball {
	EnumProperty<DoubleBlockHalf> HALF = BlockStateProperties.DOUBLE_BLOCK_HALF;
	BooleanProperty SNOWY = BlockStateProperties.SNOWY;
	BooleanProperty SNOWBALL_1 = BooleanProperty.create("snowball_1");
	BooleanProperty SNOWBALL_2 = BooleanProperty.create("snowball_2");
	BooleanProperty SNOWBALL_3 = BooleanProperty.create("snowball_3");

	double SNOWBALL_1_SIZE = 8;
	double SNOWBALL_2_SIZE = 10;
	double SNOWBALL_3_SIZE = 12;

	static boolean hasMultipleSnowballs(BlockState state) {
		return state.getValue(SNOWBALL_3)
			? (state.getValue(SNOWBALL_2) || state.getValue(SNOWBALL_1))
			: (state.getValue(SNOWBALL_2) && state.getValue(SNOWBALL_1));

	}

	static VoxelShape getSnowballVoxelShape(BlockState state) {
		VoxelShape shape = Shapes.empty();

		double baseY = state.getValue(HALF).equals(DoubleBlockHalf.LOWER) ? 0 : -16;

		if (state.getValue(SNOWBALL_3)) {
			shape = Shapes.or(shape, Block.column(SNOWBALL_3_SIZE, baseY, baseY + SNOWBALL_3_SIZE));
			baseY += SNOWBALL_3_SIZE;
		}
		if (state.getValue(SNOWBALL_2)) {
			shape = Shapes.or(shape, Block.column(SNOWBALL_2_SIZE, baseY, baseY + SNOWBALL_2_SIZE));
			baseY += SNOWBALL_2_SIZE;
		}
		if (state.getValue(SNOWBALL_1)) {
			shape = Shapes.or(shape, Block.column(SNOWBALL_1_SIZE, baseY, baseY + SNOWBALL_1_SIZE));
			baseY += SNOWBALL_1_SIZE;
		}

		return shape;
	}
}
