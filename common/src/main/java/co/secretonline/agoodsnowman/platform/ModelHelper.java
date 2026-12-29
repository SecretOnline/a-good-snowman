package co.secretonline.agoodsnowman.platform;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.Collection;

public interface ModelHelper {
	<T> void registerModels(@NonNull Collection<Identifier> ids, @NonNull T context);

	@Nullable BlockStateModel getModel(@NonNull Minecraft client, @NonNull Identifier id);
}
