package co.secretonline.agoodsnowman.datagen;

import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;

public class FabricAGoodSnowmanDataGenerator implements DataGeneratorEntrypoint {
	@Override
	public void onInitializeDataGenerator(FabricDataGenerator fabricDataGenerator) {
		FabricDataGenerator.Pack pack = fabricDataGenerator.createPack();

		pack.addProvider(FabricAGoodSnowmanModelProvider::new);
		pack.addProvider(FabricAGoodSnowmanItemTagProvider::new);
		pack.addProvider(FabricAGoodSnowmanRecipeProvider::new);
	}
}
