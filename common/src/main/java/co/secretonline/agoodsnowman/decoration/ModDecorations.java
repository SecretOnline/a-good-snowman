package co.secretonline.agoodsnowman.decoration;

import co.secretonline.agoodsnowman.AGoodSnowman;
import co.secretonline.agoodsnowman.decoration.core.DecorationPlacement;
import co.secretonline.agoodsnowman.decoration.core.SnowmanDecorationType;
import co.secretonline.agoodsnowman.platform.ServerServiceLoader;
import co.secretonline.agoodsnowman.registries.ModRegistries;
import net.minecraft.advancements.predicates.ItemPredicate;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import java.util.function.Supplier;

public class ModDecorations {
	public static final Supplier<SimpleSnowmanDecorationType> COAL_DECORATION = ServerServiceLoader.REGISTRY.register(
		ModRegistries.SNOWMAN_DECORATION_TYPE,
		AGoodSnowman.id("coal"),
		() -> new SimpleSnowmanDecorationType(
			predicateOf(Items.COAL),
			AGoodSnowman.id("snowman_decoration/coal")));

	public static final Supplier<SimpleSnowmanDecorationType> CHARCOAL_DECORATION = ServerServiceLoader.REGISTRY.register(
		ModRegistries.SNOWMAN_DECORATION_TYPE,
		AGoodSnowman.id("charcoal"),
		() -> new SimpleSnowmanDecorationType(
			predicateOf(Items.CHARCOAL),
			AGoodSnowman.id("snowman_decoration/charcoal")));

	public static final Supplier<SimpleSnowmanDecorationType> CARROT_DECORATION = ServerServiceLoader.REGISTRY.register(
		ModRegistries.SNOWMAN_DECORATION_TYPE,
		AGoodSnowman.id("carrot"),
		() -> new SimpleSnowmanDecorationType(
			predicateOf(Items.CARROT),
			AGoodSnowman.id("snowman_decoration/carrot"),
			DecorationPlacement::facingPlayer));

	public static final Supplier<SimpleSnowmanDecorationType> GOLDEN_CARROT_DECORATION = ServerServiceLoader.REGISTRY.register(
		ModRegistries.SNOWMAN_DECORATION_TYPE,
		AGoodSnowman.id("golden_carrot"),
		() -> new SimpleSnowmanDecorationType(
			predicateOf(Items.GOLDEN_CARROT),
			AGoodSnowman.id("snowman_decoration/golden_carrot"),
			DecorationPlacement::facingPlayer));

	public static final Supplier<SimpleSnowmanDecorationType> STICK_DECORATION = ServerServiceLoader.REGISTRY.register(
		ModRegistries.SNOWMAN_DECORATION_TYPE,
		AGoodSnowman.id("stick"),
		() -> new SimpleSnowmanDecorationType(
			predicateOf(Items.STICK),
			AGoodSnowman.id("snowman_decoration/stick"),
			DecorationPlacement::facingPlayer));

	public static ItemPredicate predicateOf(Item item) {
		return new ItemPredicate.Builder().of(BuiltInRegistries.ITEM, item).build();
	}

	public static void initialize() {
	}
}
