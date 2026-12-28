package co.secretonline.agoodsnowman.platform;

import net.fabricmc.fabric.api.event.registry.FabricRegistryBuilder;
import net.fabricmc.fabric.api.event.registry.RegistryAttribute;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

import java.util.function.Supplier;

public class FabricServerRegistryHelper implements ServerRegistryHelper {
	@Override
	public <T, U extends T> DeferredRegistryObject<U> register(Registry<T> objRegistry, Identifier id, Supplier<U> objSupplier) {
		return new FabricDeferredRegistryObject<>(Registry.register(objRegistry, id, objSupplier.get()));
	}

	@Override
	public <T> Registry<T> createRegistry(ResourceKey<Registry<T>> key) {
		return FabricRegistryBuilder.create(key)
			.attribute(RegistryAttribute.SYNCED)
			.buildAndRegister();
	}

	public static class FabricDeferredRegistryObject<T> implements DeferredRegistryObject<T> {
		private final T obj;

		public FabricDeferredRegistryObject(T obj) {
			this.obj = obj;
		}

		public T get() {
			return this.obj;
		}
	}
}
