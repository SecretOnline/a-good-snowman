package co.secretonline.agoodsnowman.decoration.core;

import co.secretonline.agoodsnowman.registries.ModRegistries;
import com.mojang.serialization.Codec;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

public interface SnowmanDecoration {
	ItemStack getDrop();

	Identifier getModelIdentifier();

	SnowmanDecoration copy();

	SnowmanDecorationType<? extends SnowmanDecoration> getDecorationType();

	Codec<SnowmanDecoration> CODEC = ModRegistries.SNOWMAN_DECORATION_TYPE.byNameCodec()
		.dispatch("type", SnowmanDecoration::getDecorationType, SnowmanDecorationType::getMapCodec);
}
