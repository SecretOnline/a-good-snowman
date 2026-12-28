package co.secretonline.agoodsnowman.decoration.core;

import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

public interface Decoration {
	ItemStack getDrop();

	Identifier getModelIdentifier();

	DecorationType<?> getDecorationType();
}
