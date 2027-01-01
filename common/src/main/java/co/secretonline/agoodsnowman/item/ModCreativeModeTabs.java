package co.secretonline.agoodsnowman.item;

import co.secretonline.agoodsnowman.AGoodSnowman;
import co.secretonline.agoodsnowman.block.ModBlocks;
import co.secretonline.agoodsnowman.helper.SnowballSize;
import co.secretonline.agoodsnowman.item.component.ModComponents;
import co.secretonline.agoodsnowman.item.component.SnowballsComponent;
import co.secretonline.agoodsnowman.platform.ServerServiceLoader;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.CommonColors;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.level.block.ColorCollection;

import java.util.function.Consumer;
import java.util.function.Supplier;

public class ModCreativeModeTabs {
	private static final Identifier A_GOOD_SNOWMAN_TAB_ID = AGoodSnowman.id(AGoodSnowman.MOD_ID);
	public static final ResourceKey<CreativeModeTab> A_GOOD_SNOWMAN_TAB_KEY = ResourceKey
		.create(BuiltInRegistries.CREATIVE_MODE_TAB.key(), A_GOOD_SNOWMAN_TAB_ID);

	public static final Supplier<CreativeModeTab> A_GOOD_SNOWMAN_TAB = ServerServiceLoader.REGISTRY.register(
		BuiltInRegistries.CREATIVE_MODE_TAB,
		A_GOOD_SNOWMAN_TAB_ID,
		() -> CreativeModeTab
			.builder(CreativeModeTab.Row.TOP, 0)
			.title(Component.translatable("itemGroup." + AGoodSnowman.MOD_ID))
			.icon(ModCreativeModeTabs::getTabIcon)
			.build());

	public static ItemStack getTabIcon() {
		return new ItemStack(ModBlocks.SNOWMAN_BLOCK.get());
	}

	public static void addItems(Consumer<ItemStack> consumer) {
		consumer.accept(new ItemStack(ModBlocks.PARTIAL_SNOW_LAYER_ITEM.get()));

		for (SnowballSize snowballSize : SnowballSize.values()) {
			ItemStack item = new ItemStack(ModBlocks.SNOWBALL_ITEM.get());
			item.applyComponents(DataComponentPatch.builder()
				.set(ModComponents.SNOWBALLS.get(), SnowballsComponent.ofSize(snowballSize)).build());
			consumer.accept(item);
		}

		consumer.accept(new ItemStack(ModBlocks.SNOWMAN_ITEM.get()));

		ColorCollection.VALUES.forEach(color -> {
			ItemStack item = new ItemStack(ModItems.SNOWBALL_MITTEN_ITEM.get());
			item.applyComponents(DataComponentPatch.builder()
				.set(DataComponents.DYED_COLOR, new DyedItemColor(CommonColors.TEXTURE_TINT_COLORS.pick(color))).build());
			consumer.accept(item);
		});
		ColorCollection.VALUES.forEach(color -> {
			ItemStack item = new ItemStack(ModItems.STOVEPIPE_HAT_ITEM.get());
			item.applyComponents(DataComponentPatch.builder()
				.set(DataComponents.DYED_COLOR, new DyedItemColor(CommonColors.TEXTURE_TINT_COLORS.pick(color))).build());
			consumer.accept(item);
		});
		ColorCollection.VALUES.forEach(color -> {
			ItemStack item = new ItemStack(ModItems.SCARF_ITEM.get());
			item.applyComponents(DataComponentPatch.builder()
				.set(DataComponents.DYED_COLOR, new DyedItemColor(CommonColors.TEXTURE_TINT_COLORS.pick(color))).build());
			consumer.accept(item);
		});
	}

	public static void initialize() {
	}
}
