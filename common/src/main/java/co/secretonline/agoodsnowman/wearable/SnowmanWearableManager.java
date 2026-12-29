package co.secretonline.agoodsnowman.wearable;

import com.mojang.serialization.Codec;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.Item;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.Map;

public class SnowmanWearableManager extends SimpleJsonResourceReloadListener<SnowmanWearable> {
	private static final FileToIdConverter DEFINITIONS = FileToIdConverter.json("snowman_wearable");

	private Map<Identifier, SnowmanWearable> wearableMap = Map.of();

	public SnowmanWearableManager() {
		super(SnowmanWearable.CODEC, DEFINITIONS);
	}

	@Override
	protected void apply(@NonNull Map<Identifier, SnowmanWearable> identifierSnowmanWearableMap, @NonNull ResourceManager resourceManager, @NonNull ProfilerFiller profilerFiller) {
		wearableMap = Map.copyOf(identifierSnowmanWearableMap);
	}

	public @Nullable SnowmanWearable getWearable(Identifier identifier) {
		return wearableMap.get(identifier);
	}

	public @Nullable SnowmanWearable getWearableForItem(Item item) {
		Identifier itemIdentifier = BuiltInRegistries.ITEM.getKey(item);
		Identifier wearableIdentifier = itemIdentifier.withPrefix("snowman_wearable/");
		return wearableMap.get(wearableIdentifier);
	}
}
