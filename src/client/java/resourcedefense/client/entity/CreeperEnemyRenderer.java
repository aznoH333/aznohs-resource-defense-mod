package resourcedefense.client.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.CreeperModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import resourcedefense.entity.CombatUnit;

public class CreeperEnemyRenderer<T extends CombatUnit> extends MobRenderer<T, CreeperModel<T>> {
	private static final ResourceLocation TEXTURE = ResourceLocation.withDefaultNamespace("textures/entity/creeper/creeper.png");
	private final float scale;

	public CreeperEnemyRenderer(EntityRendererProvider.Context context, float scale) {
		super(context, new CreeperModel<>(context.bakeLayer(ModelLayers.CREEPER)), 0.5F * scale);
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
