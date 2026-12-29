package co.secretonline.agoodsnowman.helper;

import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;

import java.util.Set;
import java.util.stream.Collectors;

public class SnowmanDecorationModelHelper {
	private static final FileToIdConverter MODELS = FileToIdConverter.json("models");

	public static Set<Identifier> findDecorationModels(ResourceManager resourceManager) {
		return resourceManager.listResources("models/snowman_decoration", MODELS::extensionMatches)
			.keySet().stream()
			.map(MODELS::fileToId)
			.filter(id -> !id.getPath().startsWith("snowman_decoration/template_"))
			.collect(Collectors.toSet());
	}
}
