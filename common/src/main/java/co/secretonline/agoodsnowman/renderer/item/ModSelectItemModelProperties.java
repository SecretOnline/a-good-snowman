package co.secretonline.agoodsnowman.renderer.item;

import co.secretonline.agoodsnowman.AGoodSnowman;
import co.secretonline.agoodsnowman.item.component.PartialSnowComponent;
import co.secretonline.agoodsnowman.item.component.SnowballsComponent;
import co.secretonline.agoodsnowman.platform.ClientServiceLoader;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.renderer.item.properties.select.SelectItemModelProperty;

import java.util.function.Supplier;

public class ModSelectItemModelProperties {

	public static final Supplier<SelectItemModelProperty.Type<PartialSnowProperty, PartialSnowComponent>> PARTIAL_SNOW = ClientServiceLoader.REGISTRY.register(
		BuiltInClientRegistries.SELECT_ITEM_MODEL_PROPERTY_TYPE,
		AGoodSnowman.id("partial_snow"),
		() -> PartialSnowProperty.TYPE);

	public static final Supplier<SelectItemModelProperty.Type<SnowballsProperty, SnowballsComponent>> SNOWBALLS = ClientServiceLoader.REGISTRY.register(
		BuiltInClientRegistries.SELECT_ITEM_MODEL_PROPERTY_TYPE,
		AGoodSnowman.id("snowballs"),
		() -> SnowballsProperty.TYPE);

	public static void initialize() {
	}
}
