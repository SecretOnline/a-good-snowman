package co.secretonline.agoodsnowman.tag;

import co.secretonline.agoodsnowman.AGoodSnowman;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

public class ModItemTags {
	public static final TagKey<Item> SNOWMAN_WEARS_ON_HEAD = create(AGoodSnowman.id("snowman_wears_on_head"));
	public static final TagKey<Item> SNOWMAN_WEARS_ON_UPPER_BODY = create(AGoodSnowman.id("snowman_wears_on_upper_body"));
	public static final TagKey<Item> SNOWMAN_WEARS_ON_LOWER_BODY = create(AGoodSnowman.id("snowman_wears_on_lower_body"));

	public static TagKey<Item> create(final Identifier id) {
		return TagKey.create(Registries.ITEM, id);
	}
}
