package resourcedefense.node;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.Nullable;
import resourcedefense.block.ModBlocks;
import resourcedefense.enemy.EnemyRoster;

public enum ResourceNodeType {
	NONE(0, null, null, null, 0, 0xFFFFFFFF, new EnemyRoster()),
	OAK_PLANKS(1, ModBlocks.OAK_PLANK_NODE, Items.OAK_PLANKS, "oak_planks", 64, 0xFFC48A3A, new EnemyRoster(1.0F, 1.0F, 0.0F, 0.0F));

	private final int id;
	@Nullable
	private final Block nodeBlock;
	@Nullable
	private final Item harvestItem;
	@Nullable
	private final String translationSuffix;
	private final int baseYield;
	private final int particleColor;
	private final EnemyRoster enemyRoster;

	ResourceNodeType(
		int id,
		@Nullable Block nodeBlock,
		@Nullable Item harvestItem,
		@Nullable String translationSuffix,
		int baseYield,
		int particleColor,
		EnemyRoster enemyRoster
	) {
		this.id = id;
		this.nodeBlock = nodeBlock;
		this.harvestItem = harvestItem;
		this.translationSuffix = translationSuffix;
		this.baseYield = baseYield;
		this.particleColor = particleColor;
		this.enemyRoster = enemyRoster;
	}

	public int id() {
		return this.id;
	}

	public boolean isPresent() {
		return this != NONE;
	}

	public int baseYield() {
		return this.baseYield;
	}

	public int particleColor() {
		return this.particleColor;
	}

	public EnemyRoster enemyRoster() {
		return this.enemyRoster;
	}

	@Nullable
	public Block nodeBlock() {
		return this.nodeBlock;
	}

	@Nullable
	public Item harvestItem() {
		return this.harvestItem;
	}

	public ItemStack createHarvestStack(int count) {
		if (this.harvestItem == null) {
			return ItemStack.EMPTY;
		}
		return new ItemStack(this.harvestItem, count);
	}

	public Component displayName() {
		if (this.translationSuffix == null) {
			return Component.translatable("gui.resourcedefense.extractor.node.none");
		}
		return Component.translatable("gui.resourcedefense.extractor.node." + this.translationSuffix);
	}

	public static ResourceNodeType byId(int id) {
		for (ResourceNodeType type : values()) {
			if (type.id == id) {
				return type;
			}
		}
		return NONE;
	}

	public static ResourceNodeType fromBlock(Block block) {
		for (ResourceNodeType type : values()) {
			if (type.nodeBlock == block) {
				return type;
			}
		}
		return NONE;
	}

	public static ResourceNodeType[] selectable() {
		return new ResourceNodeType[] { OAK_PLANKS };
	}
}
