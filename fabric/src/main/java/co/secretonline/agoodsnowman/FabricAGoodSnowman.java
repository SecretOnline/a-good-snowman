package co.secretonline.agoodsnowman;

import co.secretonline.agoodsnowman.block.ModBlocks;
import co.secretonline.agoodsnowman.block.entity.ModBlockEntities;
import co.secretonline.agoodsnowman.decoration.ModDecorations;
import co.secretonline.agoodsnowman.item.ModCreativeModeTabs;
import co.secretonline.agoodsnowman.item.ModItems;
import co.secretonline.agoodsnowman.item.component.ModComponents;
import co.secretonline.agoodsnowman.registries.ModRegistries;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;

public class FabricAGoodSnowman implements ModInitializer {

	@Override
	public void onInitialize() {
		ModRegistries.initialize();
		ModDecorations.initialize();
		ModBlocks.initialize();
		ModBlockEntities.initialize();
		ModItems.initialize();
		ModComponents.initialize();
		ModCreativeModeTabs.initialize();

		CreativeModeTabEvents.modifyOutputEvent(ModCreativeModeTabs.A_GOOD_SNOWMAN_TAB_KEY)
			.register((itemGroup) -> ModCreativeModeTabs.addItems(itemGroup::accept));
	}
}
