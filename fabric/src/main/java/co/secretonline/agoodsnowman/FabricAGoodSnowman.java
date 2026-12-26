package co.secretonline.agoodsnowman;

import co.secretonline.agoodsnowman.item.ModItems;
import net.fabricmc.api.ModInitializer;

public class FabricAGoodSnowman implements ModInitializer {

	@Override
	public void onInitialize() {
		ModItems.initialize();
	}
}
