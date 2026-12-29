package co.secretonline.agoodsnowman.decoration.core;

import co.secretonline.agoodsnowman.helper.SnowballSize;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.phys.Vec3;

public record DecorationPlacement(SnowballSize snowball, Vec3 position, Vec3 rotation, SnowmanDecoration decoration) {

	public static final Codec<DecorationPlacement> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			SnowballSize.CODEC.fieldOf("snowball").forGetter(DecorationPlacement::snowball),
			Vec3.CODEC.fieldOf("position").forGetter(DecorationPlacement::position),
			Vec3.CODEC.fieldOf("rotation").forGetter(DecorationPlacement::rotation),
			SnowmanDecoration.CODEC.fieldOf("decoration").forGetter(DecorationPlacement::decoration))
		.apply(instance, DecorationPlacement::new));
}
