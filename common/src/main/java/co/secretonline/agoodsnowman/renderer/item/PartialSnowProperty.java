package co.secretonline.agoodsnowman.renderer.item;

import co.secretonline.agoodsnowman.item.component.ModComponents;
import co.secretonline.agoodsnowman.item.component.PartialSnowComponent;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.select.SelectItemModelProperty;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

public record PartialSnowProperty() implements SelectItemModelProperty<PartialSnowComponent> {
	public static final SelectItemModelProperty.Type<PartialSnowProperty, PartialSnowComponent> TYPE = Type
		.create(MapCodec.unit(new PartialSnowProperty()), PartialSnowComponent.CODEC);

	@Override
	public @Nullable PartialSnowComponent get(ItemStack itemStack, @Nullable ClientLevel clientLevel,
																					 @Nullable LivingEntity entity, int i, @NonNull ItemDisplayContext ctx) {
		return itemStack.get(ModComponents.PARTIAL_SNOW.get());
	}

	@Override
	public @NonNull Type<? extends SelectItemModelProperty<PartialSnowComponent>, PartialSnowComponent> type() {
		return TYPE;
	}

	@Override
	public @NonNull Codec<PartialSnowComponent> valueCodec() {
		return PartialSnowComponent.CODEC;
	}

}
