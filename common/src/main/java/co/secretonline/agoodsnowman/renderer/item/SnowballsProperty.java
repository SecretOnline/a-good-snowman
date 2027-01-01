package co.secretonline.agoodsnowman.renderer.item;

import co.secretonline.agoodsnowman.item.component.ModComponents;
import co.secretonline.agoodsnowman.item.component.SnowballsComponent;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.select.SelectItemModelProperty;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

public record SnowballsProperty()  implements SelectItemModelProperty<SnowballsComponent> {
	public static final SelectItemModelProperty.Type<SnowballsProperty, SnowballsComponent> TYPE = Type
		.create(MapCodec.unit(new SnowballsProperty()), SnowballsComponent.CODEC);

	@Override
	public @Nullable SnowballsComponent get(ItemStack itemStack, @Nullable ClientLevel clientLevel,
																						@Nullable LivingEntity entity, int i, @NonNull ItemDisplayContext ctx) {
		return itemStack.get(ModComponents.SNOWBALLS.get());
	}

	@Override
	public @NonNull Type<? extends SelectItemModelProperty<SnowballsComponent>, SnowballsComponent> type() {
		return TYPE;
	}

	@Override
	public @NonNull Codec<SnowballsComponent> valueCodec() {
		return SnowballsComponent.CODEC;
	}

}
