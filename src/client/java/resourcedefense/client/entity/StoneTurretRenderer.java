package resourcedefense.client.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.ObserverBlock;
import net.minecraft.world.level.block.state.BlockState;
import resourcedefense.entity.StoneTurretEntity;
import resourcedefense.turret.TurretKind;

public class StoneTurretRenderer extends EntityRenderer<StoneTurretEntity> {
	private static final ResourceLocation TEXTURE = ResourceLocation.withDefaultNamespace("textures/block/dispenser_front.png");
	private static final float SCALE = 0.75F;
	private final BlockRenderDispatcher blockRenderer;

	public StoneTurretRenderer(EntityRendererProvider.Context context) {
		super(context);
		this.blockRenderer = context.getBlockRenderDispatcher();
		this.shadowRadius = 0.4F;
	}

	@Override
	public void render(StoneTurretEntity entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
		poseStack.pushPose();
		poseStack.translate(0.0, 0.0, 0.0);
		if (entity.getTurretKind() != TurretKind.MORTAR) {
			poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - entityYaw));
		}
		poseStack.scale(SCALE, SCALE, SCALE);
		poseStack.translate(-0.5, 0.0, -0.5);
		this.blockRenderer.renderSingleBlock(this.modelFor(entity.getTurretKind()), poseStack, buffer, packedLight, OverlayTexture.NO_OVERLAY);
		poseStack.popPose();
		super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
	}

	private BlockState modelFor(TurretKind kind) {
		return switch (kind) {
			case BOW, MORTAR -> Blocks.DISPENSER.defaultBlockState().setValue(DispenserBlock.FACING, kind == TurretKind.MORTAR ? Direction.UP : Direction.NORTH);
			case XBOW -> Blocks.OBSERVER.defaultBlockState().setValue(ObserverBlock.FACING, Direction.NORTH);
			case BOMB -> Blocks.DROPPER.defaultBlockState().setValue(DispenserBlock.FACING, Direction.NORTH);
		};
	}

	@Override
	public ResourceLocation getTextureLocation(StoneTurretEntity entity) {
		return TEXTURE;
	}
}
