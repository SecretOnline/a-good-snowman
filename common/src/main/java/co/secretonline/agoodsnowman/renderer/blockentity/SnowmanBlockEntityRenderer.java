package co.secretonline.agoodsnowman.renderer.blockentity;

import co.secretonline.agoodsnowman.block.BaseSnowball;
import co.secretonline.agoodsnowman.block.ModBlocks;
import co.secretonline.agoodsnowman.block.SnowmanBlock;
import co.secretonline.agoodsnowman.block.entity.SnowmanBlockEntity;
import co.secretonline.agoodsnowman.helper.SnowballSize;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelResolver;
import net.minecraft.client.renderer.block.model.BlockDisplayContext;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.EnumMap;

public class SnowmanBlockEntityRenderer
	implements BlockEntityRenderer<SnowmanBlockEntity, SnowmanBlockEntityRenderState> {

	private static final BlockDisplayContext BLOCK_DISPLAY_CONTEXT = BlockDisplayContext.create();
	private static final EnumMap<SnowballSize, BlockState> SINGLE_BALL_BLOCK_STATES = generateSingleBallBlockStates();

	private static EnumMap<SnowballSize, BlockState> generateSingleBallBlockStates() {
		EnumMap<SnowballSize, BlockState> map = new EnumMap<>(SnowballSize.class);

		BlockState defaultState = ModBlocks.SNOWBALL_BLOCK.get().defaultBlockState()
			.setValue(BaseSnowball.HALF, DoubleBlockHalf.LOWER)
			.setValue(BaseSnowball.SNOWY, false)
			.setValue(BaseSnowball.SNOWBALL_SMALL, false)
			.setValue(BaseSnowball.SNOWBALL_MEDIUM, false)
			.setValue(BaseSnowball.SNOWBALL_LARGE, false);

		for (SnowballSize snowballSize : SnowballSize.values()) {
			map.put(snowballSize, defaultState.setValue(snowballSize.getProperty(), true));
		}

		return map;
	}

	private final BlockModelResolver blockModelResolver;

	public SnowmanBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
		this.blockModelResolver = context.blockModelResolver();
	}

	@Override
	public @NonNull SnowmanBlockEntityRenderState createRenderState() {
		return new SnowmanBlockEntityRenderState();
	}

	@Override
	public void extractRenderState(@NonNull SnowmanBlockEntity blockEntity,
																 @NonNull SnowmanBlockEntityRenderState state, float tickProgress, @NonNull Vec3 cameraPos,
																 @Nullable CrumblingOverlay crumblingOverlay) {
		BlockEntityRenderer.super.extractRenderState(blockEntity, state, tickProgress, cameraPos, crumblingOverlay);

		BlockState blockState = blockEntity.getBlockState();
		state.half = blockState.getValue(SnowmanBlock.HALF);

		for (SnowballSize size : SnowballSize.values()) {
			blockModelResolver.update(state.models.get(size), SINGLE_BALL_BLOCK_STATES.get(size), BLOCK_DISPLAY_CONTEXT);
			state.rotations.put(size, blockEntity.getRotation(size));
		}
	}

	@Override
	public void submit(@NonNull SnowmanBlockEntityRenderState blockEntityRenderState, @NonNull PoseStack poseStack,
										 @NonNull SubmitNodeCollector submitNodeCollector, @NonNull CameraRenderState cameraRenderState) {
		if (blockEntityRenderState.half == DoubleBlockHalf.UPPER) {
			// Rendering is only done by the lower half.
			return;
		}

		double height = 0;

		poseStack.pushPose();

		for (SnowballSize snowballSize : SnowballSize.VALUES_REVERSE) {
			poseStack.pushPose();
			poseStack.translate(0.5, height, 0.5);
			poseStack.rotateDegrees(Axis.YP, (float)blockEntityRenderState.getRotation(snowballSize));
			poseStack.translate(-0.5, 0, -0.5);

			height += snowballSize.getSize() / 16.0;

			// Draw
			blockEntityRenderState.models.get(snowballSize)
					.submit(poseStack, submitNodeCollector, blockEntityRenderState.lightCoords, OverlayTexture.NO_OVERLAY, 0);

			poseStack.popPose();
		}

		poseStack.popPose();
	}

	@Override
	public int getViewDistance() {
		return 64;
	}
}
