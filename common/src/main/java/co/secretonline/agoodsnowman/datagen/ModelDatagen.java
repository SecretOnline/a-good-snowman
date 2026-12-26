package co.secretonline.agoodsnowman.datagen;

import co.secretonline.agoodsnowman.item.ModItems;
import net.minecraft.client.color.item.Dye;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.data.models.ItemModelOutput;
import net.minecraft.client.data.models.blockstates.BlockModelDefinitionGenerator;
import net.minecraft.client.data.models.model.*;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.resources.Identifier;
import net.minecraft.util.CommonColors;
import net.minecraft.world.item.Item;

import java.util.function.BiConsumer;
import java.util.function.Consumer;

public class ModelDatagen {
	public static void generateBlockModels(Consumer<BlockModelDefinitionGenerator> blockStateOutput, ItemModelOutput itemModelOutput, BiConsumer<Identifier, ModelInstance> modelOutput) {

	}

	public static void generateItemModels(ItemModelOutput itemModelOutput, BiConsumer<Identifier, ModelInstance> modelOutput) {
		tintedItem(ModItems.SNOWBALL_MITTEN_ITEM.get(), CommonColors.TEXTURE_TINT_COLORS.red(), itemModelOutput, modelOutput);
	}

	private static void tintedItem(Item item, int defaultColor, ItemModelOutput itemModelOutput, BiConsumer<Identifier, ModelInstance> modelOutput) {
		Material tintedLayer = TextureMapping.getItemTexture(item);
		Identifier model = ModelLocationUtils.getModelLocation(item);
		ModelTemplates.FLAT_ITEM.create(model, TextureMapping.layer0(tintedLayer), modelOutput);

		itemModelOutput.accept(item, ItemModelUtils.tintedModel(model, new Dye(defaultColor)));
	}
}
