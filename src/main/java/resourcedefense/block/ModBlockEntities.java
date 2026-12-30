package resourcedefense.block;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import resourcedefense.ResourceDefense;
import resourcedefense.block.entity.ExtractorBlockEntity;

public final class ModBlockEntities {
	public static final BlockEntityType<ExtractorBlockEntity> EXTRACTOR = Registry.register(
		BuiltInRegistries.BLOCK_ENTITY_TYPE,
		ResourceDefense.id("extractor"),
		BlockEntityType.Builder.of(ExtractorBlockEntity::new, ModBlocks.EXTRACTORS.toArray(ExtractorBlock[]::new)).build(null)
	);

	private ModBlockEntities() {
	}

	public static void register() {
		// Trigger class loading so the type is registered.
	}
}
