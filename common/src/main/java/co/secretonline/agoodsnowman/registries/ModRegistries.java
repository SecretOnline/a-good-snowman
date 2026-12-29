package co.secretonline.agoodsnowman.registries;

import co.secretonline.agoodsnowman.AGoodSnowman;
import co.secretonline.agoodsnowman.decoration.core.Decoration;
import co.secretonline.agoodsnowman.decoration.core.DecorationType;
import co.secretonline.agoodsnowman.platform.ServerServiceLoader;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;

public class ModRegistries {

	public static final ResourceKey<Registry<DecorationType<? extends Decoration>>> DECORATION_TYPE_REGISTRY_KEY = ResourceKey.createRegistryKey(AGoodSnowman.id("decoration"));
	public static final Registry<DecorationType<? extends Decoration>> DECORATION_TYPE = ServerServiceLoader.REGISTRY.createRegistry(DECORATION_TYPE_REGISTRY_KEY);

	public static void initialize() {
	}
}
