package resourcedefense.client.entity;

import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;
import resourcedefense.entity.DebugGhostEntity;

public class DebugGhostRenderer extends HumanoidMobRenderer<DebugGhostEntity, DebugGhostModel> {
	private static final ResourceLocation STEVE_TEXTURE = ResourceLocation.withDefaultNamespace("textures/entity/player/wide/steve.png");

	public DebugGhostRenderer(EntityRendererProvider.Context context) {
		super(context, new DebugGhostModel(context.bakeLayer(ModelLayers.ZOMBIE)), 0.5F);
	}

	@Override
	public ResourceLocation getTextureLocation(DebugGhostEntity entity) {
		return STEVE_TEXTURE;
	}
}
