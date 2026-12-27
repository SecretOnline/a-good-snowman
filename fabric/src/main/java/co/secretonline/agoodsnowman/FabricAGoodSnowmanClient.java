package co.secretonline.agoodsnowman;

import co.secretonline.agoodsnowman.renderer.blockentity.ModBlockEntityRenderers;
import net.fabricmc.api.ClientModInitializer;

public class FabricAGoodSnowmanClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		ModBlockEntityRenderers.initialize();
	}
}
