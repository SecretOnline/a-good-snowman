package co.secretonline.agoodsnowman.helper;

import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;

public record SnowmanInteractionHit(SnowballSize ball, double rotation, Direction localFace, Direction worldFace,
																		Vec3 localPos, double localAngle, double worldAngle) {
}
