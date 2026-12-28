package co.secretonline.agoodsnowman.platform;

import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

import java.util.function.Supplier;

/**
 * Both (Neo)Forge and Fabric have their own ways of registering things to the registry, with not much overlap.
 */
public interface ServerRegistryHelper {
	<T, U extends T> DeferredRegistryObject<U> register(Registry<T> objRegistry, Identifier id, Supplier<U> objSupplier);

	<T> Registry<T> createRegistry(ResourceKey<Registry<T>> key);
}
