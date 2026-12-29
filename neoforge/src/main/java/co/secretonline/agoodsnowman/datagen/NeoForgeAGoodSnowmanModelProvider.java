package co.secretonline.agoodsnowman.datagen;

import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.ModelProvider;
import net.minecraft.data.PackOutput;
import org.jspecify.annotations.NonNull;

public class NeoForgeAGoodSnowmanModelProvider extends ModelProvider {
	public NeoForgeAGoodSnowmanModelProvider(PackOutput output) {
		super(output);
	}

	@Override
	protected void registerModels(@NonNull BlockModelGenerators blockModels, @NonNull ItemModelGenerators itemModels) {
		ModelDatagen.generateBlockModels(blockModels.blockStateOutput,  blockModels.itemModelOutput, blockModels.modelOutput);
		ModelDatagen.generateSnowmanDecorationModels(blockModels.modelOutput);
		ModelDatagen.generateItemModels(itemModels.itemModelOutput,  itemModels.modelOutput);
	}
}
