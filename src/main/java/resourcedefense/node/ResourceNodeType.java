package resourcedefense.node;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.Nullable;
import resourcedefense.block.ModBlocks;
import resourcedefense.enemy.EnemyKind;
import resourcedefense.enemy.EnemyRoster;

public enum ResourceNodeType {
	NONE(0, null, null, null, 0, 0xFFFFFFFF, new EnemyRoster(), false, 0),
	COBBLESTONE(1, ModBlocks.COBBLESTONE_NODE, Items.COBBLESTONE, "cobblestone", 64, 0xFF7F7F7F, new EnemyRoster(1.0F, 1.0F, 0.0F, 0.0F).with(EnemyKind.SPIDER, 1.0F), false, 8),
	COPPER_ORE(2, ModBlocks.COPPER_ORE_NODE, Items.RAW_COPPER, "copper_ore", 16, 0xFFE0774A, new EnemyRoster(0.0F, 2.0F, 1.0F, 0.0F).with(EnemyKind.SPIDER, 2.0F).with(EnemyKind.SKELETON_KNIGHT, 1.0F), false, 4),
	COAL(3, ModBlocks.COAL_NODE, Items.COAL, "coal", 16, 0xFF2F2F2F, new EnemyRoster(3.0F, 0.0F, 0.0F, 0.0F).with(EnemyKind.SPIDER, 2.0F), false, 5),
	IRON_ORE(4, ModBlocks.IRON_ORE_NODE, Items.RAW_IRON, "iron_ore", 8, 0xFFD8D8D8, new EnemyRoster(4.0F, 0.0F, 2.0F, 1.0F).with(EnemyKind.SKELETON_KNIGHT, 1.0F).with(EnemyKind.GIANT_SPIDER, 1.0F), false, 3),
	CLAY(5, ModBlocks.CLAY_NODE, Items.CLAY_BALL, "clay", 32, 0xFF9A9A9A, new EnemyRoster(2.0F, 1.0F, 0.0F, 0.0F).with(EnemyKind.SPIDER, 1.0F), false, 5),
	SAND(6, ModBlocks.SAND_NODE, Items.SAND, "sand", 64, 0xFFD8C48A, new EnemyRoster(1.0F, 1.0F, 0.0F, 0.0F).with(EnemyKind.SPIDER, 1.0F), false, 6),
	GRAVEL(7, ModBlocks.GRAVEL_NODE, Items.GRAVEL, "gravel", 64, 0xFF7A7A7A, new EnemyRoster(2.0F, 0.0F, 0.0F, 0.0F).with(EnemyKind.SPIDER, 1.0F), false, 6),
	REDSTONE(8, ModBlocks.REDSTONE_NODE, Items.REDSTONE, "redstone", 16, 0xFFAA0000, new EnemyRoster(2.0F, 3.0F, 0.0F, 0.0F).with(EnemyKind.SPIDER, 2.0F).with(EnemyKind.SKELETON_KNIGHT, 1.0F), false, 4),
	GOLD(9, ModBlocks.GOLD_NODE, Items.RAW_GOLD, "gold", 8, 0xFFFCEE4B, new EnemyRoster(0.0F, 1.0F, 2.0F, 1.0F).with(EnemyKind.GIANT_SPIDER, 1.0F).with(EnemyKind.GIANT_ARCHER, 1.0F), false, 2),
	DIAMOND(10, ModBlocks.DIAMOND_NODE, Items.DIAMOND, "diamond", 4, 0xFF4AEDD9, new EnemyRoster(0.0F, 0.0F, 3.0F, 2.0F).with(EnemyKind.GIANT_SPIDER, 1.0F).with(EnemyKind.GIANT_ARCHER, 1.0F).with(EnemyKind.MORTAR_CREEPER, 1.0F), false, 1),
	NETHERRACK(11, ModBlocks.NETHERRACK_NODE, Items.NETHERRACK, "netherrack", 64, 0xFF6B2B2B, new EnemyRoster(2.0F, 1.0F, 0.0F, 0.0F).with(EnemyKind.SPIDER, 1.0F), true, 8),
	NETHER_GOLD(12, ModBlocks.NETHER_GOLD_NODE, Items.GOLD_NUGGET, "nether_gold", 16, 0xFFFCEE4B, new EnemyRoster(0.0F, 1.0F, 2.0F, 2.0F).with(EnemyKind.GIANT_SPIDER, 1.0F).with(EnemyKind.SKELETON_KNIGHT, 1.0F), true, 3),
	QUARTZ(13, ModBlocks.QUARTZ_NODE, Items.QUARTZ, "quartz", 16, 0xFFE8E0D5, new EnemyRoster(0.0F, 2.0F, 1.0F, 0.0F).with(EnemyKind.SPIDER, 2.0F).with(EnemyKind.SKELETON_KNIGHT, 1.0F), true, 4),
	GLOWSTONE(14, ModBlocks.GLOWSTONE_NODE, Items.GLOWSTONE_DUST, "glowstone", 16, 0xFFFFBC5E, new EnemyRoster(0.0F, 2.0F, 0.0F, 2.0F).with(EnemyKind.GIANT_ARCHER, 1.0F).with(EnemyKind.SKELETON_KNIGHT, 1.0F), true, 3),
	NETHERITE(15, ModBlocks.NETHERITE_NODE, Items.NETHERITE_SCRAP, "netherite", 2, 0xFF4A3B32, new EnemyRoster(0.0F, 0.0F, 4.0F, 4.0F).with(EnemyKind.GIANT_SPIDER, 1.0F).with(EnemyKind.GIANT_ARCHER, 1.0F).with(EnemyKind.MORTAR_CREEPER, 1.0F), true, 1);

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
	private final boolean nether;
	private final int spawnWeight;

	ResourceNodeType(
		int id,
		@Nullable Block nodeBlock,
		@Nullable Item harvestItem,
		@Nullable String translationSuffix,
		int baseYield,
		int particleColor,
		EnemyRoster enemyRoster,
		boolean nether,
		int spawnWeight
	) {
		this.id = id;
		this.nodeBlock = nodeBlock;
		this.harvestItem = harvestItem;
		this.translationSuffix = translationSuffix;
		this.baseYield = baseYield;
		this.particleColor = particleColor;
		this.enemyRoster = enemyRoster;
		this.nether = nether;
		this.spawnWeight = spawnWeight;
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

	public boolean nether() {
		return this.nether;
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
		List<ResourceNodeType> types = new ArrayList<>();
		for (ResourceNodeType type : values()) {
			if (type.isPresent()) {
				types.add(type);
			}
		}
		return types.toArray(ResourceNodeType[]::new);
	}

	public static ResourceNodeType randomPresent(RandomSource random, boolean nether) {
		List<ResourceNodeType> types = new ArrayList<>();
		int total = 0;
		for (ResourceNodeType type : values()) {
			if (type.isPresent() && type.nether == nether) {
				types.add(type);
				total += type.spawnWeight;
			}
		}
		if (types.isEmpty() || total <= 0) {
			return NONE;
		}
		int rolled = random.nextInt(total);
		for (ResourceNodeType type : types) {
			rolled -= type.spawnWeight;
			if (rolled < 0) {
				return type;
			}
		}
		return types.getLast();
	}
}
