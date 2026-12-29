package resourcedefense.client.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.SkeletonModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;
import resourcedefense.entity.SmallSkeletonEntity;

public class SmallSkeletonRenderer extends HumanoidMobRenderer<SmallSkeletonEntity, SkeletonModel<SmallSkeletonEntity>> {
	private static final ResourceLocation TEXTURE = ResourceLocation.withDefaultNamespace("textures/entity/skeleton/skeleton.png");

	public SmallSkeletonRenderer(EntityRendererProvider.Context context) {
		super(context, new SkeletonModel<>(context.bakeLayer(ModelLayers.SKELETON)), 0.375F);
	}

	@Override
	protected void scale(SmallSkeletonEntity entity, PoseStack poseStack, float partialTick) {
		poseStack.scale(0.75F, 0.75F, 0.75F);
	}

	@Override
	public ResourceLocation getTextureLocation(SmallSkeletonEntity entity) {
		return TEXTURE;
	}
}
