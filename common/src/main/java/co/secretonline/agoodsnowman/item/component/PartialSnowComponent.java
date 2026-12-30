package co.secretonline.agoodsnowman.item.component;

import co.secretonline.agoodsnowman.block.BasePartialSnow;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.block.state.BlockState;

public record PartialSnowComponent(boolean north, boolean east, boolean south, boolean west) {

	public BlockState applyToBlockState(BlockState state) {
		return state
			.setValue(BasePartialSnow.NORTH, north)
			.setValue(BasePartialSnow.EAST, east)
			.setValue(BasePartialSnow.SOUTH, south)
			.setValue(BasePartialSnow.WEST, west);
	}

	public static PartialSnowComponent fromBlockState(BlockState state) {
		return new PartialSnowComponent(
			state.getValue(BasePartialSnow.NORTH),
			state.getValue(BasePartialSnow.EAST),
			state.getValue(BasePartialSnow.SOUTH),
			state.getValue(BasePartialSnow.WEST));
	}

	public static Codec<PartialSnowComponent> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			Codec.BOOL.fieldOf("north").forGetter(PartialSnowComponent::north),
			Codec.BOOL.fieldOf("east").forGetter(PartialSnowComponent::east),
			Codec.BOOL.fieldOf("south").forGetter(PartialSnowComponent::south),
			Codec.BOOL.fieldOf("west").forGetter(PartialSnowComponent::west))
		.apply(instance, PartialSnowComponent::new));
}
