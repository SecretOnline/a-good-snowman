package co.secretonline.agoodsnowman.helper;

import co.secretonline.agoodsnowman.block.BaseSnowball;
import co.secretonline.agoodsnowman.block.entity.SnowmanBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.Optional;

public class SnowballHelper {
	public static BlockPos getLowerPos(BlockState blockState, BlockPos pos) {
		return blockState.getValue(BaseSnowball.HALF) == DoubleBlockHalf.LOWER ? pos : pos.below();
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
}
