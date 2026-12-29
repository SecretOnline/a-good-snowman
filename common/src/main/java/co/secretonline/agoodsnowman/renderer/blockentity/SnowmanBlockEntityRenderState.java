package co.secretonline.agoodsnowman.renderer.blockentity;

import co.secretonline.agoodsnowman.decoration.core.DecorationPlacement;
import co.secretonline.agoodsnowman.helper.SnowballSize;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.SkullBlock;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import org.jspecify.annotations.Nullable;

import java.util.EnumMap;
import java.util.List;

public class SnowmanBlockEntityRenderState extends BlockEntityRenderState {
	DoubleBlockHalf half;

	final EnumMap<SnowballSize, BlockModelRenderState> models = new EnumMap<>(SnowballSize.class);
	final EnumMap<SnowballSize, Double> rotations = new EnumMap<>(SnowballSize.class);
	final EnumMap<SnowballSize, ItemStack> items = new EnumMap<>(SnowballSize.class);
	final EnumMap<SnowballSize, List<DecorationPlacement>> decorations = new EnumMap<>(SnowballSize.class);

	// Head-only
	SkullBlock.@Nullable Type skullType;
	@Nullable RenderType skullRenderType;

	final HumanoidRenderState humanoidRenderState = new HumanoidRenderState();
	final ItemStackRenderState itemStackRenderState = new ItemStackRenderState();

	public SnowmanBlockEntityRenderState() {
		for (SnowballSize snowballSize : SnowballSize.values()) {
			models.put(snowballSize, new BlockModelRenderState());
			rotations.put(snowballSize, 0.0);
			items.put(snowballSize, ItemStack.EMPTY);
			decorations.put(snowballSize, List.of());
		}
	}

	public double getRotation(SnowballSize snowballSize) {
		return rotations.get(snowballSize);
	}
}
