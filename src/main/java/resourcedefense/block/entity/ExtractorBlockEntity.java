package resourcedefense.block.entity;

import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import resourcedefense.block.ExtractorBlock;
import resourcedefense.block.ModBlockEntities;
import resourcedefense.entity.ExtractionCoreEntity;
import resourcedefense.entity.ModEntities;
import resourcedefense.event.DefensePowerer;
import resourcedefense.event.ExtractionEventTracker;
import resourcedefense.event.ExtractionZone;
import resourcedefense.enemy.EnemyRoster;
import resourcedefense.event.EnemySpawner;
import resourcedefense.extractor.ExtractorTier;
import resourcedefense.menu.ExtractorMenu;
import resourcedefense.node.ResourceNodeType;

public class ExtractorBlockEntity extends BaseContainerBlockEntity {
	public static final int SLOT_COUNT = 9;

	public static final int DATA_WAVE_REMAINING = 0;
	public static final int DATA_WAVE_ACTIVE = 1;
	public static final int DATA_NODE_TYPE = 2;
	public static final int DATA_POS_X = 3;
	public static final int DATA_POS_Y = 4;
	public static final int DATA_POS_Z = 5;
	public static final int DATA_TIER = 6;
	public static final int DATA_MAX_POWERED = 7;
	public static final int DATA_CORE_HEALTH = 8;
	public static final int DATA_CORE_MAX_HEALTH = 9;
	public static final int DATA_COUNT = 10;

	private NonNullList<ItemStack> items = NonNullList.withSize(SLOT_COUNT, ItemStack.EMPTY);
	private int waveRemainingTicks;
	private boolean waveActive;
	private ResourceNodeType nodeType = ResourceNodeType.NONE;
	private int spawnCooldown;
	private int missingCoreTicks;
	private EnemyRoster eventRoster = new EnemyRoster();
	@Nullable
	private UUID coreId;

	private final ContainerData data = new ContainerData() {
		@Override
		public int get(int index) {
			return switch (index) {
				case DATA_WAVE_REMAINING -> ExtractorBlockEntity.this.waveRemainingTicks;
				case DATA_WAVE_ACTIVE -> ExtractorBlockEntity.this.waveActive ? 1 : 0;
				case DATA_NODE_TYPE -> ExtractorBlockEntity.this.nodeType.id();
				case DATA_POS_X -> ExtractorBlockEntity.this.worldPosition.getX();
				case DATA_POS_Y -> ExtractorBlockEntity.this.worldPosition.getY();
				case DATA_POS_Z -> ExtractorBlockEntity.this.worldPosition.getZ();
				case DATA_TIER -> ExtractorBlockEntity.this.getTier().id();
				case DATA_MAX_POWERED -> ExtractorBlockEntity.this.getTier().maxPoweredBlocks();
				case DATA_CORE_HEALTH -> ExtractorBlockEntity.this.syncedCoreHealth();
				case DATA_CORE_MAX_HEALTH -> ExtractorBlockEntity.this.syncedCoreMaxHealth();
				default -> 0;
			};
		}

		@Override
		public void set(int index, int value) {
			switch (index) {
				case DATA_WAVE_REMAINING -> ExtractorBlockEntity.this.waveRemainingTicks = value;
				case DATA_WAVE_ACTIVE -> ExtractorBlockEntity.this.waveActive = value != 0;
				case DATA_NODE_TYPE -> ExtractorBlockEntity.this.nodeType = ResourceNodeType.byId(value);
				default -> {
				}
			}
		}

		@Override
		public int getCount() {
			return DATA_COUNT;
		}
	};

	public ExtractorBlockEntity(BlockPos pos, BlockState state) {
		super(ModBlockEntities.EXTRACTOR, pos, state);
	}

