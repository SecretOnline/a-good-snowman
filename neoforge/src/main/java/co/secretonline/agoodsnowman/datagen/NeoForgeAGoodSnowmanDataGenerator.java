package co.secretonline.agoodsnowman.datagen;

import net.minecraft.data.recipes.RecipeProvider;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.neoforge.data.event.GatherDataRegistryEntriesEvent;

@EventBusSubscriber(value = Dist.CLIENT)
public class NeoForgeAGoodSnowmanDataGenerator {

	@SubscribeEvent
	public static void gatherData(GatherDataEvent.Client event) {
		event.addProvider(NeoForgeAGoodSnowmanModelProvider::new);
		event.addProvider(NeoForgeAGoodSnowmanItemTagProvider::new);
	}

	@SubscribeEvent
	public static void gatherRegistryData(GatherDataRegistryEntriesEvent event) {
		event.add(RecipeProvider.asBootstrap(RecipeDatagen::new));
	}
}
