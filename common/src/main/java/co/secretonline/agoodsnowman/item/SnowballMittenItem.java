package co.secretonline.agoodsnowman.item;

import co.secretonline.agoodsnowman.block.ModBlocks;
import co.secretonline.agoodsnowman.block.SnowballBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.gameevent.GameEvent;
import org.jspecify.annotations.NonNull;

public class SnowballMittenItem extends Item {
	public SnowballMittenItem(Properties properties) {
		super(properties);
	}

	@Override
	public @NonNull InteractionResult useOn(@NonNull UseOnContext context) {
		Level level = context.getLevel();
		BlockPos pos = context.getClickedPos();
		BlockState prevBockState = level.getBlockState(pos);

		if (prevBockState.is(Blocks.SNOW) && prevBockState.getValue(SnowLayerBlock.LAYERS) == 1) {
			if (context.getLevel().isClientSide()) {
				return InteractionResult.SUCCESS;
			}

			BlockState newBlockState = ModBlocks.SNOWBALL_BLOCK.get()
				.defaultBlockState()
				.setValue(SnowballBlock.NORTH, true)
				.setValue(SnowballBlock.EAST, true)
				.setValue(SnowballBlock.SOUTH, true)
				.setValue(SnowballBlock.WEST, true)
				.setValue(SnowballBlock.HALF, DoubleBlockHalf.LOWER)
				.setValue(SnowballBlock.SNOWY, true)
				.setValue(SnowballBlock.SNOWBALL_SMALL, true)
				.setValue(SnowballBlock.SNOWBALL_MEDIUM, false)
				.setValue(SnowballBlock.SNOWBALL_LARGE, false);

			level.setBlockAndUpdate(pos, newBlockState);

			SoundEvents.SNOW.placeSound()
				.ifPresent(sound -> level.playSound(null, pos, sound,
					SoundSource.BLOCKS, 1.0F, 1.0F));

			level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(context.getPlayer(),
				newBlockState));

			return InteractionResult.SUCCESS_SERVER;
		}


		return super.useOn(context);
	}
}
