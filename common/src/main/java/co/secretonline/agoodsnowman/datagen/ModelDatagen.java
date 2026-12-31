package co.secretonline.agoodsnowman.datagen;

import co.secretonline.agoodsnowman.AGoodSnowman;
import co.secretonline.agoodsnowman.block.BaseSnowball;
import co.secretonline.agoodsnowman.block.ModBlocks;
import co.secretonline.agoodsnowman.decoration.ModDecorations;
import co.secretonline.agoodsnowman.decoration.SimpleSnowmanDecorationType;
import co.secretonline.agoodsnowman.helper.SnowballSize;
import co.secretonline.agoodsnowman.item.ModItems;
import co.secretonline.agoodsnowman.registries.ModRegistries;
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
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import org.jspecify.annotations.Nullable;

import java.util.Arrays;
import java.util.Objects;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.stream.Stream;

public class ModelDatagen {

	public static void generateBlockModels(Consumer<BlockModelDefinitionGenerator> blockStateOutput, ItemModelOutput itemModelOutput, BiConsumer<Identifier, ModelInstance> modelOutput) {
		blockStateOutput.accept(createPartialSnowLayerGenerator(ModBlocks.PARTIAL_SNOW_LAYER_BLOCK.get()));

		MultiPartGenerator snowballGenerator = createPartialSnowLayerGenerator(
			ModBlocks.SNOWBALL_BLOCK.get(),
			and(
				condition().term(BaseSnowball.SNOWY, true),
				condition().term(BaseSnowball.HALF, DoubleBlockHalf.LOWER)))
			.with(
				and(
					condition().term(BaseSnowball.HALF, DoubleBlockHalf.LOWER),
					condition().term(BaseSnowball.SNOWBALL_LARGE, true)),
				snowballPartVariant(SnowballSize.LARGE, false, false))
			.with(
				and(
					condition().term(BaseSnowball.HALF, DoubleBlockHalf.LOWER),
					condition().term(BaseSnowball.SNOWBALL_MEDIUM, true),
					condition().term(BaseSnowball.SNOWBALL_LARGE, false)),
				snowballPartVariant(SnowballSize.MEDIUM, false, false))
			.with(
				and(
					condition().term(BaseSnowball.HALF, DoubleBlockHalf.LOWER),
					condition().term(BaseSnowball.SNOWBALL_MEDIUM, true),
					condition().term(BaseSnowball.SNOWBALL_LARGE, true)),
				snowballPartVariant(SnowballSize.MEDIUM, false, true))
			.with(
				and(
					condition().term(BaseSnowball.HALF, DoubleBlockHalf.LOWER),
					condition().term(BaseSnowball.SNOWBALL_SMALL, true),
					condition().term(BaseSnowball.SNOWBALL_MEDIUM, false),
					condition().term(BaseSnowball.SNOWBALL_LARGE, false)),
				snowballPartVariant(SnowballSize.SMALL, false, false))
			.with(
				and(
					condition().term(BaseSnowball.HALF, DoubleBlockHalf.LOWER),
					condition().term(BaseSnowball.SNOWBALL_SMALL, true),
					condition().term(BaseSnowball.SNOWBALL_MEDIUM, true),
					condition().term(BaseSnowball.SNOWBALL_LARGE, false)),
				snowballPartVariant(SnowballSize.SMALL, true, false))
			.with(
				and(
					condition().term(BaseSnowball.HALF, DoubleBlockHalf.LOWER),
					condition().term(BaseSnowball.SNOWBALL_SMALL, true),
					condition().term(BaseSnowball.SNOWBALL_MEDIUM, false),
					condition().term(BaseSnowball.SNOWBALL_LARGE, true)),
				snowballPartVariant(SnowballSize.SMALL, false, true))
			.with(
				and(
					condition().term(BaseSnowball.HALF, DoubleBlockHalf.LOWER),
					condition().term(BaseSnowball.SNOWBALL_SMALL, true),
					condition().term(BaseSnowball.SNOWBALL_MEDIUM, true),
					condition().term(BaseSnowball.SNOWBALL_LARGE, true)),
				snowballPartVariant(SnowballSize.SMALL, true, true));
		blockStateOutput.accept(snowballGenerator);

		// Snowball rendering happens in the block entity renderer
		MultiPartGenerator snowmanGenerator = createPartialSnowLayerGenerator(
			ModBlocks.SNOWMAN_BLOCK.get(),
			and(
				condition().term(BaseSnowball.SNOWY, true),
				condition().term(BaseSnowball.HALF, DoubleBlockHalf.LOWER)));
		blockStateOutput.accept(snowmanGenerator);
	}


