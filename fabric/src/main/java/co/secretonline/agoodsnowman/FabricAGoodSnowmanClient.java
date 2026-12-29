package co.secretonline.agoodsnowman;

import co.secretonline.agoodsnowman.platform.ClientServiceLoader;
import co.secretonline.agoodsnowman.renderer.blockentity.ModBlockEntityRenderers;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.model.loading.v1.PreparableModelLoadingPlugin;

import java.util.concurrent.CompletableFuture;

import static co.secretonline.agoodsnowman.helper.SnowmanDecorationModelHelper.findDecorationModels;

public class FabricAGoodSnowmanClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		ModBlockEntityRenderers.initialize();

		PreparableModelLoadingPlugin.register(
			(state, executor) -> CompletableFuture.supplyAsync(() -> findDecorationModels(state.resourceManager()), executor),
			ClientServiceLoader.MODEL_HELPER::registerModels);
	}
}
