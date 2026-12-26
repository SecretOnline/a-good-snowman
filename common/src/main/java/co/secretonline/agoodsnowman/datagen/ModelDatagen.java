package co.secretonline.agoodsnowman.datagen;

import co.secretonline.agoodsnowman.AGoodSnowman;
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
	private static Identifier createSnowTemplate(String part) {
		return AGoodSnowman.id("block/partial_snow_layer_" + part);
	}

	public static void generateBlockModels(Consumer<BlockModelDefinitionGenerator> blockStateOutput, ItemModelOutput itemModelOutput, BiConsumer<Identifier, ModelInstance> modelOutput) {
		blockStateOutput.accept(createPartialSnowLayerGenerator(ModBlocks.PARTIAL_SNOW_LAYER_BLOCK.get()));
	}

	private static MultiPartGenerator createPartialSnowLayerGenerator(Block block) {
		return MultiPartGenerator.multiPart(block)
			.with(
				or(
					condition().term(BlockStateProperties.NORTH, true),
					condition().term(BlockStateProperties.EAST, true)),
				partialSnowLayerPartVariant("corner_ne"))
			.with(
				or(
					condition().term(BlockStateProperties.NORTH, true),
					condition().term(BlockStateProperties.WEST, true)),
				partialSnowLayerPartVariant("corner_nw"))
			.with(
				or(
					condition().term(BlockStateProperties.SOUTH, true),
					condition().term(BlockStateProperties.EAST, true)),
				partialSnowLayerPartVariant("corner_se"))
			.with(
				or(
					condition().term(BlockStateProperties.SOUTH, true),
					condition().term(BlockStateProperties.WEST, true)),
				partialSnowLayerPartVariant("corner_sw"))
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
		return plainVariant(createSnowTemplate(part));
	}

	public static void generateItemModels(ItemModelOutput itemModelOutput, BiConsumer<Identifier, ModelInstance> modelOutput) {
		tintedItem(ModItems.SNOWBALL_MITTEN_ITEM.get(), CommonColors.TEXTURE_TINT_COLORS.red(), itemModelOutput, modelOutput);

		simpleBlock(ModBlocks.PARTIAL_SNOW_LAYER_BLOCK.get(), itemModelOutput);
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
