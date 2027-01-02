package co.secretonline.agoodsnowman.block.entity;

import co.secretonline.agoodsnowman.decoration.core.DecorationPlacement;
import co.secretonline.agoodsnowman.helper.SnowballSize;
import co.secretonline.agoodsnowman.helper.SnowmanInteractionHit;
import co.secretonline.agoodsnowman.item.component.ModComponents;
import co.secretonline.agoodsnowman.item.component.SnowmanContentsComponent;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;

public class SnowmanBlockEntity extends BlockEntity {
	private static final double DEFAULT_ROTATION = 0;
	private static final ItemStack DEFAULT_ITEM_STACK = ItemStack.EMPTY;

	final EnumMap<SnowballSize, Double> snowballRotations = new EnumMap<>(SnowballSize.class);
	final EnumMap<SnowballSize, ItemStack> snowballItems = new EnumMap<>(SnowballSize.class);

	final List<DecorationPlacement> decorations = new ArrayList<>();

	public SnowmanBlockEntity(BlockPos worldPosition, BlockState blockState) {
		super(ModBlockEntities.SNOWMAN_BLOCK_ENTITY.get(), worldPosition, blockState);

		for (SnowballSize snowballSize : SnowballSize.values()) {
			snowballRotations.put(snowballSize, DEFAULT_ROTATION);
			snowballItems.put(snowballSize, DEFAULT_ITEM_STACK);
		}
	}

	public double getRotation(SnowballSize size) {
		return snowballRotations.get(size);
	}

	public void setRotation(SnowballSize size, double rotation) {
		snowballRotations.put(size, rotation);
		this.markUpdated();
	}

	public @NonNull ItemStack getItem(SnowballSize size) {
		return snowballItems.get(size);
	}

	public void setItem(SnowballSize size, @NonNull ItemStack item) {
		snowballItems.put(size, item);
		this.markUpdated();
	}

	public void addDecoration(DecorationPlacement decoration) {
		decorations.add(decoration);
		this.markUpdated();
	}

	public void removeDecoration(DecorationPlacement decoration) {
		decorations.remove(decoration);
		this.markUpdated();
	}

	public @Nullable DecorationPlacement getDecorationForHit(SnowmanInteractionHit hit) {
		double currentDistance = Double.MAX_VALUE;
		DecorationPlacement currentDecoration = null;

		for (DecorationPlacement decoration : this.decorations) {
			if (decoration.snowball() != hit.ball()) {
				continue;
			}

			double distance = hit.localPos().distanceTo(decoration.position());
			if (distance < currentDistance || currentDecoration == null) {
				currentDecoration = decoration;
				currentDistance = distance;
			}
		}

		// Require the hit to be within some threshold.
		return currentDistance <= 0.1 ? currentDecoration : null;
	}

	public List<DecorationPlacement> getDecorationsForSnowball(SnowballSize snowballSize) {
		return this.decorations.stream()
			.filter(decorationPlacement -> decorationPlacement.snowball() == snowballSize)
			.toList();
	}

	@Override
	protected void applyImplicitComponents(final @NonNull DataComponentGetter components) {
		super.applyImplicitComponents(components);

		SnowmanContentsComponent contentsComponent = components.get(ModComponents.SNOWMAN_CONTENTS.get());
		if (contentsComponent != null) {
			this.snowballRotations.putAll(contentsComponent.rotations());
			this.snowballItems.putAll(cloneItems(contentsComponent.items()));
			this.decorations.clear();
			this.decorations.addAll(cloneDecorations(contentsComponent.decorations()));
		}
	}

	@Override
	protected void collectImplicitComponents(final DataComponentMap.@NonNull Builder components) {
		super.collectImplicitComponents(components);

		components.set(
			ModComponents.SNOWMAN_CONTENTS.get(),
			new SnowmanContentsComponent(
				cloneRotations(this.snowballRotations),
				cloneItems(this.snowballItems),
				cloneDecorations(this.decorations)));
	}

	private static EnumMap<SnowballSize, Double> cloneRotations(EnumMap<SnowballSize, Double> original) {
		EnumMap<SnowballSize, Double> newMap = original.clone();
		newMap.putAll(original);
		return newMap;
	}

	private static EnumMap<SnowballSize, ItemStack> cloneItems(EnumMap<SnowballSize, ItemStack> original) {
		EnumMap<SnowballSize, ItemStack> newMap = original.clone();
		original.forEach(((snowballSize, itemStack) -> newMap.put(snowballSize, itemStack.copy())));
		return newMap;
	}

	private static List<DecorationPlacement> cloneDecorations(List<DecorationPlacement> original) {
		return original.stream().map(DecorationPlacement::copy).toList();
	}

	@Override
	protected void saveAdditional(@NonNull ValueOutput writeView) {
		super.saveAdditional(writeView);

		for (SnowballSize snowballSize : SnowballSize.values()) {
			writeView.storeNullable(snowballSize.getSerializedName() + "_rotation", Codec.DOUBLE, getRotation(snowballSize));
			writeView.storeNullable(snowballSize.getSerializedName() + "_item", ItemStack.OPTIONAL_CODEC, getItem(snowballSize));
		}

		writeView.store("decorations", DecorationPlacement.CODEC.listOf(), decorations);
	}

	@Override
	protected void loadAdditional(@NonNull ValueInput readView) {
		super.loadAdditional(readView);

		for (SnowballSize snowballSize : SnowballSize.values()) {
			snowballRotations.put(snowballSize, readView.read(snowballSize.getSerializedName() + "_rotation", Codec.DOUBLE).orElse(DEFAULT_ROTATION));
			snowballItems.put(snowballSize, readView.read(snowballSize.getSerializedName() + "_item", ItemStack.OPTIONAL_CODEC).orElse(DEFAULT_ITEM_STACK));
		}

		decorations.clear();
		decorations.addAll(readView.read("decorations", DecorationPlacement.CODEC.listOf()).orElse(new ArrayList<>()));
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
	public void removeComponentsFromTag(@NonNull ValueOutput valueOutput) {

		for (SnowballSize snowballSize : SnowballSize.values()) {
			valueOutput.discard(snowballSize.getSerializedName() + "_rotation");
			valueOutput.discard(snowballSize.getSerializedName() + "_item");
		}

		valueOutput.discard("decorations");
	}

	private void markUpdated() {
		this.setChanged();
		Level level = this.getLevel();
		if (level != null) {
			level.sendBlockUpdated(this.getBlockPos(), this.getBlockState(), this.getBlockState(), 3);
		}
	}
}
