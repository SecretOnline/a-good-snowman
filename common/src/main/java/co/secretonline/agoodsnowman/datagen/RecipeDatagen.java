package co.secretonline.agoodsnowman.datagen;

import co.secretonline.agoodsnowman.AGoodSnowman;
import co.secretonline.agoodsnowman.item.ModItems;
import co.secretonline.agoodsnowman.mixin.ShapedRecipeBuilderInvoker;
import net.minecraft.advancements.Advancement;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.CommonColors;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.block.ColorCollection;
import org.jspecify.annotations.NonNull;

public class RecipeDatagen extends RecipeProvider {
	public RecipeDatagen(@NonNull BootstrapContext<Recipe<?>> recipes, @NonNull BootstrapContext<Advancement> advancements) {
		super(recipes, advancements);
	}

	@Override
	public void buildRecipes() {
		ColorCollection.VALUES.forEach(color -> {
			Item carpetItem = Items.CARPET.pick(color);


			ResourceKey<Recipe<?>> mittenRecipeKey = ResourceKey.create(
				Registries.RECIPE,
				ModItems.SNOWBALL_MITTEN_ID.withPath((path) -> path + "_" + color.getSerializedName()));
			ItemStackTemplate mittenStack = new ItemStackTemplate(
				BuiltInRegistries.ITEM.wrapAsHolder(ModItems.SNOWBALL_MITTEN_ITEM.get()),
				1,
				DataComponentPatch.builder()
					.set(DataComponents.DYED_COLOR, new DyedItemColor(CommonColors.TEXTURE_TINT_COLORS.pick(color)))
					.build());
			shaped(RecipeCategory.TOOLS, mittenStack)
				.define('c', carpetItem)
				.pattern("c c")
				.pattern(" c ")
				.group(AGoodSnowman.MOD_ID + "_mitten")
				.unlockedBy(getHasName(carpetItem), has(carpetItem))
				.save(output, mittenRecipeKey);

			ResourceKey<Recipe<?>> scarfRecipeKey = ResourceKey.create(
				Registries.RECIPE,
				ModItems.SCARF_ID.withPath((path) -> path + "_" + color.getSerializedName()));
			ItemStackTemplate scarfStack = new ItemStackTemplate(
				BuiltInRegistries.ITEM.wrapAsHolder(ModItems.SCARF_ITEM.get()),
				1,
				DataComponentPatch.builder()
					.set(DataComponents.DYED_COLOR, new DyedItemColor(CommonColors.TEXTURE_TINT_COLORS.pick(color)))
					.build());
			shaped(RecipeCategory.COMBAT, scarfStack)
				.define('c', carpetItem)
				.pattern("c")
				.pattern("c")
				.pattern("c")
				.group(AGoodSnowman.MOD_ID + "_scarf")
				.unlockedBy(getHasName(carpetItem), has(carpetItem))
				.save(output, scarfRecipeKey);

			Item blackCarpet = Items.CARPET.black();
			ResourceKey<Recipe<?>> stovepipeHatRecipeKey = ResourceKey.create(
				Registries.RECIPE,
				ModItems.STOVEPIPE_HAT_ID.withPath((path) -> path + "_" + color.getSerializedName()));
			ItemStackTemplate stovepipeHatStack = new ItemStackTemplate(
				BuiltInRegistries.ITEM.wrapAsHolder(ModItems.STOVEPIPE_HAT_ITEM.get()),
				1,
				DataComponentPatch.builder()
					.set(DataComponents.DYED_COLOR, new DyedItemColor(CommonColors.TEXTURE_TINT_COLORS.pick(color)))
					.build());
			shaped(RecipeCategory.COMBAT, stovepipeHatStack)
				.define('b', blackCarpet)
				.define('c', carpetItem)
				.pattern("bbb")
				.pattern("c c")
				.group(AGoodSnowman.MOD_ID + "_stovepipe_hat")
				.unlockedBy(getHasName(blackCarpet), has(blackCarpet))
				.unlockedBy(getHasName(carpetItem), has(carpetItem))
				.save(output, stovepipeHatRecipeKey);
		});

		dyedItem(ModItems.SNOWBALL_MITTEN_ITEM.get(), AGoodSnowman.MOD_ID + "snowball_mitten_dyed");
		dyedItem(ModItems.SCARF_ITEM.get(), AGoodSnowman.MOD_ID + "scarf_dyed");
		dyedItem(ModItems.STOVEPIPE_HAT_ITEM.get(), AGoodSnowman.MOD_ID + "stovepipe_hat_dyed");
	}


	protected ShapedRecipeBuilder shaped(RecipeCategory category, ItemStackTemplate result) {
		return ShapedRecipeBuilderInvoker.construct(output.lookup(Registries.ITEM), category, result);
	}
}
