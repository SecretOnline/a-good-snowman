package co.secretonline.agoodsnowman.item;

import co.secretonline.agoodsnowman.AGoodSnowman;
import co.secretonline.agoodsnowman.platform.ServerServiceLoader;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.CommonColors;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.equipment.Equippable;

import java.util.function.Supplier;

public class ModItems {
	public static final Identifier SNOWBALL_MITTEN_ID = AGoodSnowman.id("snowball_mitten");
	public static final ResourceKey<Item> SNOWBALL_MITTEN_KEY = ResourceKey.create(Registries.ITEM, SNOWBALL_MITTEN_ID);
	public static final Supplier<Item> SNOWBALL_MITTEN_ITEM = ServerServiceLoader.REGISTRY.register(
		BuiltInRegistries.ITEM,
		SNOWBALL_MITTEN_ID,
		() -> new SnowballMittenItem(
			new Item.Properties()
				.setId(SNOWBALL_MITTEN_KEY)
				.stacksTo(1)
				.component(DataComponents.DYED_COLOR,
					new DyedItemColor(CommonColors.TEXTURE_TINT_COLORS.red()))));

	public static final Identifier SCARF_ID = AGoodSnowman.id("scarf");
	public static final ResourceKey<Item> SCARF_KEY = ResourceKey.create(Registries.ITEM, SCARF_ID);
	public static final Supplier<Item> SCARF_ITEM = ServerServiceLoader.REGISTRY.register(
		BuiltInRegistries.ITEM,
		SCARF_ID,
		() -> new SnowballMittenItem(
			new Item.Properties()
				.setId(SCARF_KEY)
				.stacksTo(1)
				.component(DataComponents.DYED_COLOR,
					new DyedItemColor(CommonColors.TEXTURE_TINT_COLORS.red()))));

	public static final Identifier STOVEPIPE_HAT_ID = AGoodSnowman.id("stovepipe_hat");
	public static final ResourceKey<Item> STOVEPIPE_HAT_KEY = ResourceKey.create(Registries.ITEM, STOVEPIPE_HAT_ID);
	public static final Supplier<Item> STOVEPIPE_HAT_ITEM = ServerServiceLoader.REGISTRY.register(
		BuiltInRegistries.ITEM,
		STOVEPIPE_HAT_ID,
		() -> new SnowballMittenItem(
			new Item.Properties()
				.setId(STOVEPIPE_HAT_KEY)
				.stacksTo(1)
				.component(DataComponents.EQUIPPABLE, Equippable.builder(EquipmentSlot.HEAD).build())
				.component(DataComponents.DYED_COLOR,
					new DyedItemColor(CommonColors.TEXTURE_TINT_COLORS.red()))));

	public static void initialize() {
	}
}
