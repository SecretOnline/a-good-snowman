package co.secretonline.agoodsnowman.renderer.blockentity;

import co.secretonline.agoodsnowman.helper.SnowballSize;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

import java.util.EnumMap;

public class SnowmanBlockEntityRenderState extends BlockEntityRenderState {
	DoubleBlockHalf half;
	final EnumMap<SnowballSize, BlockModelRenderState> models = new EnumMap<>(SnowballSize.class);
	final EnumMap<SnowballSize, Double> rotations = new EnumMap<>(SnowballSize.class);
	final EnumMap<SnowballSize, ItemStack> items = new EnumMap<>(SnowballSize.class);

	final HumanoidRenderState armorState = new HumanoidRenderState();

	public SnowmanBlockEntityRenderState() {
		for (SnowballSize snowballSize : SnowballSize.values()) {
			models.put(snowballSize, new BlockModelRenderState());
			rotations.put(snowballSize, 0.0);
			items.put(snowballSize, ItemStack.EMPTY);
		}
	}

	public double getRotation(SnowballSize snowballSize) {
		return rotations.get(snowballSize);
	}
}
