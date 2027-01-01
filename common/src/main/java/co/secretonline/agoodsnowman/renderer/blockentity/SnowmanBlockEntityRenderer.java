package co.secretonline.agoodsnowman.renderer.blockentity;

import co.secretonline.agoodsnowman.AGoodSnowmanClientState;
import co.secretonline.agoodsnowman.block.BaseSnowball;
import co.secretonline.agoodsnowman.block.ModBlocks;
import co.secretonline.agoodsnowman.block.SnowmanBlock;
import co.secretonline.agoodsnowman.block.entity.SnowmanBlockEntity;
import co.secretonline.agoodsnowman.decoration.core.DecorationPlacement;
import co.secretonline.agoodsnowman.helper.SnowballSize;
import co.secretonline.agoodsnowman.mixin.EntityRenderDispatcherAccessor;
import co.secretonline.agoodsnowman.platform.ClientServiceLoader;
import co.secretonline.agoodsnowman.wearable.SnowmanWearable;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.object.skull.SkullModelBase;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.PlayerSkinRenderCache;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.BlockModelResolver;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.block.model.BlockDisplayContext;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.SkullBlockRenderer;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.client.renderer.entity.layers.EquipmentLayerRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.level.block.AbstractSkullBlock;
import net.minecraft.world.level.block.SkullBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;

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
	private final ItemModelResolver itemModelResolver;
	private final PlayerSkinRenderCache playerSkinRenderCache;
	private final HumanoidModel<HumanoidRenderState> humanoidModel;
	private final EquipmentLayerRenderer equipmentLayerRenderer;
	private final Function<SkullBlock.Type, @Nullable SkullModelBase> getSkullModel;

	public SnowmanBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
		this.blockModelResolver = context.blockModelResolver();
		this.itemModelResolver = context.itemModelResolver();
		this.playerSkinRenderCache = context.playerSkinRenderCache();
		this.humanoidModel = new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER_ARMOR.head()));
		this.equipmentLayerRenderer = new EquipmentLayerRenderer(
			((EntityRenderDispatcherAccessor) context.entityRenderer()).agoodsnowman$getEquipmentAssets(),
			Minecraft.getInstance().getPalettedTextureManager());
		EntityModelSet modelSet = context.entityModelSet();
		this.getSkullModel = Util.memoize(type -> Objects.requireNonNull(SkullBlockRenderer.createModel(modelSet, type)));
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
			state.items.put(size, blockEntity.getItem(size));
			state.decorations.put(size, blockEntity.getDecorationsForSnowball(size));

			ItemStack stack = blockEntity.getItem(size);
			SnowmanWearable snowmanWearable = stack.isEmpty()
				? null
				: AGoodSnowmanClientState.SNOWMAN_WEARABLE_MANAGER.getWearableForItem(stack.getItem());

			if (snowmanWearable != null) {
				state.wearableModels.put(size, Optional.ofNullable(snowmanWearable.modelId()));

				int[] tints = snowmanWearable.tints().stream()
					.map(itemTintSource -> itemTintSource.calculate(stack, (ClientLevel) blockEntity.getLevel(), null))
					.mapToInt(Integer::intValue)
					.toArray();
				state.wearableTints.put(size, tints);
			}

		}

		// Special handling for head items. Why are there multiple ways of handling head rendering?
		state.skullType = null;
		state.skullRenderType = null;
		state.itemStackRenderState.clear();

		ItemStack headItemStack = state.items.get(SnowballSize.SMALL);
		if (headItemStack.getItem() instanceof BlockItem blockItem && blockItem.getBlock() instanceof AbstractSkullBlock skull) {
			state.skullType = skull.getType();
			ResolvableProfile profile = headItemStack.get(DataComponents.PROFILE);
			state.skullRenderType = state.skullType == SkullBlock.Types.PLAYER && profile != null
				? playerSkinRenderCache.getOrDefault(profile).renderType()
				: SkullBlockRenderer.getSkullRenderType(state.skullType, null);
		} else if (!HumanoidArmorLayer.shouldRender(headItemStack, EquipmentSlot.HEAD)) {
			itemModelResolver.updateForTopItem(state.itemStackRenderState, headItemStack, ItemDisplayContext.HEAD, blockEntity.getLevel(), null, 0);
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

			// Draw snowball
			blockEntityRenderState.models.get(snowballSize)
					.submit(poseStack, submitNodeCollector, blockEntityRenderState.lightCoords, OverlayTexture.NO_OVERLAY, 0);

			// Render equipped items
			if (snowballSize == SnowballSize.SMALL) {
				submitHeadItem(blockEntityRenderState, poseStack, submitNodeCollector);
			} else {
				submitWearable(snowballSize, blockEntityRenderState, poseStack, submitNodeCollector);
			}

			// Render decorations.
			for (DecorationPlacement decorationPlacement : blockEntityRenderState.decorations.get(snowballSize)) {
				submitDecorationPlacement(decorationPlacement, blockEntityRenderState, poseStack, submitNodeCollector);
			}

			poseStack.popPose();
		}

		poseStack.popPose();
	}

	private void submitHeadItem(@NonNull SnowmanBlockEntityRenderState blockEntityRenderState, @NonNull PoseStack poseStack,
															@NonNull SubmitNodeCollector submitNodeCollector) {
		poseStack.pushPose();
		poseStack.translate(0.5, 0, 0.5);
		poseStack.scale(-1, -1, 1);

		ItemStack item = blockEntityRenderState.items.get(SnowballSize.SMALL);
		Equippable equippableComponent = item.get(DataComponents.EQUIPPABLE);

		// LivingEntityRenderer renders skull items before equippable ones.
		if (blockEntityRenderState.skullType != null && blockEntityRenderState.skullRenderType != null) {
			SkullModelBase model = getSkullModel.apply(blockEntityRenderState.skullType);
			if (model != null) {
				poseStack.scale(CustomHeadLayer.SKULL_SCALE, CustomHeadLayer.SKULL_SCALE, CustomHeadLayer.SKULL_SCALE);
				SkullBlockRenderer.submitSkull(0, poseStack, submitNodeCollector,
					blockEntityRenderState.lightCoords, model, blockEntityRenderState.skullRenderType,
					0, null);
			}
		} else if (!item.isEmpty() && equippableComponent != null && equippableComponent.slot() == EquipmentSlot.HEAD && equippableComponent.assetId().isPresent()) {
			equipmentLayerRenderer.renderLayers(
				EquipmentClientInfo.LayerType.HUMANOID,
				equippableComponent.assetId().get(),
				humanoidModel, blockEntityRenderState.humanoidRenderState, item,
				poseStack, submitNodeCollector, blockEntityRenderState.lightCoords, 0);
		} else if (!blockEntityRenderState.itemStackRenderState.isEmpty()) {
			// Fallback for items that aren't specifically equippable or skulls (carved pumpkin by default)
			CustomHeadLayer.translateToHead(poseStack, CustomHeadLayer.Transforms.DEFAULT);
			blockEntityRenderState.itemStackRenderState.submit(poseStack, submitNodeCollector, blockEntityRenderState.lightCoords, OverlayTexture.NO_OVERLAY, 0);
		}

		poseStack.popPose();
	}

	private void submitDecorationPlacement(@NonNull DecorationPlacement decorationPlacement, @NonNull SnowmanBlockEntityRenderState blockEntityRenderState,
																				 @NonNull PoseStack poseStack, @NonNull SubmitNodeCollector submitNodeCollector) {
		Minecraft minecraft = Minecraft.getInstance();
		BlockStateModel model = ClientServiceLoader.MODEL_HELPER.getModel(minecraft, decorationPlacement.decoration().getModelIdentifier());
		if (model == null) {
			return;
		}

		List<BlockStateModelPart> parts = new ArrayList<>();
		model.collectParts(AGoodSnowmanClientState.RANDOM, parts);

		poseStack.pushPose();
		poseStack.translate(0.5, (double)decorationPlacement.snowball().getSize() / (2 * 16), 0.5);
		poseStack.translate(decorationPlacement.position());
		poseStack.rotate(decorationPlacement.face().getRotation());

		Vec3 rotation = decorationPlacement.rotation();
		poseStack.rotateDegrees(Axis.YP, (float) rotation.y);
		poseStack.rotateDegrees(Axis.XP, (float) rotation.x);
		poseStack.rotateDegrees(Axis.ZP, (float) rotation.z);

		poseStack.translate(-0.5, 0, -0.5);

		submitNodeCollector.submitBlockModel(poseStack, RenderTypes.cutoutMovingBlock(), parts,
			BlockModelRenderState.EMPTY_TINTS, blockEntityRenderState.lightCoords, 0, 0);

		poseStack.popPose();
	}

	private void submitWearable(@NonNull SnowballSize snowballSize, @NonNull SnowmanBlockEntityRenderState blockEntityRenderState,
																				 @NonNull PoseStack poseStack, @NonNull SubmitNodeCollector submitNodeCollector) {
		Optional<Identifier> modelIdOptional = blockEntityRenderState.wearableModels.get(snowballSize);
		if (modelIdOptional.isEmpty()) {
			return;
		}

		Minecraft minecraft = Minecraft.getInstance();
		BlockStateModel model = ClientServiceLoader.MODEL_HELPER.getModel(minecraft, modelIdOptional.get());
		if (model == null) {
			return;
		}

		List<BlockStateModelPart> parts = new ArrayList<>();
		model.collectParts(AGoodSnowmanClientState.RANDOM, parts);

		poseStack.pushPose();

		submitNodeCollector.submitBlockModel(poseStack, RenderTypes.cutoutMovingBlock(), parts,
			blockEntityRenderState.wearableTints.get(snowballSize), blockEntityRenderState.lightCoords, 0, 0);

		poseStack.popPose();
	}

	@Override
	public int getViewDistance() {
		return 64;
	}
}
