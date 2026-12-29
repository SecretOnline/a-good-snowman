package co.secretonline.agoodsnowman.helper;

import com.google.common.collect.Sets;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;

import java.util.Set;
import java.util.stream.Collectors;

public class SnowmanDecorationModelHelper {
	private static final FileToIdConverter MODELS = FileToIdConverter.json("models");

	public static Set<Identifier> findDecorationModels(ResourceManager resourceManager) {
		Set<Identifier> models = Sets.newHashSet();
		models.addAll(findModelsInDirectory(resourceManager, "snowman_decoration"));
		models.addAll(findModelsInDirectory(resourceManager, "snowman_wearable"));

		return models;
	}

	private static Set<Identifier> findModelsInDirectory(ResourceManager resourceManager, String prefix) {
		return resourceManager.listResources("models/" + prefix, MODELS::extensionMatches)
			.keySet().stream()
			.map(MODELS::fileToId)
			.filter(id -> !id.getPath().startsWith(prefix + "/template_"))
			.collect(Collectors.toSet());
	}
}
