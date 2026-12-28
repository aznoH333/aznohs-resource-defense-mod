package resourcedefense.entity;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import resourcedefense.ResourceDefense;

public final class ModEntities {
	public static final EntityType<ExtractionCoreEntity> EXTRACTION_CORE = Registry.register(
		BuiltInRegistries.ENTITY_TYPE,
		ResourceDefense.id("extraction_core"),
		EntityType.Builder.<ExtractionCoreEntity>of(ExtractionCoreEntity::new, MobCategory.MISC)
			.sized(0.9F, 0.9F)
			.clientTrackingRange(10)
			.fireImmune()
			.build("extraction_core")
	);

	public static final EntityType<DebugGhostEntity> DEBUG_GHOST = Registry.register(
		BuiltInRegistries.ENTITY_TYPE,
		ResourceDefense.id("debug_ghost"),
		EntityType.Builder.<DebugGhostEntity>of(DebugGhostEntity::new, MobCategory.MONSTER)
			.sized(0.6F, 1.95F)
			.eyeHeight(1.74F)
			.clientTrackingRange(10)
			.fireImmune()
			.build("debug_ghost")
	);

	public static final EntityType<DebugGhostProjectile> DEBUG_GHOST_PROJECTILE = Registry.register(
		BuiltInRegistries.ENTITY_TYPE,
		ResourceDefense.id("debug_ghost_projectile"),
		EntityType.Builder.<DebugGhostProjectile>of(DebugGhostProjectile::new, MobCategory.MISC)
			.sized(0.3F, 0.3F)
			.clientTrackingRange(8)
			.updateInterval(1)
			.build("debug_ghost_projectile")
	);

	public static final EntityType<StoneTurretEntity> STONE_TURRET = Registry.register(
		BuiltInRegistries.ENTITY_TYPE,
		ResourceDefense.id("stone_turret"),
		EntityType.Builder.<StoneTurretEntity>of(StoneTurretEntity::new, MobCategory.MISC)
			.sized(0.6F, 1.99F)
			.eyeHeight(1.74F)
			.clientTrackingRange(10)
			.fireImmune()
			.build("stone_turret")
	);

	public static final EntityType<StoneGuardianEntity> STONE_GUARDIAN = Registry.register(
		BuiltInRegistries.ENTITY_TYPE,
		ResourceDefense.id("stone_guardian"),
		EntityType.Builder.<StoneGuardianEntity>of(StoneGuardianEntity::new, MobCategory.MISC)
			.sized(0.6F, 1.99F)
			.eyeHeight(1.74F)
			.clientTrackingRange(10)
			.fireImmune()
			.build("stone_guardian")
	);

	private ModEntities() {
	}

	public static void register() {
		FabricDefaultAttributeRegistry.register(EXTRACTION_CORE, ExtractionCoreEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(DEBUG_GHOST, DebugGhostEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(STONE_TURRET, StoneTurretEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(STONE_GUARDIAN, StoneGuardianEntity.createAttributes());
	}
}
