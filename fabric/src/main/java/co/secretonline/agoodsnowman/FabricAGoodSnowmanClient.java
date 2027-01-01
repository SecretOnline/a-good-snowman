package co.secretonline.agoodsnowman;

import co.secretonline.agoodsnowman.platform.ClientServiceLoader;
import co.secretonline.agoodsnowman.renderer.blockentity.ModBlockEntityRenderers;
import co.secretonline.agoodsnowman.renderer.item.ModSelectItemModelProperties;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.model.loading.v1.PreparableModelLoadingPlugin;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.minecraft.server.packs.PackType;

import java.util.concurrent.CompletableFuture;

import static co.secretonline.agoodsnowman.helper.SnowmanDecorationModelHelper.findDecorationModels;

public class FabricAGoodSnowmanClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		ModBlockEntityRenderers.initialize();
		ModSelectItemModelProperties.initialize();

		ResourceLoader.get(PackType.CLIENT_RESOURCES).registerReloadListener(AGoodSnowman.id("snowman_wearable"), AGoodSnowmanClientState.SNOWMAN_WEARABLE_MANAGER);

		PreparableModelLoadingPlugin.register(
			(state, executor) -> CompletableFuture.supplyAsync(() -> findDecorationModels(state.resourceManager()), executor),
			ClientServiceLoader.MODEL_HELPER::registerModels);
	}
}
