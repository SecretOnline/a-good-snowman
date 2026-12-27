package co.secretonline.agoodsnowman.block;

import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.Shapes;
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
		return getSnowballVoxelShape(
			state.getValue(SNOWBALL_SMALL),
			state.getValue(SNOWBALL_MEDIUM),
			state.getValue(SNOWBALL_LARGE),
			state.getValue(HALF) == DoubleBlockHalf.LOWER);
	}

	static VoxelShape getSnowballVoxelShape(boolean hasSmall, boolean hasMedium, boolean hasLarge, boolean isLower) {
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

	static SnowballSize getSmallestSize(BlockState state) {
		if (state.getValueOrElse(SNOWBALL_SMALL, false)) {
			return SnowballSize.SMALL;
		}
		if (state.getValueOrElse(SNOWBALL_MEDIUM, false)) {
			return SnowballSize.MEDIUM;
		}
		if (state.getValueOrElse(SNOWBALL_LARGE, false)) {
			return SnowballSize.LARGE;
		}

		throw new IllegalStateException("Snowball has no snowballs");
	}

	static boolean canAddSnowball(BlockState state, SnowballSize size) {
		if (!(state.getBlock() instanceof BaseSnowball)) {
			return true;
		}

		return size.getSnowballOrdinal() < getSmallestSize(state).getSnowballOrdinal();
	}

	enum SnowballSize implements StringRepresentable {
		SMALL("small", 1, 8),
		MEDIUM("medium", 2, 10),
		LARGE("large", 3, 12);

		private final String name;
		private final int snowballOrdinal;
		private final int size;

		SnowballSize(String name, int snowballOrdinal, int size) {
			this.name = name;
			this.snowballOrdinal = snowballOrdinal;
			this.size = size;
		}

		public int getSnowballOrdinal() {
			return snowballOrdinal;
		}

		public int getSize() {
			return size;
		}

		public BooleanProperty getProperty() {
			return switch (this) {
				case SMALL -> SNOWBALL_SMALL;
				case MEDIUM -> SNOWBALL_MEDIUM;
				case LARGE -> SNOWBALL_LARGE;
			};
		}

		public SnowballSize next() {
			return switch (this) {
				case SMALL -> MEDIUM;
				case MEDIUM, LARGE -> LARGE;
			};
		}

		public SnowballSize previous() {
			return switch (this) {
				case SMALL, MEDIUM -> SMALL;
				case LARGE -> MEDIUM;
			};
		}

		@Override
		public @NonNull String getSerializedName() {
			return name;
		}
	}
}
