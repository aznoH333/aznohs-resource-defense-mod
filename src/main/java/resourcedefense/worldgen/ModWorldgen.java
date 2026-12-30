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
	public static final Feature<NoneFeatureConfiguration> RESOURCE_NODE = Registry.register(
		BuiltInRegistries.FEATURE,
		ResourceDefense.id("resource_node"),
		new ResourceNodeFeature(NoneFeatureConfiguration.CODEC)
	);

	private static final ResourceKey<PlacedFeature> RESOURCE_NODE_PLACED = ResourceKey.create(
		Registries.PLACED_FEATURE,
		ResourceDefense.id("resource_node")
	);

	private ModWorldgen() {
	}

	public static void register() {
		BiomeModifications.create(ResourceDefense.id("resource_node")).add(
			ModificationPhase.ADDITIONS,
			BiomeSelectors.foundInOverworld(),
			context -> context.getGenerationSettings().addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, RESOURCE_NODE_PLACED)
		);
		BiomeModifications.create(ResourceDefense.id("nether_resource_node")).add(
			ModificationPhase.ADDITIONS,
			BiomeSelectors.foundInTheNether(),
			context -> context.getGenerationSettings().addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, RESOURCE_NODE_PLACED)
		);
	}
}
