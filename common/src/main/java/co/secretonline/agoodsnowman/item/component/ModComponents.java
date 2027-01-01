package co.secretonline.agoodsnowman.item.component;

import co.secretonline.agoodsnowman.AGoodSnowman;
import co.secretonline.agoodsnowman.platform.ServerServiceLoader;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.predicates.DataComponentPredicate;
import net.minecraft.core.registries.BuiltInRegistries;

import java.util.function.Supplier;

public class ModComponents {
	public static final Supplier<DataComponentType<PartialSnowComponent>> PARTIAL_SNOW = ServerServiceLoader.REGISTRY.register(
		BuiltInRegistries.DATA_COMPONENT_TYPE,
		AGoodSnowman.id("partial_snow"),
		() -> DataComponentType.<PartialSnowComponent>builder()
			.persistent(PartialSnowComponent.CODEC)
			.build());

	public static final Supplier<DataComponentType<SnowballsComponent>> SNOWBALLS = ServerServiceLoader.REGISTRY.register(
		BuiltInRegistries.DATA_COMPONENT_TYPE,
		AGoodSnowman.id("snowballs"),
		() -> DataComponentType.<SnowballsComponent>builder()
			.persistent(SnowballsComponent.CODEC)
			.build());

	public static final Supplier<DataComponentType<SnowmanContentsComponent>> SNOWMAN_CONTENTS = ServerServiceLoader.REGISTRY.register(
		BuiltInRegistries.DATA_COMPONENT_TYPE,
		AGoodSnowman.id("snowman_contents"),
		() -> DataComponentType.<SnowmanContentsComponent>builder()
			.persistent(SnowmanContentsComponent.CODEC)
			.build());

	public static void initialize() {
	}
}
