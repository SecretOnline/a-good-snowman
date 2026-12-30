package co.secretonline.agoodsnowman.item.component;

import co.secretonline.agoodsnowman.decoration.core.DecorationPlacement;
import co.secretonline.agoodsnowman.helper.SnowballSize;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.item.ItemStack;

import java.util.EnumMap;
import java.util.List;

public record SnowmanContentsComponent(EnumMap<SnowballSize, Double> rotations, EnumMap<SnowballSize, ItemStack> items, List<DecorationPlacement> decorations) {

	public static Codec<SnowmanContentsComponent> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			SnowballSize.ENUM_MAP_CODEC_GENERATOR.of(Codec.DOUBLE).fieldOf("rotations").forGetter(SnowmanContentsComponent::rotations),
			SnowballSize.ENUM_MAP_CODEC_GENERATOR.of(ItemStack.OPTIONAL_CODEC).fieldOf("items").forGetter(SnowmanContentsComponent::items),
			DecorationPlacement.CODEC.listOf().fieldOf("decorations").forGetter(SnowmanContentsComponent::decorations))
		.apply(instance, SnowmanContentsComponent::new));
}
