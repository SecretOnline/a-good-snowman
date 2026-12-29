package co.secretonline.agoodsnowman.platform;

import net.fabricmc.fabric.api.client.model.loading.v1.ExtraModelKey;
import net.fabricmc.fabric.api.client.model.loading.v1.FabricModelManager;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.model.loading.v1.SimpleUnbakedExtraModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

public class FabricModelHelper implements ModelHelper {
	private volatile Map<Identifier, ExtraModelKey<BlockStateModel>> knownModels = Map.of();

	@Override
	public <T> void registerModels(@NonNull Collection<Identifier> ids, @NonNull T context) {
		if (!(context instanceof ModelLoadingPlugin.Context pluginContext)) {
			throw new IllegalArgumentException("Tried to register custom models with incorrect context");
		}

		Map<Identifier, ExtraModelKey<BlockStateModel>> previous = knownModels;
		Map<Identifier, ExtraModelKey<BlockStateModel>> next = new HashMap<>();

		for (Identifier id : ids) {
			ExtraModelKey<BlockStateModel> extraModelKey = previous.get(id);
			if (extraModelKey == null) {
				extraModelKey = ExtraModelKey.create(id::toString);
			}
			pluginContext.addModel(extraModelKey, SimpleUnbakedExtraModel.blockStateModel(id));
			next.put(id, extraModelKey);
		}

		knownModels = Map.copyOf(next);
	}

	@Override
	public @Nullable BlockStateModel getModel(@NonNull Minecraft client, @NonNull Identifier id) {
		var extraModelKey = knownModels.get(id);
		if (extraModelKey == null) {
			return null;
		}

		FabricModelManager modelManager = client.getModelManager();
		return modelManager.getModel(extraModelKey);
	}
}
