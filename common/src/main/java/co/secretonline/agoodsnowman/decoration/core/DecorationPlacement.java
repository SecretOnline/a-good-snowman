package co.secretonline.agoodsnowman.decoration.core;

import co.secretonline.agoodsnowman.helper.SnowballSize;
import net.minecraft.world.phys.Vec3;

public record DecorationPlacement<T extends Decoration>(SnowballSize snowball, Vec3 position, Vec3 rotation, T decoration) {
}
