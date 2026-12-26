package co.secretonline.agoodsnowman.datagen;

import co.secretonline.agoodsnowman.AGoodSnowman;
import co.secretonline.agoodsnowman.block.BaseSnowball;
import co.secretonline.agoodsnowman.block.ModBlocks;
import co.secretonline.agoodsnowman.item.ModItems;
import net.minecraft.client.color.item.Dye;
import net.minecraft.client.data.models.ItemModelOutput;
import net.minecraft.client.data.models.MultiVariant;
import net.minecraft.client.data.models.blockstates.BlockModelDefinitionGenerator;
import net.minecraft.client.data.models.blockstates.ConditionBuilder;
import net.minecraft.client.data.models.blockstates.MultiPartGenerator;
import net.minecraft.client.data.models.model.*;
import net.minecraft.client.renderer.block.dispatch.Variant;
import net.minecraft.client.renderer.block.dispatch.multipart.CombinedCondition;
import net.minecraft.client.renderer.block.dispatch.multipart.Condition;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.resources.Identifier;
import net.minecraft.util.CommonColors;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.stream.Stream;

public class ModelDatagen {

	public static void generateBlockModels(Consumer<BlockModelDefinitionGenerator> blockStateOutput, ItemModelOutput itemModelOutput, BiConsumer<Identifier, ModelInstance> modelOutput) {
		blockStateOutput.accept(createPartialSnowLayerGenerator(ModBlocks.PARTIAL_SNOW_LAYER_BLOCK.get()));

		MultiPartGenerator snowballGenerator = createPartialSnowLayerGenerator(ModBlocks.SNOWBALL_BLOCK.get())
			.with(
				condition().term(BaseSnowball.SNOWBALL_3, true),
				snowballPartVariant(3, false, false))
			.with(
				and(
					condition().term(BaseSnowball.SNOWBALL_2, true),
					condition().term(BaseSnowball.SNOWBALL_3, false)),
				snowballPartVariant(2, false, false))
			.with(
				and(
					condition().term(BaseSnowball.SNOWBALL_2, true),
					condition().term(BaseSnowball.SNOWBALL_3, true)),
				snowballPartVariant(2, false, true))
			.with(
				and(
					condition().term(BaseSnowball.SNOWBALL_1, true),
					condition().term(BaseSnowball.SNOWBALL_2, false),
					condition().term(BaseSnowball.SNOWBALL_3, false)),
				snowballPartVariant(1, false, false))
			.with(
				and(
					condition().term(BaseSnowball.SNOWBALL_1, true),
					condition().term(BaseSnowball.SNOWBALL_2, true),
					condition().term(BaseSnowball.SNOWBALL_3, false)),
				snowballPartVariant(1, true, false))
			.with(
				and(
					condition().term(BaseSnowball.SNOWBALL_1, true),
					condition().term(BaseSnowball.SNOWBALL_2, false),
					condition().term(BaseSnowball.SNOWBALL_3, true)),
				snowballPartVariant(1, false, true))
			.with(
				and(
					condition().term(BaseSnowball.SNOWBALL_1, true),
					condition().term(BaseSnowball.SNOWBALL_2, true),
					condition().term(BaseSnowball.SNOWBALL_3, true)),
				snowballPartVariant(1, true, true));
		blockStateOutput.accept(snowballGenerator);
	}

	private static MultiPartGenerator createPartialSnowLayerGenerator(Block block) {
		return MultiPartGenerator.multiPart(block)
			.with(partialSnowLayerPartVariant("corner_ne"))
			.with(partialSnowLayerPartVariant("corner_nw"))
			.with(partialSnowLayerPartVariant("corner_se"))
			.with(partialSnowLayerPartVariant("corner_sw"))
			.with(
				condition().term(BlockStateProperties.NORTH, true),
				partialSnowLayerPartVariant("side_n"))
			.with(
				condition().term(BlockStateProperties.EAST, true),
				partialSnowLayerPartVariant("side_e"))
			.with(
				condition().term(BlockStateProperties.SOUTH, true),
				partialSnowLayerPartVariant("side_s"))
			.with(
				condition().term(BlockStateProperties.WEST, true),
				partialSnowLayerPartVariant("side_w"));
	}

	private static ConditionBuilder condition() {
		return new ConditionBuilder();
	}

	private static Condition or(final ConditionBuilder... terms) {
		return new CombinedCondition(CombinedCondition.Operation.OR, Stream.of(terms).map(ConditionBuilder::build).toList());
	}

	private static Condition and(final ConditionBuilder... terms) {
		return new CombinedCondition(CombinedCondition.Operation.AND, Stream.of(terms).map(ConditionBuilder::build).toList());
	}

	private static Variant plainModel(final Identifier model) {
		return new Variant(model);
	}

	private static MultiVariant variant(final Variant variant) {
		return new MultiVariant(WeightedList.of(variant));
	}

	private static MultiVariant plainVariant(final Identifier model) {
		return variant(plainModel(model));
	}

	private static MultiVariant partialSnowLayerPartVariant(String part) {
		return plainVariant(AGoodSnowman.id("block/partial_snow_layer_" + part));
	}

	private static MultiVariant snowballPartVariant(int number, boolean on2, boolean on3) {
		StringBuilder suffixBuilder = new StringBuilder();
		if (on2 || on3) {
			suffixBuilder.append("_on_");
			if (on2 && on3) {
				suffixBuilder.append("3_2");
			} else if (on3) {
				suffixBuilder.append("3");
			} else {
				suffixBuilder.append("2");
			}
		}

		return plainVariant(AGoodSnowman.id("block/snowball_" + number + suffixBuilder));
	}

	public static void generateItemModels(ItemModelOutput itemModelOutput, BiConsumer<Identifier, ModelInstance> modelOutput) {
		tintedItem(ModItems.SNOWBALL_MITTEN_ITEM.get(), CommonColors.TEXTURE_TINT_COLORS.red(), itemModelOutput, modelOutput);

		simpleBlock(ModBlocks.PARTIAL_SNOW_LAYER_BLOCK.get(), itemModelOutput);
		simpleBlock(ModBlocks.SNOWBALL_BLOCK.get(), itemModelOutput);
	}

	private static void tintedItem(Item item, int defaultColor, ItemModelOutput itemModelOutput, BiConsumer<Identifier, ModelInstance> modelOutput) {
		Material tintedLayer = TextureMapping.getItemTexture(item);
		Identifier model = ModelLocationUtils.getModelLocation(item);
		ModelTemplates.FLAT_ITEM.create(model, TextureMapping.layer0(tintedLayer), modelOutput);

		itemModelOutput.accept(item, ItemModelUtils.tintedModel(model, new Dye(defaultColor)));
	}

	private static void simpleBlock(Block block, ItemModelOutput itemModelOutput) {
		Identifier model = ModelLocationUtils.getModelLocation(block);
		itemModelOutput.accept(block.asItem(), ItemModelUtils.plainModel(model));
	}
}