	public static void serverTick(Level level, BlockPos pos, BlockState state, ExtractorBlockEntity extractor) {
		extractor.refreshBoundNode();
		if (!extractor.waveActive || !(level instanceof ServerLevel serverLevel)) {
			return;
		}

		if (!ExtractionEventTracker.isActive(serverLevel, pos) && extractor.coreId != null) {
			ExtractionEventTracker.start(serverLevel, pos, extractor.getTier(), extractor.coreId);
		}

		if (extractor.waveRemainingTicks > 0) {
			extractor.waveRemainingTicks--;
			extractor.setChanged();
		}
		extractor.syncCoreWaveTimer(serverLevel);

		if (!extractor.isCoreAlive(serverLevel)) {
			extractor.missingCoreTicks++;
			if (extractor.missingCoreTicks > 40) {
				extractor.failEvent();
			}
			return;
		}
		extractor.missingCoreTicks = 0;

		if (extractor.waveRemainingTicks > ExtractorTier.SPAWN_CUTOFF_TICKS) {
			extractor.spawnCooldown--;
			if (extractor.spawnCooldown <= 0) {
				int spawned = EnemySpawner.spawn(serverLevel, ExtractionZone.of(pos, extractor.getTier()), extractor.eventRoster);
				extractor.spawnCooldown = extractor.getTier().spawnIntervalTicks() * Math.max(1, spawned);
			}
		}

		if (extractor.waveRemainingTicks <= 0) {
			extractor.completeWave();
		}
	}

	public ExtractorTier getTier() {
		if (this.getBlockState().getBlock() instanceof ExtractorBlock extractorBlock) {
			return extractorBlock.tier();
		}
		return ExtractorTier.COPPER;
	}

	public ExtractionZone getZone() {
		return ExtractionZone.of(this.worldPosition, this.getTier());
	}

	public void refreshBoundNode() {
		if (this.level == null) {
			return;
		}

		ResourceNodeType found = ResourceNodeType.NONE;
		BlockPos.MutableBlockPos cursor = this.worldPosition.mutable();
		for (int y = this.worldPosition.getY() - 1; y >= this.level.getMinBuildHeight(); y--) {
			cursor.setY(y);
			ResourceNodeType type = ResourceNodeType.fromBlock(this.level.getBlockState(cursor).getBlock());
			if (type.isPresent()) {
				found = type;
				break;
			}
		}

		if (this.nodeType != found) {
			this.nodeType = found;
			this.setChanged();
		}
	}

	public boolean tryStartWave() {
		this.refreshBoundNode();
		if (this.waveActive || !this.nodeType.isPresent() || !(this.level instanceof ServerLevel serverLevel)) {
			return false;
		}

		ExtractionCoreEntity core = ModEntities.EXTRACTION_CORE.create(serverLevel);
		if (core == null) {
			return false;
		}

		ExtractorTier tier = this.getTier();
		core.bind(this.worldPosition, tier);
		core.moveTo(this.worldPosition.getX() + 0.5, this.worldPosition.getY() + 0.15, this.worldPosition.getZ() + 0.5, 0.0F, 0.0F);
		serverLevel.addFreshEntity(core);

		this.waveActive = true;
		this.waveRemainingTicks = tier.waveDurationTicks();
		this.spawnCooldown = 0;
		this.missingCoreTicks = 0;
		this.eventRoster = tier.enemyRoster().combine(this.nodeType.enemyRoster());
		this.coreId = core.getUUID();
		core.setWaveRemainingTicks(this.waveRemainingTicks);
		ExtractionEventTracker.start(serverLevel, this.worldPosition, tier, core.getUUID());
		DefensePowerer.powerBases(serverLevel, this.worldPosition, tier);
		this.setChanged();
		return true;
	}

	public void failEvent() {
		if (!this.waveActive) {
			return;
		}
		this.waveActive = false;
		this.waveRemainingTicks = 0;
		this.coreId = null;
		if (this.level instanceof ServerLevel serverLevel) {
			ExtractionEventTracker.stop(serverLevel, this.worldPosition);
		}
		this.setChanged();
	}

	private void completeWave() {
		this.waveActive = false;
		this.waveRemainingTicks = 0;
		this.refreshBoundNode();

		if (this.level instanceof ServerLevel serverLevel) {
			ExtractionEventTracker.stop(serverLevel, this.worldPosition);
		}
		this.coreId = null;

		if (this.nodeType.isPresent() && this.level != null) {
			this.insertPayout(this.nodeType.baseYield() * this.getTier().yieldMultiplier());
		}

		this.setChanged();
	}

	private int syncedCoreHealth() {
		ExtractionCoreEntity core = this.findCore();
		if (core != null) {
			return Math.max(0, Math.round(core.getHealth()));
		}
		return Math.round(this.getTier().coreHealth());
	}

	private int syncedCoreMaxHealth() {
		ExtractionCoreEntity core = this.findCore();
		if (core != null) {
			return Math.max(1, Math.round(core.getMaxHealth()));
		}
		return Math.max(1, Math.round(this.getTier().coreHealth()));
	}

