package co.secretonline.agoodsnowman.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class SnowmanBlockEntity extends BlockEntity {
	public SnowmanBlockEntity(BlockPos worldPosition, BlockState blockState) {
		super(ModBlockEntities.TINY_FLOWER_POT_BLOCK_ENTITY.get(), worldPosition, blockState);
	}
}
