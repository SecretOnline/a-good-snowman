package co.secretonline.agoodsnowman.helper;

import co.secretonline.agoodsnowman.block.BaseSnowball;
import co.secretonline.agoodsnowman.tag.ModItemTags;
import com.mojang.serialization.Codec;
import net.minecraft.tags.TagKey;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import org.jspecify.annotations.NonNull;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public enum SnowballSize implements StringRepresentable {
	SMALL("small", 1, 8, ModItemTags.SNOWMAN_WEARS_ON_HEAD),
	MEDIUM("medium", 2, 10, ModItemTags.SNOWMAN_WEARS_ON_UPPER_BODY),
	LARGE("large", 3, 12, ModItemTags.SNOWMAN_WEARS_ON_LOWER_BODY);

	public static final List<SnowballSize> VALUES_REVERSE = Collections.unmodifiableList(Arrays.asList(values()).reversed());

	private final String name;
	private final int snowballOrdinal;
	private final int size;
	private final TagKey<Item> itemTagKey;

	SnowballSize(String name, int snowballOrdinal, int size, TagKey<Item> itemTagKey) {
		this.name = name;
		this.snowballOrdinal = snowballOrdinal;
		this.size = size;
		this.itemTagKey = itemTagKey;
	}

	public int getSnowballOrdinal() {
		return snowballOrdinal;
	}

	public int getSize() {
		return size;
	}

	public TagKey<Item> getItemTagKey() {
		return itemTagKey;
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

	public boolean smallerThan(SnowballSize size) {
		return this.snowballOrdinal < size.snowballOrdinal;
	}

	public boolean largerThan(SnowballSize size) {
		return this.snowballOrdinal > size.snowballOrdinal;
	}

	@Override
	public @NonNull String getSerializedName() {
		return name;
	}

	public static final Codec<SnowballSize> CODEC = StringRepresentable.fromEnum(SnowballSize::values);
	public static final EnumMapCodecGenerator<SnowballSize> ENUM_MAP_CODEC_GENERATOR = new EnumMapCodecGenerator<>(SnowballSize.class);
}
