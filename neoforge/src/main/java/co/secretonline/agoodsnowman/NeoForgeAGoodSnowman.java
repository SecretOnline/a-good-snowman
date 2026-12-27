package co.secretonline.agoodsnowman;

import co.secretonline.agoodsnowman.block.ModBlocks;
import co.secretonline.agoodsnowman.block.entity.ModBlockEntities;
import co.secretonline.agoodsnowman.item.ModItems;
import co.secretonline.agoodsnowman.platform.NeoForgeServerRegistryHelper;
import co.secretonline.agoodsnowman.platform.ServerServiceLoader;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;

@Mod(value = AGoodSnowman.MOD_ID)
@EventBusSubscriber(modid = AGoodSnowman.MOD_ID)
public class NeoForgeAGoodSnowman {
	public NeoForgeAGoodSnowman(IEventBus modBus) {
		ModItems.initialize();
		ModBlocks.initialize();
		ModBlockEntities.initialize();

		if (ServerServiceLoader.REGISTRY instanceof NeoForgeServerRegistryHelper neoForgeRegistryHelper) {
			neoForgeRegistryHelper.registerToBus(modBus);
		} else {
			throw new NullPointerException("Registry helper was not for NeoForge");
		}
	}
}
