package resourcedefense.client.screen;

import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import resourcedefense.ResourceDefense;
import resourcedefense.client.ZonePreviewState;
import resourcedefense.enemy.EnemyKind;
import resourcedefense.enemy.EnemyRoster;
import resourcedefense.menu.ExtractorMenu;
import resourcedefense.node.ResourceNodeType;

public class ExtractorScreen extends AbstractContainerScreen<ExtractorMenu> {
	private static final ResourceLocation TEXTURE = ResourceDefense.id("textures/gui/basic_extractor.png");

	private Button activateButton;
	private Button previewButton;

	public ExtractorScreen(ExtractorMenu menu, Inventory playerInventory, Component title) {
		super(menu, playerInventory, title);
		this.imageHeight = 250;
		this.inventoryLabelY = this.imageHeight - 94;
	}

	@Override
	protected void init() {
		super.init();
		this.activateButton = this.addRenderableWidget(
			Button.builder(Component.translatable("gui.resourcedefense.extractor.activate"), button -> this.onActivate())
				.bounds(this.leftPos + 98, this.topPos + 16, 70, 20)
				.build()
		);
		this.previewButton = this.addRenderableWidget(
			Button.builder(this.previewLabel(), button -> this.onPreview())
				.bounds(this.leftPos + 98, this.topPos + 38, 70, 20)
				.build()
		);
		this.updateActivateButton();
	}

	@Override
	protected void containerTick() {
		super.containerTick();
		this.updateActivateButton();
		if (this.previewButton != null) {
			this.previewButton.setMessage(this.previewLabel());
		}
	}

	private void onActivate() {
		if (this.minecraft != null && this.minecraft.gameMode != null) {
			this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, ExtractorMenu.ACTIVATE_BUTTON_ID);
		}
	}

	private void onPreview() {
		ZonePreviewState.toggle(this.menu.getExtractorPos());
		if (this.previewButton != null) {
			this.previewButton.setMessage(this.previewLabel());
		}
	}

	private Component previewLabel() {
		return ZonePreviewState.isEnabled(this.menu.getExtractorPos())
			? Component.translatable("gui.resourcedefense.extractor.preview.on")
			: Component.translatable("gui.resourcedefense.extractor.preview.off");
	}

	private void updateActivateButton() {
		if (this.activateButton != null) {
			this.activateButton.active = this.menu.canActivate();
		}
	}

	@Override
	protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
		graphics.blit(TEXTURE, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight);
	}

	@Override
	protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
		graphics.drawString(this.font, this.title, this.titleLabelX, this.titleLabelY, 0x404040, false);
		graphics.drawString(this.font, this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY, 0x404040, false);

		ResourceNodeType nodeType = this.menu.getNodeType();
		graphics.drawString(
			this.font,
			Component.translatable("gui.resourcedefense.extractor.node", nodeType.displayName()),
			8,
			18,
			0x404040,
			false
		);

		int health = this.menu.getCoreHealth();
		int maxHealth = Math.max(1, this.menu.getCoreMaxHealth());
		Component healthText = this.menu.isWaveActive()
			? Component.translatable("gui.resourcedefense.extractor.health", health, maxHealth)
			: Component.translatable("gui.resourcedefense.extractor.health.idle", maxHealth);
		graphics.drawString(this.font, healthText, 8, 28, 0x404040, false);

		int durationSeconds = Math.max(0, this.menu.getTier().waveDurationTicks() / 20);
		graphics.drawString(
			this.font,
			Component.translatable(
				"gui.resourcedefense.extractor.time",
				durationSeconds / 60,
				String.format("%02d", durationSeconds % 60)
			),
			8,
			38,
			0x404040,
			false
		);

		graphics.drawString(
			this.font,
			Component.translatable("gui.resourcedefense.extractor.power", this.menu.getMaxPoweredBlocks()),
			8,
			48,
			0x404040,
			false
		);

		Component waveText;
		if (this.menu.isWaveActive()) {
			int totalSeconds = Math.max(0, (this.menu.getWaveRemainingTicks() + 19) / 20);
			waveText = Component.translatable(
				"gui.resourcedefense.extractor.wave.active",
				totalSeconds / 60,
				String.format("%02d", totalSeconds % 60)
			);
		} else {
			waveText = Component.translatable("gui.resourcedefense.extractor.wave.idle");
		}
		graphics.drawString(this.font, waveText, 8, 58, 0x404040, false);

		this.renderEnemyList(graphics, nodeType);
	}

	private void renderEnemyList(GuiGraphics graphics, ResourceNodeType nodeType) {
		graphics.drawString(
			this.font,
			Component.translatable("gui.resourcedefense.extractor.enemies"),
			8,
			72,
			0x404040,
			false
		);

		if (!nodeType.isPresent()) {
			graphics.drawString(
				this.font,
				Component.translatable("gui.resourcedefense.extractor.enemies.none"),
				8,
				84,
				0x404040,
				false
			);
			return;
		}

		EnemyRoster roster = this.menu.getEventRoster();
		List<EnemyKind> kinds = roster.presentKinds();
		float total = Math.max(0.0001F, roster.totalWeight());
		MutableComponent list = Component.empty();
		for (int i = 0; i < kinds.size(); i++) {
			EnemyKind kind = kinds.get(i);
			int percent = Math.round(roster.weight(kind) / total * 100.0F);
			if (i > 0) {
				list.append(Component.literal(", "));
			}
			list.append(Component.translatable("gui.resourcedefense.extractor.enemy", kind.displayName(), percent));
		}

		int y = 84;
		for (FormattedCharSequence line : this.font.split(list, 160)) {
			graphics.drawString(this.font, line, 8, y, 0x404040, false);
			y += 10;
		}
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		super.render(graphics, mouseX, mouseY, partialTick);
		this.renderTooltip(graphics, mouseX, mouseY);
	}
}
