package resourcedefense.menu;

import net.minecraft.core.BlockPos;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import resourcedefense.block.entity.ExtractorBlockEntity;
import resourcedefense.enemy.EnemyRoster;
import resourcedefense.extractor.ExtractorTier;
import resourcedefense.node.ResourceNodeType;

public class ExtractorMenu extends AbstractContainerMenu {
	public static final int ACTIVATE_BUTTON_ID = 0;
	public static final int OUTPUT_SLOT_Y = 128;
	public static final int PLAYER_INV_Y = 168;
	public static final int HOTBAR_Y = 226;
	private static final int EXTRACTOR_SLOT_COUNT = ExtractorBlockEntity.SLOT_COUNT;

	private final Container container;
	private final ContainerData data;

	public ExtractorMenu(int containerId, Inventory playerInventory) {
		this(containerId, playerInventory, new SimpleContainer(EXTRACTOR_SLOT_COUNT), new SimpleContainerData(ExtractorBlockEntity.DATA_COUNT));
	}

	public ExtractorMenu(int containerId, Inventory playerInventory, Container container, ContainerData data) {
		super(ModMenus.EXTRACTOR, containerId);
		checkContainerSize(container, EXTRACTOR_SLOT_COUNT);
		checkContainerDataCount(data, ExtractorBlockEntity.DATA_COUNT);
		this.container = container;
		this.data = data;
		container.startOpen(playerInventory.player);

		for (int slot = 0; slot < EXTRACTOR_SLOT_COUNT; slot++) {
			this.addSlot(new OutputSlot(container, slot, 8 + slot * 18, OUTPUT_SLOT_Y));
		}

		for (int row = 0; row < 3; row++) {
			for (int col = 0; col < 9; col++) {
				this.addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, PLAYER_INV_Y + row * 18));
			}
		}

		for (int col = 0; col < 9; col++) {
			this.addSlot(new Slot(playerInventory, col, 8 + col * 18, HOTBAR_Y));
		}

		this.addDataSlots(data);
	}

	public int getWaveRemainingTicks() {
		return this.data.get(ExtractorBlockEntity.DATA_WAVE_REMAINING);
	}

	public boolean isWaveActive() {
		return this.data.get(ExtractorBlockEntity.DATA_WAVE_ACTIVE) != 0;
	}

	public ResourceNodeType getNodeType() {
		return ResourceNodeType.byId(this.data.get(ExtractorBlockEntity.DATA_NODE_TYPE));
	}

	public BlockPos getExtractorPos() {
		return new BlockPos(
			this.data.get(ExtractorBlockEntity.DATA_POS_X),
			this.data.get(ExtractorBlockEntity.DATA_POS_Y),
			this.data.get(ExtractorBlockEntity.DATA_POS_Z)
		);
	}

	public ExtractorTier getTier() {
		return ExtractorTier.byId(this.data.get(ExtractorBlockEntity.DATA_TIER));
	}

	public int getMaxPoweredBlocks() {
		return this.data.get(ExtractorBlockEntity.DATA_MAX_POWERED);
	}

	public int getCoreHealth() {
		return this.data.get(ExtractorBlockEntity.DATA_CORE_HEALTH);
	}

	public int getCoreMaxHealth() {
		return this.data.get(ExtractorBlockEntity.DATA_CORE_MAX_HEALTH);
	}

	public EnemyRoster getEventRoster() {
		return this.getTier().enemyRoster().combine(this.getNodeType().enemyRoster());
	}

	public boolean canActivate() {
		return this.getNodeType().isPresent() && !this.isWaveActive();
	}

	@Override
	public boolean clickMenuButton(Player player, int id) {
		if (id != ACTIVATE_BUTTON_ID) {
			return false;
		}
		if (this.container instanceof ExtractorBlockEntity extractor) {
			return extractor.tryStartWave();
		}
		return false;
	}

	@Override
	public ItemStack quickMoveStack(Player player, int index) {
		ItemStack result = ItemStack.EMPTY;
		Slot slot = this.slots.get(index);
		if (slot.hasItem()) {
			ItemStack stack = slot.getItem();
			result = stack.copy();
			if (index < EXTRACTOR_SLOT_COUNT) {
				if (!this.moveItemStackTo(stack, EXTRACTOR_SLOT_COUNT, this.slots.size(), true)) {
					return ItemStack.EMPTY;
				}
			} else if (!this.moveItemStackTo(stack, 0, EXTRACTOR_SLOT_COUNT, false)) {
				return ItemStack.EMPTY;
			}

			if (stack.isEmpty()) {
				slot.setByPlayer(ItemStack.EMPTY);
			} else {
				slot.setChanged();
			}
		}
		return result;
	}

	@Override
	public boolean stillValid(Player player) {
		return this.container.stillValid(player);
	}

	@Override
	public void removed(Player player) {
		super.removed(player);
		this.container.stopOpen(player);
	}

	private static class OutputSlot extends Slot {
		public OutputSlot(Container container, int slot, int x, int y) {
			super(container, slot, x, y);
		}

		@Override
		public boolean mayPlace(ItemStack stack) {
			return false;
		}
	}
}
