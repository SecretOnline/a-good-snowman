package co.secretonline.agoodsnowman;

import co.secretonline.agoodsnowman.helper.SnowmanDecorationModelHelper;
import co.secretonline.agoodsnowman.platform.ClientServiceLoader;
import co.secretonline.agoodsnowman.platform.NeoForgeClientRegistryHelper;
import co.secretonline.agoodsnowman.renderer.blockentity.ModBlockEntityRenderers;
import co.secretonline.agoodsnowman.renderer.item.ModSelectItemModelProperties;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.AddClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.ModelEvent;

import java.util.Set;

@Mod(value = AGoodSnowman.MOD_ID, dist = Dist.CLIENT)
@EventBusSubscriber(modid = AGoodSnowman.MOD_ID, value = Dist.CLIENT)
public class NeoForgeAGoodSnowmanClient {

	public NeoForgeAGoodSnowmanClient(IEventBus modBus) {
		ModBlockEntityRenderers.initialize();
		ModSelectItemModelProperties.initialize();

		if (ClientServiceLoader.REGISTRY instanceof NeoForgeClientRegistryHelper neoForgeRegistryHelper) {
			neoForgeRegistryHelper.registerToBus(modBus);
		} else {
			throw new NullPointerException("Registry helper was not for NeoForge");
		}
	}

	@SubscribeEvent
	public static void registerRegistries(ModelEvent.RegisterStandalone event) {
		Set<Identifier> identifiers = SnowmanDecorationModelHelper.findDecorationModels(Minecraft.getInstance().getResourceManager());
		ClientServiceLoader.MODEL_HELPER.registerModels(identifiers, event);
	}

	@SubscribeEvent
	static void onReload(AddClientReloadListenersEvent event) {
		event.addListener(AGoodSnowman.id("snowman_wearable"), AGoodSnowmanClientState.SNOWMAN_WEARABLE_MANAGER);
	}
}
