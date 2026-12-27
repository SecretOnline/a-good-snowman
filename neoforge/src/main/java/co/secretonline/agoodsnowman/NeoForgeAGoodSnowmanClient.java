package co.secretonline.agoodsnowman;

import co.secretonline.agoodsnowman.platform.ClientServiceLoader;
import co.secretonline.agoodsnowman.platform.NeoForgeClientRegistryHelper;
import co.secretonline.agoodsnowman.renderer.blockentity.ModBlockEntityRenderers;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;

@Mod(value = AGoodSnowman.MOD_ID, dist = Dist.CLIENT)
@EventBusSubscriber(modid = AGoodSnowman.MOD_ID, value = Dist.CLIENT)
public class NeoForgeAGoodSnowmanClient {

	public NeoForgeAGoodSnowmanClient(IEventBus modBus) {
		ModBlockEntityRenderers.initialize();

		if (ClientServiceLoader.REGISTRY instanceof NeoForgeClientRegistryHelper neoForgeRegistryHelper) {
			neoForgeRegistryHelper.registerToBus(modBus);
		} else {
			throw new NullPointerException("Registry helper was not for NeoForge");
		}
	}
}
