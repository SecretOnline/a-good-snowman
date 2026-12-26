package co.secretonline.agoodsnowman.block;

import net.minecraft.core.Direction;
import net.minecraft.util.Util;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.Map;

public interface BasePartialSnow {
	BooleanProperty NORTH = BlockStateProperties.NORTH;
	BooleanProperty EAST = BlockStateProperties.EAST;
	BooleanProperty SOUTH = BlockStateProperties.SOUTH;
	BooleanProperty WEST = BlockStateProperties.WEST;
	Map<Direction, BooleanProperty> PROPERTY_BY_DIRECTION = PipeBlock.PROPERTY_BY_DIRECTION
		.entrySet()
		.stream()
		.filter(e -> e.getKey().getAxis().isHorizontal())
		.collect(Util.toMap());

	static VoxelShape getPartialSnowVoxelShape(BlockState state) {
		VoxelShape shape = Shapes.or(
			Block.box(14, 0, 0, 16, 2, 2),
			Block.box(0, 0, 0, 2, 2, 2),
			Block.box(14, 0, 14, 16, 2, 16),
			Block.box(0, 0, 14, 2, 2, 16)
		);

		if (state.getValue(NORTH)) {
			shape = Shapes.or(shape, Block.box(2, 0, 0, 14, 2, 2));
		}
		if (state.getValue(EAST)) {
			shape = Shapes.or(shape, Block.box(14, 0, 2, 16, 2, 14));
		}
		if (state.getValue(SOUTH)) {
			shape = Shapes.or(shape, Block.box(2, 0, 14, 14, 2, 16));
		}
		if (state.getValue(WEST)) {
			shape = Shapes.or(shape, Block.box(0, 0, 2, 2, 2, 14));
		}

		return shape;
	}
}
