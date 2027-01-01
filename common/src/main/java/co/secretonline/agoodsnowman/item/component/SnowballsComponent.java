package co.secretonline.agoodsnowman.item.component;

import co.secretonline.agoodsnowman.block.BasePartialSnow;
import co.secretonline.agoodsnowman.block.BaseSnowball;
import co.secretonline.agoodsnowman.helper.SnowballSize;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.block.state.BlockState;

public record SnowballsComponent(boolean small, boolean medium, boolean large) {

	public BlockState applyToBlockState(BlockState state) {
		return state
			.setValue(BaseSnowball.SNOWBALL_SMALL, small)
			.setValue(BaseSnowball.SNOWBALL_MEDIUM, medium)
			.setValue(BaseSnowball.SNOWBALL_LARGE, large);
	}
	public boolean hasSnowball(SnowballSize snowballSize) {
		return switch (snowballSize) {
			case SMALL -> small;
			case MEDIUM -> medium;
			case LARGE -> large;
		};
	}

	public static SnowballsComponent fromBlockState(BlockState state) {
		return new SnowballsComponent(
			state.getValue(BaseSnowball.SNOWBALL_SMALL),
			state.getValue(BaseSnowball.SNOWBALL_MEDIUM),
			state.getValue(BaseSnowball.SNOWBALL_LARGE));
	}

	public static SnowballsComponent ofSize(SnowballSize size) {
		return new SnowballsComponent(
			size == SnowballSize.SMALL,
			size == SnowballSize.MEDIUM,
			size == SnowballSize.LARGE);
	}

	public static Codec<SnowballsComponent> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			Codec.BOOL.fieldOf("small").forGetter(SnowballsComponent::small),
			Codec.BOOL.fieldOf("medium").forGetter(SnowballsComponent::medium),
			Codec.BOOL.fieldOf("large").forGetter(SnowballsComponent::large))
		.apply(instance, SnowballsComponent::new));
}
