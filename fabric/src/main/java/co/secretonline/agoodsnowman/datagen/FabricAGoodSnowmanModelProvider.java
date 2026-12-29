package co.secretonline.agoodsnowman.datagen;

import net.fabricmc.fabric.api.client.datagen.v1.provider.FabricModelProvider;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import org.jspecify.annotations.NonNull;

public class FabricAGoodSnowmanModelProvider extends FabricModelProvider {

	public FabricAGoodSnowmanModelProvider(FabricPackOutput output) {
		super(output);
	}

	@Override
	public void generateBlockStateModels(@NonNull BlockModelGenerators blockStateModelGenerator) {
		ModelDatagen.generateBlockModels(blockStateModelGenerator.blockStateOutput, blockStateModelGenerator.itemModelOutput, blockStateModelGenerator.modelOutput);
		ModelDatagen.generateSnowmanDecorationModels(blockStateModelGenerator.modelOutput);
	}

	@Override
	public void generateItemModels(ItemModelGenerators itemModelGenerator) {
		ModelDatagen.generateItemModels(itemModelGenerator.itemModelOutput, itemModelGenerator.modelOutput);
	}

	@Override
	public @NonNull String getName() {
		return "AGoodSnowmanModelProvider";
	}
}
