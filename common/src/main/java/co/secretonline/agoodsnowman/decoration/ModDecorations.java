package co.secretonline.agoodsnowman.decoration;

import co.secretonline.agoodsnowman.AGoodSnowman;
import co.secretonline.agoodsnowman.decoration.core.DecorationType;
import co.secretonline.agoodsnowman.platform.ServerServiceLoader;
import co.secretonline.agoodsnowman.registries.ModRegistries;
import net.minecraft.advancements.predicates.ItemPredicate;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import java.util.function.Supplier;

public class ModDecorations {
	public static final Supplier<DecorationType<SimpleDecorationType.SimpleDecoration>> COAL_DECORATION = ServerServiceLoader.REGISTRY.register(
		ModRegistries.DECORATION_TYPE,
		AGoodSnowman.id("coal"),
		()-> new SimpleDecorationType(predicateOf(Items.COAL),  AGoodSnowman.id("decoration/coal_bit")));

	public static final Supplier<DecorationType<SimpleDecorationType.SimpleDecoration>> CHARCOAL_DECORATION = ServerServiceLoader.REGISTRY.register(
		ModRegistries.DECORATION_TYPE,
		AGoodSnowman.id("charcoal"),
		()-> new SimpleDecorationType(predicateOf(Items.CHARCOAL),  AGoodSnowman.id("decoration/charcoal_bit")));

	public static final Supplier<DecorationType<SimpleDecorationType.SimpleDecoration>> CARROT_DECORATION = ServerServiceLoader.REGISTRY.register(
		ModRegistries.DECORATION_TYPE,
		AGoodSnowman.id("carrot"),
		()-> new SimpleDecorationType(predicateOf(Items.CARROT),  AGoodSnowman.id("decoration/carrot")));

	public static final Supplier<DecorationType<SimpleDecorationType.SimpleDecoration>> GOLDEN_CARROT_DECORATION = ServerServiceLoader.REGISTRY.register(
		ModRegistries.DECORATION_TYPE,
		AGoodSnowman.id("golden_carrot"),
		()-> new SimpleDecorationType(predicateOf(Items.GOLDEN_CARROT),  AGoodSnowman.id("decoration/golden_carrot")));

	public static ItemPredicate predicateOf(Item item) {
		return new ItemPredicate.Builder().of(BuiltInRegistries.ITEM, item).build();
	}

	public static void initialize() {
	}
}
