package resourcedefense.client.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import resourcedefense.ResourceDefense;
import resourcedefense.entity.ExtractionCoreEntity;

public class ExtractionCoreRenderer extends EntityRenderer<ExtractionCoreEntity> {
	private static final ResourceLocation TEXTURE = ResourceDefense.id("textures/entity/extraction_core.png");

	public ExtractionCoreRenderer(EntityRendererProvider.Context context) {
		super(context);
	}

	@Override
	public void render(ExtractionCoreEntity entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
		super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
	}

	@Override
	public ResourceLocation getTextureLocation(ExtractionCoreEntity entity) {
		return TEXTURE;
	}
}