	@Nullable
	private ExtractionCoreEntity findCore() {
		if (this.coreId == null || !(this.level instanceof ServerLevel serverLevel)) {
			return null;
		}
		Entity entity = serverLevel.getEntity(this.coreId);
		return entity instanceof ExtractionCoreEntity core && core.isAlive() ? core : null;
	}

	private boolean isCoreAlive(ServerLevel level) {
		if (this.coreId == null) {
			return false;
		}
		Entity entity = level.getEntity(this.coreId);
		return entity instanceof ExtractionCoreEntity core && core.isAlive();
	}

	private void syncCoreWaveTimer(ServerLevel level) {
		if (this.coreId == null) {
			return;
		}
		Entity entity = level.getEntity(this.coreId);
		if (entity instanceof ExtractionCoreEntity core) {
			core.setWaveRemainingTicks(this.waveRemainingTicks);
		}
	}

	private void insertPayout(int count) {
		Item item = this.nodeType.harvestItem();
		if (item == null || count <= 0) {
			return;
		}
		int remaining = count;
		int maxStack = new ItemStack(item).getMaxStackSize();
		while (remaining > 0) {
			int stackSize = Math.min(remaining, maxStack);
			this.insertOrDrop(new ItemStack(item, stackSize));
			remaining -= stackSize;
		}
	}

	private void insertOrDrop(ItemStack stack) {
		ItemStack remaining = stack.copy();
		for (int slot = 0; slot < this.items.size() && !remaining.isEmpty(); slot++) {
			ItemStack existing = this.items.get(slot);
			if (existing.isEmpty()) {
				int toMove = Math.min(remaining.getCount(), remaining.getMaxStackSize());
				this.items.set(slot, remaining.split(toMove));
			} else if (ItemStack.isSameItemSameComponents(existing, remaining)) {
				int space = existing.getMaxStackSize() - existing.getCount();
				if (space > 0) {
					int toMove = Math.min(space, remaining.getCount());
					existing.grow(toMove);
					remaining.shrink(toMove);
				}
			}
		}

		if (!remaining.isEmpty() && this.level != null) {
			Containers.dropItemStack(this.level, this.worldPosition.getX() + 0.5, this.worldPosition.getY() + 1.0, this.worldPosition.getZ() + 0.5, remaining);
		}
	}

	public boolean isWaveActive() {
		return this.waveActive;
	}

	public ResourceNodeType getNodeType() {
		return this.nodeType;
	}

	public ContainerData getContainerData() {
		return this.data;
	}

	@Override
	protected Component getDefaultName() {
		return this.getBlockState().getBlock().getName();
	}

	@Override
	protected NonNullList<ItemStack> getItems() {
		return this.items;
	}

	@Override
	protected void setItems(NonNullList<ItemStack> items) {
		this.items = items;
	}

	@Override
	protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
		this.refreshBoundNode();
		return new ExtractorMenu(containerId, inventory, this, this.data);
	}

	@Override
	public int getContainerSize() {
		return SLOT_COUNT;
	}

	@Override
	public boolean canPlaceItem(int slot, ItemStack stack) {
		return false;
	}

	@Override
	protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.saveAdditional(tag, registries);
		ContainerHelper.saveAllItems(tag, this.items, registries);
		tag.putInt("WaveRemainingTicks", this.waveRemainingTicks);
		tag.putBoolean("WaveActive", this.waveActive);
		tag.putInt("NodeType", this.nodeType.id());
		tag.putInt("SpawnCooldown", this.spawnCooldown);
		CompoundTag rosterTag = new CompoundTag();
		this.eventRoster.save(rosterTag);
		tag.put("EventRoster", rosterTag);
		if (this.coreId != null) {
			tag.putUUID("CoreId", this.coreId);
		}
	}

	@Override
	protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.loadAdditional(tag, registries);
		this.items = NonNullList.withSize(this.getContainerSize(), ItemStack.EMPTY);
		ContainerHelper.loadAllItems(tag, this.items, registries);
		this.waveRemainingTicks = tag.getInt("WaveRemainingTicks");
		this.waveActive = tag.getBoolean("WaveActive");
		this.nodeType = ResourceNodeType.byId(tag.getInt("NodeType"));
		this.spawnCooldown = tag.getInt("SpawnCooldown");
		this.eventRoster = tag.contains("EventRoster")
			? EnemyRoster.load(tag.getCompound("EventRoster"))
			: this.getTier().enemyRoster().combine(this.nodeType.enemyRoster());
		this.coreId = tag.hasUUID("CoreId") ? tag.getUUID("CoreId") : null;
	}
}
