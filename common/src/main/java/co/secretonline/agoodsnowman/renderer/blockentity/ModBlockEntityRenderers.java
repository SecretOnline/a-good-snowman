package co.secretonline.agoodsnowman.renderer.blockentity;

import co.secretonline.agoodsnowman.AGoodSnowman;
import co.secretonline.agoodsnowman.block.entity.SnowmanBlockEntity;
import co.secretonline.agoodsnowman.platform.ClientServiceLoader;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

import java.util.function.Supplier;

public class ModBlockEntityRenderers {
	public static final Supplier<BlockEntityRendererProvider<SnowmanBlockEntity, SnowmanBlockEntityRenderState>> SNOWMAN_BLOCK_ENTITY_RENDERER = ClientServiceLoader.REGISTRY.register(
		BuiltInClientRegistries.BLOCK_ENTITY_RENDERER,
		AGoodSnowman.id("snowman"),
		()-> SnowmanBlockEntityRenderer::new);

	public static void initialize() {
	}
}
