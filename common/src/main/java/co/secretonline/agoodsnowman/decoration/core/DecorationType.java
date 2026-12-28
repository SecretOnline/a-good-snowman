package co.secretonline.agoodsnowman.decoration.core;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.item.ItemStack;

import java.util.Optional;

public interface DecorationType<T extends Decoration> {
	Optional<T> fromItem(ItemStack item);

	MapCodec<T> getMapCodec();
}
