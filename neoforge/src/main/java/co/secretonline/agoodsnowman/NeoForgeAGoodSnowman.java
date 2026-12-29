package co.secretonline.agoodsnowman;

import co.secretonline.agoodsnowman.block.ModBlocks;
import co.secretonline.agoodsnowman.block.entity.ModBlockEntities;
import co.secretonline.agoodsnowman.decoration.ModDecorations;
import co.secretonline.agoodsnowman.item.ModItems;
import co.secretonline.agoodsnowman.platform.NeoForgeServerRegistryHelper;
import co.secretonline.agoodsnowman.platform.ServerServiceLoader;
import co.secretonline.agoodsnowman.registries.ModRegistries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.NewRegistryEvent;

@Mod(value = AGoodSnowman.MOD_ID)
@EventBusSubscriber(modid = AGoodSnowman.MOD_ID)
public class NeoForgeAGoodSnowman {
	public NeoForgeAGoodSnowman(IEventBus modBus) {
		ModRegistries.initialize();
		ModDecorations.initialize();
		ModItems.initialize();
		ModBlocks.initialize();
		ModBlockEntities.initialize();

		if (ServerServiceLoader.REGISTRY instanceof NeoForgeServerRegistryHelper neoForgeRegistryHelper) {
			neoForgeRegistryHelper.registerToBus(modBus);
		} else {
			throw new NullPointerException("Registry helper was not for NeoForge");
		}
	}

	@SubscribeEvent
	public static void registerRegistries(NewRegistryEvent event) {
		event.register(ModRegistries.SNOWMAN_DECORATION_TYPE);
	}
}