	private static MultiPartGenerator createPartialSnowLayerGenerator(Block block) {
		return createPartialSnowLayerGenerator(block, (Condition)null);
	}

	private static MultiPartGenerator createPartialSnowLayerGenerator(Block block, @Nullable ConditionBuilder conditionBuilder) {
		return createPartialSnowLayerGenerator(block, conditionBuilder != null ? conditionBuilder.build() : null);
	}
	private static MultiPartGenerator createPartialSnowLayerGenerator(Block block, @Nullable Condition condition) {
		MultiPartGenerator generator = MultiPartGenerator.multiPart(block);
		BiConsumer<ConditionBuilder, String> with = (innerConditionBuilder, id) -> {
			MultiVariant variant = partialSnowLayerPartVariant(id);

			if (condition == null) {
				if (innerConditionBuilder == null) {
					generator.with(variant);
				} else {
					generator.with(innerConditionBuilder, variant);
				}
			} else {
				if (innerConditionBuilder == null) {
					generator.with(condition, variant);
				} else {
					generator.with(and(condition, innerConditionBuilder.build()), variant);
				}
			}
		};

		with.accept(null, "corner_ne");
		with.accept(null, "corner_nw");
		with.accept(null, "corner_se");
		with.accept(null, "corner_sw");
		with.accept(
			condition().term(BlockStateProperties.NORTH, true),
			"side_n");
		with.accept(
			condition().term(BlockStateProperties.EAST, true),
			"side_e");
		with.accept(
			condition().term(BlockStateProperties.SOUTH, true),
			"side_s");
		with.accept(
			condition().term(BlockStateProperties.WEST, true),
			"side_w");

		return generator;
	}

	private static ConditionBuilder condition() {
		return new ConditionBuilder();
	}

	private static Condition or(final ConditionBuilder... terms) {
		return new CombinedCondition(CombinedCondition.Operation.OR, Stream.of(terms).map(ConditionBuilder::build).toList());
	}

	private static Condition or(final Condition... terms) {
		return new CombinedCondition(CombinedCondition.Operation.OR, Arrays.asList(terms));
	}

	private static Condition and(final ConditionBuilder... terms) {
		return new CombinedCondition(CombinedCondition.Operation.AND, Stream.of(terms).map(ConditionBuilder::build).toList());
	}

