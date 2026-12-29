package co.secretonline.agoodsnowman.decoration.core;

import co.secretonline.agoodsnowman.registries.ModRegistries;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

public interface Decoration {
	ItemStack getDrop();

	Identifier getModelIdentifier();

	DecorationType<? extends Decoration> getDecorationType();

	Codec<Decoration> CODEC = ModRegistries.DECORATION_TYPE.byNameCodec()
		.dispatch("type", Decoration::getDecorationType, DecorationType::getMapCodec);
}
