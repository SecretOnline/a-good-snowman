package co.secretonline.agoodsnowman.helper;

import co.secretonline.agoodsnowman.block.BaseSnowball;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import org.jspecify.annotations.NonNull;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public enum SnowballSize implements StringRepresentable {
	SMALL("small", 1, 8),
	MEDIUM("medium", 2, 10),
	LARGE("large", 3, 12);

	public static List<SnowballSize> VALUES_REVERSE = Collections.unmodifiableList(Arrays.asList(values()).reversed());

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
			case SMALL -> BaseSnowball.SNOWBALL_SMALL;
			case MEDIUM -> BaseSnowball.SNOWBALL_MEDIUM;
			case LARGE -> BaseSnowball.SNOWBALL_LARGE;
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
