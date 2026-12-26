package co.secretonline.agoodsnowman.datagen;

import co.secretonline.agoodsnowman.item.ModItems;
import net.fabricmc.fabric.api.client.datagen.v1.provider.FabricModelProvider;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.util.CommonColors;
import org.jspecify.annotations.NonNull;

public class FabricAGoodSnowmanModelProvider extends FabricModelProvider {

	public FabricAGoodSnowmanModelProvider(FabricPackOutput output) {
		super(output);
	}

	@Override
	public void generateBlockStateModels(@NonNull BlockModelGenerators blockStateModelGenerator) {

	}

	@Override
	public void generateItemModels(ItemModelGenerators itemModelGenerator) {
		itemModelGenerator.generateItemWithTintedBaseLayer(
			ModItems.SNOWBALL_MITTEN_ITEM.get(),
			CommonColors.TEXTURE_TINT_COLORS.red());
	}

	@Override
	public @NonNull String getName() {
		return "AGoodSnowmanModelProvider";
	}
}
