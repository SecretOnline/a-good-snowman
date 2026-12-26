package co.secretonline.agoodsnowman.block;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public interface BaseSnowball {
	BooleanProperty SNOWY = BlockStateProperties.SNOWY;
	BooleanProperty SNOWBALL_1 = BooleanProperty.create("snowball_1");
	BooleanProperty SNOWBALL_2 = BooleanProperty.create("snowball_2");
	BooleanProperty SNOWBALL_3 = BooleanProperty.create("snowball_3");

	double SNOWBALL_1_SIZE = 10;
	double SNOWBALL_2_SIZE = 12;
	double SNOWBALL_3_SIZE = 14;

	static VoxelShape getSnowballVoxelShape(BlockState state) {
		VoxelShape shape = Shapes.empty();

		double baseY = 0;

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
