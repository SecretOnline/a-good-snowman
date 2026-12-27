package co.secretonline.agoodsnowman.block.entity;

import co.secretonline.agoodsnowman.AGoodSnowman;
import co.secretonline.agoodsnowman.block.ModBlocks;
import co.secretonline.agoodsnowman.platform.ServerServiceLoader;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntityType;

import java.util.function.Supplier;

public class ModBlockEntities {
	public static final Supplier<BlockEntityType<SnowmanBlockEntity>> TINY_FLOWER_POT_BLOCK_ENTITY = ServerServiceLoader.REGISTRY.register(
		BuiltInRegistries.BLOCK_ENTITY_TYPE,
		AGoodSnowman.id("snowman"),
		() -> ServerServiceLoader.PLATFORM_REGISTRATION
			.createBlockEntityType(SnowmanBlockEntity::new, ModBlocks.SNOWMAN_BLOCK.get()));

	public static void initialize() {
	}
}
