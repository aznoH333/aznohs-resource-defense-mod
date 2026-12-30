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

	public static final EntityType<SmallZombieEntity> SMALL_ZOMBIE = Registry.register(
		BuiltInRegistries.ENTITY_TYPE,
		ResourceDefense.id("small_zombie"),
		EntityType.Builder.<SmallZombieEntity>of(SmallZombieEntity::new, MobCategory.MONSTER)
			.sized(0.45F, 1.4625F)
			.eyeHeight(1.305F)
			.clientTrackingRange(10)
			.fireImmune()
			.build("small_zombie")
	);

	public static final EntityType<SmallSkeletonEntity> SMALL_SKELETON = Registry.register(
		BuiltInRegistries.ENTITY_TYPE,
		ResourceDefense.id("small_skeleton"),
		EntityType.Builder.<SmallSkeletonEntity>of(SmallSkeletonEntity::new, MobCategory.MONSTER)
			.sized(0.45F, 1.4925F)
			.eyeHeight(1.305F)
			.clientTrackingRange(10)
			.fireImmune()
			.build("small_skeleton")
	);

	public static final EntityType<GiantZombieEntity> GIANT_ZOMBIE = Registry.register(
		BuiltInRegistries.ENTITY_TYPE,
		ResourceDefense.id("giant_zombie"),
		EntityType.Builder.<GiantZombieEntity>of(GiantZombieEntity::new, MobCategory.MONSTER)
			.sized(0.75F, 2.4375F)
			.eyeHeight(2.175F)
			.clientTrackingRange(10)
			.fireImmune()
			.build("giant_zombie")
	);

	public static final EntityType<WizardEntity> WIZARD = Registry.register(
		BuiltInRegistries.ENTITY_TYPE,
		ResourceDefense.id("wizard"),
		EntityType.Builder.<WizardEntity>of(WizardEntity::new, MobCategory.MONSTER)
			.sized(0.48F, 1.44F)
			.eyeHeight(1.296F)
			.clientTrackingRange(10)
			.fireImmune()
			.build("wizard")
	);

	public static final EntityType<SpiderEntity> SPIDER = Registry.register(
		BuiltInRegistries.ENTITY_TYPE,
		ResourceDefense.id("spider"),
		EntityType.Builder.<SpiderEntity>of(SpiderEntity::new, MobCategory.MONSTER)
			.sized(0.35F, 0.225F)
			.eyeHeight(0.1625F)
			.clientTrackingRange(10)
			.fireImmune()
			.build("spider")
	);

	public static final EntityType<GiantSpiderEntity> GIANT_SPIDER = Registry.register(
		BuiltInRegistries.ENTITY_TYPE,
		ResourceDefense.id("giant_spider"),
		EntityType.Builder.<GiantSpiderEntity>of(GiantSpiderEntity::new, MobCategory.MONSTER)
			.sized(2.1F, 1.35F)
			.eyeHeight(0.975F)
			.clientTrackingRange(10)
			.fireImmune()
			.build("giant_spider")
	);

	public static final EntityType<SkeletonKnightEntity> SKELETON_KNIGHT = Registry.register(
		BuiltInRegistries.ENTITY_TYPE,
		ResourceDefense.id("skeleton_knight"),
		EntityType.Builder.<SkeletonKnightEntity>of(SkeletonKnightEntity::new, MobCategory.MONSTER)
			.sized(0.54F, 1.791F)
			.eyeHeight(1.566F)
			.clientTrackingRange(10)
			.fireImmune()
			.build("skeleton_knight")
	);

	public static final EntityType<GiantArcherEntity> GIANT_ARCHER = Registry.register(
		BuiltInRegistries.ENTITY_TYPE,
		ResourceDefense.id("giant_archer"),
		EntityType.Builder.<GiantArcherEntity>of(GiantArcherEntity::new, MobCategory.MONSTER)
			.sized(0.75F, 2.4875F)
			.eyeHeight(2.175F)
			.clientTrackingRange(10)
			.fireImmune()
			.build("giant_archer")
	);

	public static final EntityType<MortarCreeperEntity> MORTAR_CREEPER = Registry.register(
		BuiltInRegistries.ENTITY_TYPE,
		ResourceDefense.id("mortar_creeper"),
		EntityType.Builder.<MortarCreeperEntity>of(MortarCreeperEntity::new, MobCategory.MONSTER)
			.sized(0.9F, 2.55F)
			.eyeHeight(2.175F)
			.clientTrackingRange(10)
			.fireImmune()
			.build("mortar_creeper")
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
			.sized(0.75F, 0.75F)
			.eyeHeight(0.4F)
			.clientTrackingRange(10)
			.fireImmune()
			.build("stone_turret")
	);

	public static final EntityType<StoneGuardianEntity> STONE_GUARDIAN = Registry.register(
		BuiltInRegistries.ENTITY_TYPE,
		ResourceDefense.id("stone_guardian"),
		EntityType.Builder.<StoneGuardianEntity>of(StoneGuardianEntity::new, MobCategory.MISC)
			.sized(0.63F, 1.215F)
			.eyeHeight(1.1475F)
			.clientTrackingRange(10)
			.fireImmune()
			.build("stone_guardian")
	);

	private ModEntities() {
	}

	public static void register() {
		FabricDefaultAttributeRegistry.register(EXTRACTION_CORE, ExtractionCoreEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(SMALL_ZOMBIE, SmallZombieEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(SMALL_SKELETON, SmallSkeletonEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(GIANT_ZOMBIE, GiantZombieEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(WIZARD, WizardEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(SPIDER, SpiderEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(GIANT_SPIDER, GiantSpiderEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(SKELETON_KNIGHT, SkeletonKnightEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(GIANT_ARCHER, GiantArcherEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(MORTAR_CREEPER, MortarCreeperEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(STONE_TURRET, StoneTurretEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(STONE_GUARDIAN, StoneGuardianEntity.createAttributes());
	}
}
