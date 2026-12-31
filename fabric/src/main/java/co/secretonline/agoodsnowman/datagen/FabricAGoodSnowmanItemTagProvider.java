package co.secretonline.agoodsnowman.datagen;

import co.secretonline.agoodsnowman.item.ModItems;
import co.secretonline.agoodsnowman.tag.ModItemTags;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Items;
import org.jspecify.annotations.NonNull;

import java.util.concurrent.CompletableFuture;

public class FabricAGoodSnowmanItemTagProvider extends FabricTagsProvider.ItemTagsProvider {
	public FabricAGoodSnowmanItemTagProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
		super(output, registriesFuture);
	}

	@Override
	protected void addTags(HolderLookup.@NonNull Provider wrapperLookup) {
		tag(ModItemTags.SNOWMAN_WEARS_ON_HEAD).forceAddTag(ItemTags.HEAD_ARMOR);
		tag(ModItemTags.SNOWMAN_WEARS_ON_HEAD).forceAddTag(ItemTags.SKULLS);
		tag(ModItemTags.SNOWMAN_WEARS_ON_HEAD).add(BuiltInRegistries.ITEM.getResourceKey(Items.CARVED_PUMPKIN).get());
		tag(ModItemTags.SNOWMAN_WEARS_ON_HEAD).add(ModItems.STOVEPIPE_HAT_KEY);

		tag(ModItemTags.SNOWMAN_WEARS_ON_UPPER_BODY).add(ModItems.SCARF_KEY);
	}
}
