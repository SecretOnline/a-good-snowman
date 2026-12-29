package co.secretonline.agoodsnowman.platform;

import co.secretonline.agoodsnowman.AGoodSnowman;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.resources.model.ModelDebugName;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.model.standalone.SimpleUnbakedStandaloneModel;
import net.neoforged.neoforge.client.model.standalone.StandaloneModelKey;
import org.jetbrains.annotations.Unmodifiable;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

public class NeoForgeModelHelper implements ModelHelper {
	private volatile Map<Identifier, StandaloneModelKey<BlockStateModel>> knownModels = Map.of();

	@Override
	public <T> void registerModels(@NonNull Collection<Identifier> ids, @NonNull T context) {
		if (!(context instanceof ModelEvent.RegisterStandalone event)) {
			throw new IllegalArgumentException("Tried to register custom models with incorrect context");
		}

		Map<Identifier, StandaloneModelKey<BlockStateModel>> previous = knownModels;
		Map<Identifier, StandaloneModelKey<BlockStateModel>> next = new HashMap<>();

		for (Identifier id : ids) {
			StandaloneModelKey<BlockStateModel> standaloneModelKey = previous.get(id);
			if (standaloneModelKey == null) {
				standaloneModelKey = new StandaloneModelKey<>(new AGoodSnowmanModelDebugName(id));
			}
			event.register(standaloneModelKey, SimpleUnbakedStandaloneModel.blockStateModel(id));
			next.put(id, standaloneModelKey);
		}

		knownModels = Map.copyOf(next);
	}

	@Override
	public @Nullable BlockStateModel getModel(@NonNull Minecraft client, @NonNull Identifier id) {
		var standaloneModelKey = knownModels.get(id);
		if (standaloneModelKey == null) {
			return null;
		}

		ModelManager modelManager = client.getModelManager();
		return modelManager.getStandaloneModel(standaloneModelKey);
	}

	private record AGoodSnowmanModelDebugName(Identifier id) implements ModelDebugName {
		@Override
		public @NonNull String debugName() {
			return AGoodSnowman.MOD_ID + ":ModelKey[" + id.toString() + "]";
		}
	}
}
