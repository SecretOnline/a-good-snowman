package co.secretonline.agoodsnowman.block;

import co.secretonline.agoodsnowman.AGoodSnowman;
import co.secretonline.agoodsnowman.item.SnowballBlockItem;
import co.secretonline.agoodsnowman.platform.ServerServiceLoader;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

import java.util.function.Supplier;

public class ModBlocks {
	private static final Identifier PARTIAL_SNOW_LAYER_ID = AGoodSnowman.id("partial_snow_layer");
	public static final ResourceKey<Block> PARTIAL_SNOW_LAYER_KEY = ResourceKey.create(Registries.BLOCK, PARTIAL_SNOW_LAYER_ID);
	public static final Supplier<Block> PARTIAL_SNOW_LAYER_BLOCK = ServerServiceLoader.REGISTRY.register(
		BuiltInRegistries.BLOCK,
		PARTIAL_SNOW_LAYER_ID,
		() -> new PartialSnowLayerBlock(BlockBehaviour.Properties.of()
			.mapColor(MapColor.SNOW)
			.noCollision()
			.replaceable()
			.forceSolidOff()
			.randomTicks()
			.strength(0.1F)
			.requiresCorrectToolForDrops()
			.sound(BlockSoundSets.SNOW)
			.pushReaction(PushReaction.POPPED)
			.setId(PARTIAL_SNOW_LAYER_KEY)));

	public static final ResourceKey<Item> PARTIAL_SNOW_LAYER_ITEM_KEY = ResourceKey.create(Registries.ITEM, PARTIAL_SNOW_LAYER_ID);
	public static final Supplier<Item> PARTIAL_SNOW_LAYER_ITEM = ServerServiceLoader.REGISTRY.register(
		BuiltInRegistries.ITEM,
		PARTIAL_SNOW_LAYER_ID,
		() -> new BlockItem(PARTIAL_SNOW_LAYER_BLOCK.get(), new Item.Properties()
			.useBlockDescriptionPrefix()
			.setId(PARTIAL_SNOW_LAYER_ITEM_KEY)));

	private static final Identifier SNOWBALL_ID = AGoodSnowman.id("snowball");
	public static final ResourceKey<Block> SNOWBALL_KEY = ResourceKey.create(Registries.BLOCK, SNOWBALL_ID);
	public static final Supplier<Block> SNOWBALL_BLOCK = ServerServiceLoader.REGISTRY.register(
		BuiltInRegistries.BLOCK,
		SNOWBALL_ID,
		() -> new SnowballBlock(BlockBehaviour.Properties.of()
			.mapColor(MapColor.SNOW)
			.noOcclusion()
			.randomTicks()
			.strength(0.1F)
			.requiresCorrectToolForDrops()
			.sound(BlockSoundSets.SNOW)
			.pushReaction(PushReaction.POPPED)
			.setId(SNOWBALL_KEY)));

	public static final ResourceKey<Item> SNOWBALL_ITEM_KEY = ResourceKey.create(Registries.ITEM, SNOWBALL_ID);
	public static final Supplier<Item> SNOWBALL_ITEM = ServerServiceLoader.REGISTRY.register(
		BuiltInRegistries.ITEM,
		SNOWBALL_ID,
		() -> new SnowballBlockItem(SNOWBALL_BLOCK.get(), new Item.Properties()
			.useBlockDescriptionPrefix()
			.setId(SNOWBALL_ITEM_KEY)));

	private static final Identifier SNOWMAN_ID = AGoodSnowman.id("snowman");
	public static final ResourceKey<Block> SNOWMAN_KEY = ResourceKey.create(Registries.BLOCK, SNOWMAN_ID);
	public static final Supplier<Block> SNOWMAN_BLOCK = ServerServiceLoader.REGISTRY.register(
		BuiltInRegistries.BLOCK,
		SNOWMAN_ID,
		() -> new SnowmanBlock(BlockBehaviour.Properties.of()
			.mapColor(MapColor.SNOW)
			.noOcclusion()
			.randomTicks()
			.strength(0.1F)
			.sound(BlockSoundSets.SNOW)
			.pushReaction(PushReaction.POPPED)
			.setId(SNOWMAN_KEY)));

	public static final ResourceKey<Item> SNOWMAN_ITEM_KEY = ResourceKey.create(Registries.ITEM, SNOWMAN_ID);
	public static final Supplier<Item> SNOWMAN_ITEM = ServerServiceLoader.REGISTRY.register(
		BuiltInRegistries.ITEM,
		SNOWMAN_ID,
		() -> new BlockItem(SNOWMAN_BLOCK.get(), new Item.Properties()
			.useBlockDescriptionPrefix()
			.setId(SNOWMAN_ITEM_KEY)));

	public static void initialize() {
	}
}
