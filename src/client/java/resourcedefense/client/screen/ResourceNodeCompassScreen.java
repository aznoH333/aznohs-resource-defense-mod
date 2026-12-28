package resourcedefense.client.screen;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import resourcedefense.item.ResourceNodeCompassItem;
import resourcedefense.network.SetCompassNodeTypePayload;
import resourcedefense.node.ResourceNodeType;

public class ResourceNodeCompassScreen extends Screen {
	private final InteractionHand hand;

	public ResourceNodeCompassScreen(InteractionHand hand) {
		super(Component.translatable("gui.resourcedefense.compass.title"));
		this.hand = hand;
	}

	@Override
	protected void init() {
		int centerX = this.width / 2;
		int y = this.height / 2 - 30;
		this.addRenderableWidget(
			Button.builder(ResourceNodeType.NONE.displayName(), button -> this.select(ResourceNodeType.NONE))
				.bounds(centerX - 75, y, 150, 20)
				.build()
		);
		y += 24;
		for (ResourceNodeType type : ResourceNodeType.selectable()) {
			ResourceNodeType selected = type;
			this.addRenderableWidget(
				Button.builder(selected.displayName(), button -> this.select(selected))
					.bounds(centerX - 75, y, 150, 20)
					.build()
			);
			y += 24;
		}
		this.addRenderableWidget(
			Button.builder(Component.translatable("gui.done"), button -> this.onClose())
				.bounds(centerX - 75, y + 8, 150, 20)
				.build()
		);
	}

	private void select(ResourceNodeType type) {
		ClientPlayNetworking.send(new SetCompassNodeTypePayload(this.hand == InteractionHand.OFF_HAND ? 1 : 0, type.id()));
		if (this.minecraft != null && this.minecraft.player != null) {
			ItemStack stack = this.minecraft.player.getItemInHand(this.hand);
			if (stack.getItem() instanceof ResourceNodeCompassItem) {
				ResourceNodeCompassItem.setNodeType(stack, type);
			}
		}
		this.onClose();
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		super.render(graphics, mouseX, mouseY, partialTick);
		graphics.drawCenteredString(this.font, this.title, this.width / 2, this.height / 2 - 52, 0xFFFFFF);
		if (this.minecraft != null && this.minecraft.player != null) {
			ItemStack stack = this.minecraft.player.getItemInHand(this.hand);
			graphics.drawCenteredString(
				this.font,
				Component.translatable("gui.resourcedefense.compass.type", ResourceNodeCompassItem.getNodeType(stack).displayName()),
				this.width / 2,
				this.height / 2 - 40,
				0xA0A0A0
			);
		}
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