	private static Condition and(final Condition... conditions) {
		return new CombinedCondition(CombinedCondition.Operation.AND, Arrays.asList(conditions));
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

	private static MultiVariant snowballPartVariant(SnowballSize size, boolean onMedium, boolean onLarge) {
		StringBuilder suffixBuilder = new StringBuilder();
		if (onMedium || onLarge) {
			suffixBuilder.append("_on_");
			if (onMedium && onLarge) {
				suffixBuilder.append("medium_large");
			} else if (onLarge) {
				suffixBuilder.append("large");
			} else {
				suffixBuilder.append("medium");
			}
		}

		return plainVariant(AGoodSnowman.id("block/snowball_" + size.getSerializedName() + suffixBuilder));
	}

	public static void generateItemModels(ItemModelOutput itemModelOutput, BiConsumer<Identifier, ModelInstance> modelOutput) {
		tintedItem(ModItems.SNOWBALL_MITTEN_ITEM.get(), CommonColors.TEXTURE_TINT_COLORS.red(), itemModelOutput, modelOutput);
		tintedItemOverlay(ModItems.SCARF_ITEM.get(), CommonColors.TEXTURE_TINT_COLORS.red(), itemModelOutput, modelOutput);

		simpleTintedItem(ModItems.STOVEPIPE_HAT_ITEM.get(), CommonColors.TEXTURE_TINT_COLORS.red(), itemModelOutput);

		simpleBlock(ModBlocks.PARTIAL_SNOW_LAYER_BLOCK.get(), itemModelOutput);
		simpleBlock(ModBlocks.SNOWBALL_BLOCK.get(), itemModelOutput);
	}

	private static void tintedItem(Item item, int defaultColor, ItemModelOutput itemModelOutput, BiConsumer<Identifier, ModelInstance> modelOutput) {
		Material tintedLayer = TextureMapping.getItemTexture(item);
		Identifier model = ModelLocationUtils.getModelLocation(item);
		ModelTemplates.FLAT_ITEM.create(model, TextureMapping.layer0(tintedLayer), modelOutput);

		itemModelOutput.accept(item, ItemModelUtils.tintedModel(model, new Dye(defaultColor)));
	}

	private static void tintedItemOverlay(Item item, int defaultColor, ItemModelOutput itemModelOutput, BiConsumer<Identifier, ModelInstance> modelOutput) {
		Material tintedLayer = TextureMapping.getItemTexture(item);
		Material overlayLayer = TextureMapping.getItemTexture(item, "_overlay");
		Identifier model = ModelLocationUtils.getModelLocation(item);
		ModelTemplates.TWO_LAYERED_ITEM.create(model, TextureMapping.layered(tintedLayer, overlayLayer), modelOutput);

		itemModelOutput.accept(item, ItemModelUtils.tintedModel(model, new Dye(defaultColor)));
	}

	private static void simpleBlock(Block block, ItemModelOutput itemModelOutput) {
		Identifier model = ModelLocationUtils.getModelLocation(block);
		itemModelOutput.accept(block.asItem(), ItemModelUtils.plainModel(model));
	}

	private static void simpleTintedItem(Item item, int defaultColor, ItemModelOutput itemModelOutput) {
		Identifier model = ModelLocationUtils.getModelLocation(item);
		itemModelOutput.accept(item, ItemModelUtils.tintedModel(model, new Dye(defaultColor)));
	}

	private static final ModelTemplate DECORATION_BIT = new ModelTemplate(
		Optional.of(AGoodSnowman.id("snowman_decoration/template_bit")), Optional.empty(), TextureSlot.TEXTURE);
	private static final ModelTemplate DECORATION_CARROT = new ModelTemplate(
		Optional.of(AGoodSnowman.id("snowman_decoration/template_carrot")), Optional.empty(), TextureSlot.TEXTURE);

	public static void generateSnowmanDecorationModels(BiConsumer<Identifier, ModelInstance> modelOutput) {
		simpleSnowmanDecoration(ModDecorations.COAL_DECORATION.get(), DECORATION_BIT, modelOutput);
		simpleSnowmanDecoration(ModDecorations.CHARCOAL_DECORATION.get(), DECORATION_BIT, modelOutput);
		simpleSnowmanDecoration(ModDecorations.CARROT_DECORATION.get(), DECORATION_CARROT, modelOutput);
		simpleSnowmanDecoration(ModDecorations.GOLDEN_CARROT_DECORATION.get(), DECORATION_CARROT, modelOutput);
	}

	private static void simpleSnowmanDecoration(SimpleSnowmanDecorationType type, ModelTemplate template, BiConsumer<Identifier, ModelInstance> modelOutput) {
		Identifier id = Objects.requireNonNull(ModRegistries.SNOWMAN_DECORATION_TYPE.getKey(type));
		Identifier prefixedId = id.withPrefix("snowman_decoration/");
		template.create(
			prefixedId,
			new TextureMapping().put(TextureSlot.TEXTURE, new Material(prefixedId)),
			modelOutput);
	}
}
