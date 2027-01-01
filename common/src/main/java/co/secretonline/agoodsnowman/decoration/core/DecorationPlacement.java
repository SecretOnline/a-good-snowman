package co.secretonline.agoodsnowman.decoration.core;

import co.secretonline.agoodsnowman.helper.SnowballSize;
import co.secretonline.agoodsnowman.helper.SnowmanInteractionHit;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public record DecorationPlacement(SnowballSize snowball, Direction face, Vec3 position, Vec3 rotation, SnowmanDecoration decoration) {

	@FunctionalInterface
	public interface RotationGetter {
		Vec3 get(SnowmanInteractionHit hit);
	}

	public static DecorationPlacement from(SnowmanInteractionHit hit, SnowmanDecoration decoration) {
		return from(hit, decoration, DecorationPlacement::facingPlayer);
	}
	public static DecorationPlacement from(SnowmanInteractionHit hit, SnowmanDecoration decoration, RotationGetter rotationGetter) {
		return new DecorationPlacement(
			hit.ball(), hit.localFace(), hit.localPos(),
			rotationGetter.get(hit), decoration);
	}

	public static Vec3 facingPlayer(SnowmanInteractionHit hit) {
		Vec3 toPlayer = hit.localDirection().reverse();
		Vector3f inFaceFrame = hit.localFace().getRotation().conjugate()
			.transform(new Vector3f((float) toPlayer.x, (float) toPlayer.y, (float) toPlayer.z));

		Vector3f euler = new Quaternionf()
			.rotationTo(0, 1, 0, inFaceFrame.x, inFaceFrame.y, inFaceFrame.z)
			.getEulerAnglesYXZ(new Vector3f());

		return new Vec3(Math.toDegrees(euler.x), Math.toDegrees(euler.y), Math.toDegrees(euler.z));
	}

	public static Vec3 facingOut(SnowmanInteractionHit hit) {
		return Vec3.ZERO;
	}

	public DecorationPlacement copy() {
		return new DecorationPlacement(snowball, face, position, rotation, decoration.copy());
	}

	public static final Codec<DecorationPlacement> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			SnowballSize.CODEC.fieldOf("snowball").forGetter(DecorationPlacement::snowball),
			Direction.CODEC.fieldOf("face").forGetter(DecorationPlacement::face),
			Vec3.CODEC.fieldOf("position").forGetter(DecorationPlacement::position),
			Vec3.CODEC.fieldOf("rotation").forGetter(DecorationPlacement::rotation),
			SnowmanDecoration.CODEC.fieldOf("decoration").forGetter(DecorationPlacement::decoration))
		.apply(instance, DecorationPlacement::new));
}
