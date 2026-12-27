package co.secretonline.agoodsnowman.block.entity;

import co.secretonline.agoodsnowman.helper.SnowballSize;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderGetter;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.NonNull;

import java.util.EnumMap;

public class SnowmanBlockEntity extends BlockEntity {
	final EnumMap<SnowballSize, Double> rotations = new EnumMap<>(SnowballSize.class);

	public SnowmanBlockEntity(BlockPos worldPosition, BlockState blockState) {
		super(ModBlockEntities.SNOWMAN_BLOCK_ENTITY.get(), worldPosition, blockState);

		for (SnowballSize snowballSize : SnowballSize.values()) {
			rotations.put(snowballSize, 0.0);
		}
	}

	public double getRotation(SnowballSize size) {
		return rotations.get(size);
	}

	public void setRotation(SnowballSize size, double rotation) {
		rotations.put(size, rotation);
		this.markUpdated();
	}

	@Override
	protected void saveAdditional(@NonNull ValueOutput writeView) {
		super.saveAdditional(writeView);

		writeView.storeNullable("small_rotation", Codec.DOUBLE, getRotation(SnowballSize.SMALL));
		writeView.storeNullable("medium_rotation", Codec.DOUBLE, getRotation(SnowballSize.MEDIUM));
		writeView.storeNullable("large_rotation", Codec.DOUBLE, getRotation(SnowballSize.LARGE));
	}

	@Override
	protected void loadAdditional(@NonNull ValueInput readView) {
		super.loadAdditional(readView);

		rotations.put(SnowballSize.SMALL, readView.read("small_rotation", Codec.DOUBLE).orElse(0.0));
		rotations.put(SnowballSize.MEDIUM, readView.read("medium_rotation", Codec.DOUBLE).orElse(0.0));
		rotations.put(SnowballSize.LARGE, readView.read("large_rotation", Codec.DOUBLE).orElse(0.0));
	}

	@Override
	public @NonNull CompoundTag getUpdateTag(HolderGetter.@NonNull Provider registries) {
		return saveWithoutMetadata(registries);
	}

	@Override
	public Packet<ClientGamePacketListener> getUpdatePacket() {
		return ClientboundBlockEntityDataPacket.create(this);
	}

	@Override
	public void removeComponentsFromTag(ValueOutput valueOutput) {
		valueOutput.discard("small_rotation");
		valueOutput.discard("medium_rotation");
		valueOutput.discard("large_rotation");
	}

	private void markUpdated() {
		this.setChanged();
		Level level = this.getLevel();
		if (level != null) {
			level.sendBlockUpdated(this.getBlockPos(), this.getBlockState(), this.getBlockState(), 3);
		}
	}
}
