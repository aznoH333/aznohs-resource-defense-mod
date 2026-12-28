package resourcedefense.client.screen;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import resourcedefense.ResourceDefense;
import resourcedefense.client.ZonePreviewState;
import resourcedefense.menu.ExtractorMenu;
import resourcedefense.node.ResourceNodeType;

public class ExtractorScreen extends AbstractContainerScreen<ExtractorMenu> {
	private static final ResourceLocation TEXTURE = ResourceDefense.id("textures/gui/basic_extractor.png");

	private Button activateButton;
	private Button previewButton;

	public ExtractorScreen(ExtractorMenu menu, Inventory playerInventory, Component title) {
		super(menu, playerInventory, title);
		this.imageHeight = 184;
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
			20,
			0x404040,
			false
		);

		Component waveText;
		if (this.menu.isWaveActive()) {
			int totalSeconds = Math.max(0, (this.menu.getWaveRemainingTicks() + 19) / 20);
			int minutes = totalSeconds / 60;
			int seconds = totalSeconds % 60;
			waveText = Component.translatable("gui.resourcedefense.extractor.wave.active", minutes, String.format("%02d", seconds));
		} else {
			waveText = Component.translatable("gui.resourcedefense.extractor.wave.idle");
		}
		graphics.drawString(this.font, waveText, 8, 36, 0x404040, false);
		graphics.drawString(
			this.font,
			Component.translatable("gui.resourcedefense.extractor.power", this.menu.getMaxPoweredBlocks()),
			8,
			48,
			0x404040,
			false
		);
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		super.render(graphics, mouseX, mouseY, partialTick);
		this.renderTooltip(graphics, mouseX, mouseY);
	}
}
