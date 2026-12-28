package co.secretonline.agoodsnowman.helper;

import co.secretonline.agoodsnowman.block.BaseSnowball;
import co.secretonline.agoodsnowman.block.entity.SnowmanBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

public class SnowballHelper {
	public static BlockPos getLowerPos(BlockState blockState, BlockPos pos) {
		return blockState.getValue(BaseSnowball.HALF) == DoubleBlockHalf.LOWER ? pos : pos.below();
	}

	public static VoxelShape getSnowballVoxelShape(boolean hasSmall, boolean hasMedium, boolean hasLarge, boolean isLower) {
		VoxelShape shape = Shapes.empty();

		double baseY = isLower ? 0 : -16;

		if (hasLarge) {
			shape = Shapes.or(shape, Block.column(SnowballSize.LARGE.getSize(), baseY, baseY + SnowballSize.LARGE.getSize()));
			baseY += SnowballSize.LARGE.getSize();
		}
		if (hasMedium) {
			shape = Shapes.or(shape, Block.column(SnowballSize.MEDIUM.getSize(), baseY, baseY + SnowballSize.MEDIUM.getSize()));
			baseY += SnowballSize.MEDIUM.getSize();
		}
		if (hasSmall) {
			shape = Shapes.or(shape, Block.column(SnowballSize.SMALL.getSize(), baseY, baseY + SnowballSize.SMALL.getSize()));
			baseY += SnowballSize.SMALL.getSize();
		}

		return shape;
	}

	public static @Nullable SnowmanInteractionHit raycastInteractionHit(@NonNull BlockState state, @NonNull Level level, @NonNull BlockPos pos, @NonNull Player player, @NonNull BlockHitResult hitResult) {
		BlockPos lowerPos = getLowerPos(state, pos);

		if (!(level.getBlockEntity(lowerPos) instanceof SnowmanBlockEntity snowmanBlockEntity)) {
			return null;
		}

		Vec3 lookFrom = player.getEyePosition();
		Vec3 lookDirection = hitResult.getLocation().subtract(lookFrom).normalize();
		Vec3 lookTo = lookFrom.add(lookDirection.scale(player.blockInteractionRange() + 1));

		SnowmanInteractionHit currentHit = null;
		double currentDistance = Double.MAX_VALUE;
		double bottomHeight = 0;

		for (SnowballSize snowballSize : SnowballSize.VALUES_REVERSE) {
			double size = snowballSize.getSize() / 16.0;
			Vec3 bottomCentre = Vec3.atBottomCenterOf(lowerPos).add(0, bottomHeight + (size / 2), 0);
			bottomHeight += size;

			double rotation = snowmanBlockEntity.getRotation(snowballSize);
			// The negative rotation here seems to make everything work.
			Vec3 localFrom = lookFrom.subtract(bottomCentre).yRot((float) Math.toRadians(-rotation));
			Vec3 localTo = lookTo.subtract(bottomCentre).yRot((float) Math.toRadians(-rotation));

			Optional<Vec3> clip = AABB.ofSize(Vec3.ZERO, size, size, size).clip(localFrom, localTo);
			if (clip.isEmpty()) {
				continue;
			}

			Vec3 intersection = clip.get();
			Vec3 intersectionAbs = new Vec3(Math.abs(intersection.x), Math.abs(intersection.y), Math.abs(intersection.z));
			double distance = intersection.distanceTo(localFrom);
			if (distance >= currentDistance) {
				continue;
			}
			currentDistance = distance;

			Direction face;
			if (intersectionAbs.y >= intersectionAbs.x && intersectionAbs.y >= intersectionAbs.z) {
				face = intersection.y > 0 ? Direction.UP : Direction.DOWN;
			} else if (intersectionAbs.x >= intersectionAbs.z) {
				face = intersection.x > 0 ? Direction.EAST : Direction.WEST;
			} else {
				face = intersection.z > 0 ? Direction.SOUTH : Direction.NORTH;
			}

			double localAngle = Math.toDegrees(Math.atan2(intersection.x, intersection.z));

			currentHit = new SnowmanInteractionHit(snowballSize, rotation, face, hitResult.getDirection(), intersection, localAngle, Mth.wrapDegrees(localAngle + rotation));
		}

		return currentHit;
	}
}
