package resourcedefense.client.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;
import resourcedefense.entity.CombatUnit;

public class ZombieEnemyRenderer<T extends CombatUnit> extends HumanoidMobRenderer<T, DebugGhostModel<T>> {
	private static final ResourceLocation TEXTURE = ResourceLocation.withDefaultNamespace("textures/entity/zombie/zombie.png");
	private final float scale;

	public ZombieEnemyRenderer(EntityRendererProvider.Context context, float scale) {
		super(context, new DebugGhostModel<>(context.bakeLayer(ModelLayers.ZOMBIE)), 0.5F * scale);
		this.scale = scale;
	}

	@Override
	protected void scale(T entity, PoseStack poseStack, float partialTick) {
		poseStack.scale(this.scale, this.scale, this.scale);
	}

	@Override
	public ResourceLocation getTextureLocation(T entity) {
		return TEXTURE;
	}
}
