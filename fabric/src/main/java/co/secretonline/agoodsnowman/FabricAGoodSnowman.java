package co.secretonline.agoodsnowman;

import co.secretonline.agoodsnowman.block.ModBlocks;
import co.secretonline.agoodsnowman.block.entity.ModBlockEntities;
import co.secretonline.agoodsnowman.item.ModItems;
import net.fabricmc.api.ModInitializer;

public class FabricAGoodSnowman implements ModInitializer {

	@Override
	public void onInitialize() {
		ModBlocks.initialize();
		ModBlockEntities.initialize();
		ModItems.initialize();
	}
}
