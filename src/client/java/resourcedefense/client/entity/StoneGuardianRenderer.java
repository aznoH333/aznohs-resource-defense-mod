package resourcedefense.client.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import resourcedefense.ResourceDefense;
import resourcedefense.entity.StoneGuardianEntity;

public class StoneGuardianRenderer extends MobRenderer<StoneGuardianEntity, StoneGuardianModel> {
	private static final ResourceLocation TEXTURE = ResourceDefense.id("textures/entity/stone_guardian.png");
	private static final float SCALE = 0.45F;

	public StoneGuardianRenderer(EntityRendererProvider.Context context) {
		super(context, new StoneGuardianModel(context.bakeLayer(ModModelLayers.STONE_GUARDIAN)), 0.315F);
	}

	@Override
	protected void scale(StoneGuardianEntity entity, PoseStack poseStack, float partialTick) {
		poseStack.scale(SCALE, SCALE, SCALE);
	}

	@Override
	public ResourceLocation getTextureLocation(StoneGuardianEntity entity) {
		return TEXTURE;
	}
}
