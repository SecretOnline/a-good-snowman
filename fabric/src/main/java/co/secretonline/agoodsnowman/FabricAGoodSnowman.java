package co.secretonline.agoodsnowman;

import co.secretonline.agoodsnowman.block.ModBlocks;
import co.secretonline.agoodsnowman.block.entity.ModBlockEntities;
import co.secretonline.agoodsnowman.decoration.ModDecorations;
import co.secretonline.agoodsnowman.item.ModItems;
import co.secretonline.agoodsnowman.registries.ModRegistries;
import net.fabricmc.api.ModInitializer;

public class FabricAGoodSnowman implements ModInitializer {

	@Override
	public void onInitialize() {
		ModRegistries.initialize();
		ModDecorations.initialize();
		ModBlocks.initialize();
		ModBlockEntities.initialize();
		ModItems.initialize();
	}
}
