package resourcedefense.client.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.SpiderModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import resourcedefense.entity.CombatUnit;

public class SpiderEnemyRenderer<T extends CombatUnit> extends MobRenderer<T, SpiderModel<T>> {
	private static final ResourceLocation TEXTURE = ResourceLocation.withDefaultNamespace("textures/entity/spider/spider.png");
	private final float scale;

	public SpiderEnemyRenderer(EntityRendererProvider.Context context, float scale) {
		super(context, new SpiderModel<>(context.bakeLayer(ModelLayers.SPIDER)), 0.8F * scale);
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
