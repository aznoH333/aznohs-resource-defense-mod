package resourcedefense.client.entity;

import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.renderer.entity.NoopRenderer;
import resourcedefense.entity.ModEntities;

public final class ModEntityRenderers {
	private ModEntityRenderers() {
	}

	public static void register() {
		EntityRendererRegistry.register(ModEntities.DEBUG_GHOST, DebugGhostRenderer::new);
		EntityRendererRegistry.register(ModEntities.DEBUG_GHOST_PROJECTILE, NoopRenderer::new);
		EntityRendererRegistry.register(ModEntities.EXTRACTION_CORE, ExtractionCoreRenderer::new);
	}
}
