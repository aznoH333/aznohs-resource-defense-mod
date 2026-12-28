package resourcedefense.worldgen;

import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.biome.v1.ModificationPhase;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import resourcedefense.ResourceDefense;

public final class ModWorldgen {
	public static final Feature<NoneFeatureConfiguration> OAK_PLANK_NODE = Registry.register(
		BuiltInRegistries.FEATURE,
		ResourceDefense.id("oak_plank_node"),
		new OakPlankNodeFeature(NoneFeatureConfiguration.CODEC)
	);

	private static final ResourceKey<PlacedFeature> OAK_PLANK_NODE_PLACED = ResourceKey.create(
		Registries.PLACED_FEATURE,
		ResourceDefense.id("oak_plank_node")
	);

	private ModWorldgen() {
	}

	public static void register() {
		BiomeModifications.create(ResourceDefense.id("oak_plank_node")).add(
			ModificationPhase.ADDITIONS,
			BiomeSelectors.foundInOverworld(),
			context -> context.getGenerationSettings().addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, OAK_PLANK_NODE_PLACED)
		);
	}
}
