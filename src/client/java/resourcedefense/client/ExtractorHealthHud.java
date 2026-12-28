package resourcedefense.client;

import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import resourcedefense.entity.ExtractionCoreEntity;

public final class ExtractorHealthHud {
	private static final int BAR_WIDTH = 182;
	private static final int BAR_HEIGHT = 8;
	private static final double SEARCH_RANGE = 48.0;

	private ExtractorHealthHud() {
	}

	public static void register() {
		HudRenderCallback.EVENT.register(ExtractorHealthHud::render);
	}

	private static void render(GuiGraphics graphics, DeltaTracker tickCounter) {
		Minecraft minecraft = Minecraft.getInstance();
		Player player = minecraft.player;
		if (player == null || minecraft.level == null || minecraft.options.hideGui) {
			return;
		}

		ExtractionCoreEntity core = findNearestCore(minecraft, player);
		if (core == null) {
			return;
		}

		float health = Math.max(0.0F, core.getHealth());
		float maxHealth = Math.max(1.0F, core.getMaxHealth());
		float healthRatio = Mth.clamp(health / maxHealth, 0.0F, 1.0F);

		int remainingTicks = Math.max(0, core.getWaveRemainingTicks());
		int durationTicks = Math.max(1, core.getTier().waveDurationTicks());
		float timerRatio = Mth.clamp(remainingTicks / (float) durationTicks, 0.0F, 1.0F);
		int totalSeconds = (remainingTicks + 19) / 20;
		int minutes = totalSeconds / 60;
		int seconds = totalSeconds % 60;

		int x = (graphics.guiWidth() - BAR_WIDTH) / 2;
		int healthY = 8;
		drawBar(graphics, x, healthY, healthRatio, 0xFF3A1010, 0xFFD03030);
		graphics.drawCenteredString(
			minecraft.font,
			Component.translatable("gui.resourcedefense.extractor.health", Mth.ceil(health), Mth.ceil(maxHealth)),
			graphics.guiWidth() / 2,
			healthY + BAR_HEIGHT + 3,
			0xFFFFFFFF
		);

		int timerY = healthY + BAR_HEIGHT + 16;
		drawBar(graphics, x, timerY, timerRatio, 0xFF102033, 0xFF3A8DFF);
		graphics.drawCenteredString(
			minecraft.font,
			Component.translatable("gui.resourcedefense.extractor.wave.active", minutes, String.format("%02d", seconds)),
			graphics.guiWidth() / 2,
			timerY + BAR_HEIGHT + 3,
			0xFFFFFFFF
		);
	}

	private static void drawBar(GuiGraphics graphics, int x, int y, float ratio, int background, int fill) {
		graphics.fill(x - 1, y - 1, x + BAR_WIDTH + 1, y + BAR_HEIGHT + 1, 0xAA000000);
		graphics.fill(x, y, x + BAR_WIDTH, y + BAR_HEIGHT, background);
		graphics.fill(x, y, x + Math.round(BAR_WIDTH * ratio), y + BAR_HEIGHT, fill);
	}

	private static ExtractionCoreEntity findNearestCore(Minecraft minecraft, Player player) {
		ExtractionCoreEntity closest = null;
		double closestDist = SEARCH_RANGE * SEARCH_RANGE;
		for (ExtractionCoreEntity core : minecraft.level.getEntitiesOfClass(
			ExtractionCoreEntity.class,
			player.getBoundingBox().inflate(SEARCH_RANGE),
			ExtractionCoreEntity::isAlive
		)) {
			double dist = player.distanceToSqr(core);
			if (dist < closestDist) {
				closest = core;
				closestDist = dist;
			}
		}
		return closest;
	}
}
