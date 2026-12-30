package resourcedefense.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import resourcedefense.block.GuardianBaseBlock;
import resourcedefense.block.ModBlocks;
import resourcedefense.block.TurretBaseBlock;
import resourcedefense.turret.DefenseStats;

public final class TurretRangeRenderer {
	private static final int SEGMENTS = 64;
	private static final float FILL_ALPHA = 0.18F;
	private static final float LINE_ALPHA = 0.95F;

	private TurretRangeRenderer() {
	}

	public static void register() {
		WorldRenderEvents.LAST.register(TurretRangeRenderer::render);
	}

	private static void render(WorldRenderContext context) {
		Minecraft minecraft = Minecraft.getInstance();
		Player player = minecraft.player;
		Level level = minecraft.level;
		if (player == null || level == null) {
			return;
		}

		BlockPos basePos = findBaseUnderPlayer(player, level);
		if (basePos == null) {
			return;
		}

		MultiBufferSource consumers = context.consumers();
		if (consumers == null) {
			return;
		}

		Block block = level.getBlockState(basePos).getBlock();
		double maxRange;
		double minRange;
		if (block instanceof TurretBaseBlock turretBase) {
			maxRange = DefenseStats.turretAttackRange(turretBase.kind(), turretBase.tier());
			minRange = DefenseStats.turretMinimumRange(turretBase.kind());
		} else if (block instanceof GuardianBaseBlock) {
			maxRange = DefenseStats.GUARDIAN_GUARD_RANGE;
			minRange = DefenseStats.GUARDIAN_ATTACK_RANGE;
		} else {
			return;
		}

		PoseStack matrices = context.matrixStack();
		Vec3 camera = context.camera().getPosition();
		double centerX = basePos.getX() + 0.5;
		double centerZ = basePos.getZ() + 0.5;
		double y = basePos.getY() + 1.02;

		matrices.pushPose();
		matrices.translate(-camera.x, -camera.y, -camera.z);
		PoseStack.Pose pose = matrices.last();

		VertexConsumer fill = consumers.getBuffer(RenderType.debugQuads());
		drawFilledRing(fill, pose, centerX, y, centerZ, minRange, maxRange, 0.2F, 0.85F, 1.0F, FILL_ALPHA);
		if (minRange > 0.0) {
			drawFilledRing(fill, pose, centerX, y, centerZ, 0.0, minRange, 1.0F, 0.35F, 0.15F, FILL_ALPHA);
		}

		VertexConsumer lines = consumers.getBuffer(RenderType.lines());
		drawCircle(lines, pose, centerX, y, centerZ, maxRange, 0.25F, 0.9F, 1.0F, LINE_ALPHA);
		if (minRange > 0.0) {
			drawCircle(lines, pose, centerX, y, centerZ, minRange, 1.0F, 0.45F, 0.2F, LINE_ALPHA);
		}

		matrices.popPose();
	}

	@Nullable
	private static BlockPos findBaseUnderPlayer(Player player, Level level) {
		BlockPos onPos = player.getOnPos();
		if (isDefenseBase(level.getBlockState(onPos).getBlock())) {
			return onPos;
		}

		int x = Mth.floor(player.getX());
		int z = Mth.floor(player.getZ());
		int startY = Mth.floor(player.getY() - 0.05);
		BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
		for (int y = startY; y >= startY - 3; y--) {
			cursor.set(x, y, z);
			if (isDefenseBase(level.getBlockState(cursor).getBlock())) {
				return cursor.immutable();
			}
		}
		return null;
	}

	private static boolean isDefenseBase(Block block) {
		return ModBlocks.isTurretBase(block) || ModBlocks.isGuardianBase(block);
	}

	private static void drawFilledRing(
		VertexConsumer consumer,
		PoseStack.Pose pose,
		double centerX,
		double y,
		double centerZ,
		double innerRadius,
		double outerRadius,
		float red,
		float green,
		float blue,
		float alpha
	) {
		if (outerRadius <= innerRadius) {
			return;
		}
		for (int i = 0; i < SEGMENTS; i++) {
			double angle0 = (Math.PI * 2.0 * i) / SEGMENTS;
			double angle1 = (Math.PI * 2.0 * (i + 1)) / SEGMENTS;
			float ox0 = (float) (centerX + Math.cos(angle0) * outerRadius);
			float oz0 = (float) (centerZ + Math.sin(angle0) * outerRadius);
			float ox1 = (float) (centerX + Math.cos(angle1) * outerRadius);
			float oz1 = (float) (centerZ + Math.sin(angle1) * outerRadius);
			float ix0 = (float) (centerX + Math.cos(angle0) * innerRadius);
			float iz0 = (float) (centerZ + Math.sin(angle0) * innerRadius);
			float ix1 = (float) (centerX + Math.cos(angle1) * innerRadius);
			float iz1 = (float) (centerZ + Math.sin(angle1) * innerRadius);
			quad(consumer, pose, ix0, (float) y, iz0, ox0, (float) y, oz0, ox1, (float) y, oz1, ix1, (float) y, iz1, red, green, blue, alpha);
		}
	}

	private static void drawCircle(
		VertexConsumer consumer,
		PoseStack.Pose pose,
		double centerX,
		double y,
		double centerZ,
		double radius,
		float red,
		float green,
		float blue,
		float alpha
	) {
		if (radius <= 0.0) {
			return;
		}
		for (int i = 0; i < SEGMENTS; i++) {
			double angle0 = (Math.PI * 2.0 * i) / SEGMENTS;
			double angle1 = (Math.PI * 2.0 * (i + 1)) / SEGMENTS;
			float x0 = (float) (centerX + Math.cos(angle0) * radius);
			float z0 = (float) (centerZ + Math.sin(angle0) * radius);
			float x1 = (float) (centerX + Math.cos(angle1) * radius);
			float z1 = (float) (centerZ + Math.sin(angle1) * radius);
			line(consumer, pose, x0, (float) y, z0, x1, (float) y, z1, red, green, blue, alpha);
		}
	}

	private static void quad(
		VertexConsumer consumer,
		PoseStack.Pose pose,
		float x0,
		float y0,
		float z0,
		float x1,
		float y1,
		float z1,
		float x2,
		float y2,
		float z2,
		float x3,
		float y3,
		float z3,
		float red,
		float green,
		float blue,
		float alpha
	) {
		consumer.addVertex(pose, x0, y0, z0).setColor(red, green, blue, alpha);
		consumer.addVertex(pose, x1, y1, z1).setColor(red, green, blue, alpha);
		consumer.addVertex(pose, x2, y2, z2).setColor(red, green, blue, alpha);
		consumer.addVertex(pose, x3, y3, z3).setColor(red, green, blue, alpha);
	}

	private static void line(
		VertexConsumer consumer,
		PoseStack.Pose pose,
		float x0,
		float y0,
		float z0,
		float x1,
		float y1,
		float z1,
		float red,
		float green,
		float blue,
		float alpha
	) {
		float nx = x1 - x0;
		float ny = y1 - y0;
		float nz = z1 - z0;
		float length = Mth.sqrt(nx * nx + ny * ny + nz * nz);
		if (length > 1.0E-4F) {
			nx /= length;
			ny /= length;
			nz /= length;
		}
		consumer.addVertex(pose, x0, y0, z0).setColor(red, green, blue, alpha).setNormal(pose, nx, ny, nz);
		consumer.addVertex(pose, x1, y1, z1).setColor(red, green, blue, alpha).setNormal(pose, nx, ny, nz);
	}
}
