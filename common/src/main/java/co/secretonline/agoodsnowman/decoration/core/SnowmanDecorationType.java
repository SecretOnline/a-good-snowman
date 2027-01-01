package co.secretonline.agoodsnowman.decoration.core;

import co.secretonline.agoodsnowman.helper.SnowmanInteractionHit;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.item.ItemStack;

import java.util.Optional;

public interface SnowmanDecorationType<T extends SnowmanDecoration> {
	Optional<DecorationPlacement> tryPlaceItem(ItemStack item, SnowmanInteractionHit hit);

	MapCodec<T> getMapCodec();
}
