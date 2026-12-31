package co.secretonline.agoodsnowman.datagen;

import co.secretonline.agoodsnowman.item.ModItems;
import co.secretonline.agoodsnowman.tag.ModItemTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.common.data.ItemTagsProvider;
import org.jspecify.annotations.NonNull;

import java.util.concurrent.CompletableFuture;

public class NeoForgeAGoodSnowmanItemTagProvider extends ItemTagsProvider {
	public NeoForgeAGoodSnowmanItemTagProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
		super(output, lookupProvider);
	}

	@Override
	protected void addTags(HolderLookup.@NonNull Provider provider) {
		tag(ModItemTags.SNOWMAN_WEARS_ON_HEAD).addTag(ItemTags.HEAD_ARMOR);
		tag(ModItemTags.SNOWMAN_WEARS_ON_HEAD).addTag(ItemTags.SKULLS);
		tag(ModItemTags.SNOWMAN_WEARS_ON_HEAD).add(BuiltInRegistries.ITEM.getResourceKey(Items.CARVED_PUMPKIN).get());
		tag(ModItemTags.SNOWMAN_WEARS_ON_HEAD).add(ModItems.STOVEPIPE_HAT_KEY);

		tag(ModItemTags.SNOWMAN_WEARS_ON_UPPER_BODY).add(ModItems.SCARF_KEY);
	}
}
