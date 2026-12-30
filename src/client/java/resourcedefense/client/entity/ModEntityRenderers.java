package resourcedefense.client.entity;

import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.renderer.entity.NoopRenderer;
import resourcedefense.entity.GiantZombieEntity;
import resourcedefense.entity.ModEntities;
import resourcedefense.entity.SmallZombieEntity;

public final class ModEntityRenderers {
	private ModEntityRenderers() {
	}

	public static void register() {
		EntityModelLayerRegistry.registerModelLayer(ModModelLayers.STONE_GUARDIAN, StoneGuardianModel::createBodyLayer);
		EntityRendererRegistry.register(ModEntities.SMALL_ZOMBIE, context -> new ZombieEnemyRenderer<SmallZombieEntity>(context, 0.75F));
		EntityRendererRegistry.register(ModEntities.SMALL_SKELETON, SmallSkeletonRenderer::new);
		EntityRendererRegistry.register(ModEntities.GIANT_ZOMBIE, context -> new ZombieEnemyRenderer<GiantZombieEntity>(context, 1.25F));
		EntityRendererRegistry.register(ModEntities.WIZARD, WizardRenderer::new);
		EntityRendererRegistry.register(ModEntities.SPIDER, context -> new SpiderEnemyRenderer<>(context, 0.25F));
		EntityRendererRegistry.register(ModEntities.GIANT_SPIDER, context -> new SpiderEnemyRenderer<>(context, 1.5F));
		EntityRendererRegistry.register(ModEntities.SKELETON_KNIGHT, context -> new SkeletonEnemyRenderer<>(context, 0.9F, true));
		EntityRendererRegistry.register(ModEntities.GIANT_ARCHER, context -> new SkeletonEnemyRenderer<>(context, 1.25F, false));
		EntityRendererRegistry.register(ModEntities.MORTAR_CREEPER, context -> new CreeperEnemyRenderer<>(context, 1.5F));
		EntityRendererRegistry.register(ModEntities.DEBUG_GHOST_PROJECTILE, NoopRenderer::new);
		EntityRendererRegistry.register(ModEntities.EXTRACTION_CORE, ExtractionCoreRenderer::new);
		EntityRendererRegistry.register(ModEntities.STONE_TURRET, StoneTurretRenderer::new);
		EntityRendererRegistry.register(ModEntities.STONE_GUARDIAN, StoneGuardianRenderer::new);
	}
}
