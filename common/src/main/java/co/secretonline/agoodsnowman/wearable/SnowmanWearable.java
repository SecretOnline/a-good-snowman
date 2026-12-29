package co.secretonline.agoodsnowman.wearable;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.color.item.ItemTintSources;
import net.minecraft.resources.Identifier;

import java.util.List;

public record SnowmanWearable(Identifier modelId, List<ItemTintSource> tints) {

	public static final Codec<SnowmanWearable> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			Identifier.CODEC.fieldOf("modelId").forGetter(SnowmanWearable::modelId),
			ItemTintSources.CODEC.listOf().fieldOf("tints").forGetter(SnowmanWearable::tints))
		.apply(instance, SnowmanWearable::new));
}
