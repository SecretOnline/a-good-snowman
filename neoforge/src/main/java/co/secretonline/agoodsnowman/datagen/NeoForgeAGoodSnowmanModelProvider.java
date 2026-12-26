package co.secretonline.agoodsnowman.datagen;

import co.secretonline.agoodsnowman.item.ModItems;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.ModelProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.util.CommonColors;
import org.jspecify.annotations.NonNull;

public class NeoForgeAGoodSnowmanModelProvider extends ModelProvider {
	public NeoForgeAGoodSnowmanModelProvider(PackOutput output) {
		super(output);
	}

	@Override
	protected void registerModels(@NonNull BlockModelGenerators blockModels, @NonNull ItemModelGenerators itemModels) {
		generateBlockStateModels(blockModels);
		generateItemModels(itemModels);
	}

	public void generateBlockStateModels(BlockModelGenerators blockStateModelGenerator) {

	}

	public void generateItemModels(ItemModelGenerators itemModelGenerator) {
		itemModelGenerator.generateItemWithTintedBaseLayer(
			ModItems.SNOWBALL_MITTEN_ITEM.get(),
			CommonColors.TEXTURE_TINT_COLORS.red());
	}
}
