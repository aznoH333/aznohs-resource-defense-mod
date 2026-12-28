package resourcedefense.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import resourcedefense.block.entity.ExtractorBlockEntity;
import resourcedefense.event.ExtractionZone;

public final class ZonePreviewRenderer {
	private ZonePreviewRenderer() {
	}

	public static void register() {
		WorldRenderEvents.LAST.register(ZonePreviewRenderer::render);
	}

	private static void render(WorldRenderContext context) {
		Minecraft minecraft = Minecraft.getInstance();
		if (minecraft.level == null || ZonePreviewState.enabledPositions().isEmpty()) {
			return;
		}

		MultiBufferSource consumers = context.consumers();
		if (consumers == null) {
			return;
		}

		PoseStack matrices = context.matrixStack();
		Vec3 camera = context.camera().getPosition();
		VertexConsumer lines = consumers.getBuffer(RenderType.lines());

		matrices.pushPose();
		matrices.translate(-camera.x, -camera.y, -camera.z);
		for (BlockPos pos : ZonePreviewState.enabledPositions()) {
			BlockEntity blockEntity = minecraft.level.getBlockEntity(pos);
			if (!(blockEntity instanceof ExtractorBlockEntity extractor)) {
				continue;
			}
			ExtractionZone zone = extractor.getZone();
			boolean active = extractor.isWaveActive();
			LevelRenderer.renderLineBox(
				matrices,
				lines,
				zone.aabb(),
				active ? 1.0F : 0.2F,
				active ? 0.35F : 0.85F,
				active ? 0.15F : 1.0F,
				1.0F
			);
		}
		matrices.popPose();
	}
}
