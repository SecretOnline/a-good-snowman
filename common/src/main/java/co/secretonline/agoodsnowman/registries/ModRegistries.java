package co.secretonline.agoodsnowman.registries;

import co.secretonline.agoodsnowman.AGoodSnowman;
import co.secretonline.agoodsnowman.decoration.core.SnowmanDecoration;
import co.secretonline.agoodsnowman.decoration.core.SnowmanDecorationType;
import co.secretonline.agoodsnowman.platform.ServerServiceLoader;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;

public class ModRegistries {

	public static final ResourceKey<Registry<SnowmanDecorationType<? extends SnowmanDecoration>>> SNOWMAN_DECORATION_TYPE_REGISTRY_KEY = ResourceKey.createRegistryKey(AGoodSnowman.id("snowman_decoration"));
	public static final Registry<SnowmanDecorationType<? extends SnowmanDecoration>> SNOWMAN_DECORATION_TYPE = ServerServiceLoader.REGISTRY.createRegistry(SNOWMAN_DECORATION_TYPE_REGISTRY_KEY);

	public static void initialize() {
	}
}
