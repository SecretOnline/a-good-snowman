package co.secretonline.agoodsnowman.item.component;

import co.secretonline.agoodsnowman.block.BaseSnowball;
import co.secretonline.agoodsnowman.helper.SnowballSize;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

public record SnowballsComponent(boolean small, boolean medium, boolean large) {

	public BlockState applyToBlockState(BlockState state) {
		return this.applyToBlockState(state, false);
	}

	public BlockState applyToBlockState(BlockState state, boolean merge) {
		if (merge) {
			return state
				.setValue(BaseSnowball.SNOWBALL_SMALL, state.getValue(BaseSnowball.SNOWBALL_SMALL) || small)
				.setValue(BaseSnowball.SNOWBALL_MEDIUM, state.getValue(BaseSnowball.SNOWBALL_MEDIUM) || medium)
				.setValue(BaseSnowball.SNOWBALL_LARGE, state.getValue(BaseSnowball.SNOWBALL_LARGE) || large);
		}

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

	public boolean isFull() {
		return small && medium && large;
	}

	public @Nullable SnowballSize getLargestSnowball() {
		if (large) {
			return SnowballSize.LARGE;
		}
		if (medium) {
			return SnowballSize.MEDIUM;
		}
		if (small) {
			return SnowballSize.SMALL;
		}

		return null;
	}

	public @Nullable SnowballSize getSmallestSnowball() {
		if (small) {
			return SnowballSize.SMALL;
		}
		if (medium) {
			return SnowballSize.MEDIUM;
		}
		if (large) {
			return SnowballSize.LARGE;
		}

		return null;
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
