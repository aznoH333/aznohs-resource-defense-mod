package resourcedefense.block;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import resourcedefense.ResourceDefense;
import resourcedefense.extractor.ExtractorTier;
import resourcedefense.turret.TurretKind;
import resourcedefense.turret.TurretTier;

public final class ModBlocks {
	public static final Block COBBLESTONE_NODE = nodeBlock(MapColor.STONE, SoundType.STONE);
	public static final Block COPPER_ORE_NODE = nodeBlock(MapColor.STONE, SoundType.STONE);
	public static final Block COAL_NODE = nodeBlock(MapColor.STONE, SoundType.STONE);
	public static final Block IRON_ORE_NODE = nodeBlock(MapColor.STONE, SoundType.STONE);
	public static final Block CLAY_NODE = nodeBlock(MapColor.CLAY, SoundType.GRAVEL);
	public static final Block SAND_NODE = nodeBlock(MapColor.SAND, SoundType.SAND);
	public static final Block GRAVEL_NODE = nodeBlock(MapColor.STONE, SoundType.GRAVEL);
	public static final Block REDSTONE_NODE = nodeBlock(MapColor.STONE, SoundType.STONE);
	public static final Block GOLD_NODE = nodeBlock(MapColor.STONE, SoundType.STONE);
	public static final Block DIAMOND_NODE = nodeBlock(MapColor.STONE, SoundType.STONE);
	public static final Block NETHERRACK_NODE = nodeBlock(MapColor.NETHER, SoundType.NETHERRACK);
	public static final Block NETHER_GOLD_NODE = nodeBlock(MapColor.NETHER, SoundType.NETHER_GOLD_ORE);
	public static final Block QUARTZ_NODE = nodeBlock(MapColor.NETHER, SoundType.NETHER_ORE);
	public static final Block GLOWSTONE_NODE = nodeBlock(MapColor.COLOR_YELLOW, SoundType.GLASS);
	public static final Block NETHERITE_NODE = nodeBlock(MapColor.NETHER, SoundType.ANCIENT_DEBRIS);

	public static final ExtractorBlock COPPER_EXTRACTOR = extractorBlock(ExtractorTier.COPPER);
	public static final ExtractorBlock IRON_EXTRACTOR = extractorBlock(ExtractorTier.IRON);
	public static final ExtractorBlock GOLD_EXTRACTOR = extractorBlock(ExtractorTier.GOLD);
	public static final ExtractorBlock DIAMOND_EXTRACTOR = extractorBlock(ExtractorTier.DIAMOND);

	public static final List<Block> NODES = List.of(
		COBBLESTONE_NODE, COPPER_ORE_NODE, COAL_NODE, IRON_ORE_NODE,
		CLAY_NODE, SAND_NODE, GRAVEL_NODE, REDSTONE_NODE, GOLD_NODE, DIAMOND_NODE,
		NETHERRACK_NODE, NETHER_GOLD_NODE, QUARTZ_NODE, GLOWSTONE_NODE, NETHERITE_NODE
	);
	public static final List<ExtractorBlock> EXTRACTORS = List.of(COPPER_EXTRACTOR, IRON_EXTRACTOR, GOLD_EXTRACTOR, DIAMOND_EXTRACTOR);
	public static final List<TurretBaseBlock> TURRET_BASES = new ArrayList<>();
	public static final List<GuardianBaseBlock> GUARDIAN_BASES = new ArrayList<>();

	private ModBlocks() {
	}

	public static void register() {
		registerBlock("cobblestone_node", COBBLESTONE_NODE);
		registerBlock("copper_ore_node", COPPER_ORE_NODE);
		registerBlock("coal_node", COAL_NODE);
		registerBlock("iron_ore_node", IRON_ORE_NODE);
		registerBlock("clay_node", CLAY_NODE);
		registerBlock("sand_node", SAND_NODE);
		registerBlock("gravel_node", GRAVEL_NODE);
		registerBlock("redstone_node", REDSTONE_NODE);
		registerBlock("gold_node", GOLD_NODE);
		registerBlock("diamond_node", DIAMOND_NODE);
		registerBlock("netherrack_node", NETHERRACK_NODE);
		registerBlock("nether_gold_node", NETHER_GOLD_NODE);
		registerBlock("quartz_node", QUARTZ_NODE);
		registerBlock("glowstone_node", GLOWSTONE_NODE);
		registerBlock("netherite_node", NETHERITE_NODE);
		for (ExtractorBlock extractor : EXTRACTORS) {
			registerBlock(extractorId(extractor.tier()), extractor);
		}
		for (TurretKind kind : TurretKind.values()) {
			for (TurretTier tier : TurretTier.values()) {
				TurretBaseBlock base = new TurretBaseBlock(
					defenseBaseProperties(),
					kind,
					tier
				);
				TURRET_BASES.add(base);
				registerBlock(baseId(kind, tier), base);
			}
		}
		for (TurretTier tier : TurretTier.values()) {
			GuardianBaseBlock base = new GuardianBaseBlock(defenseBaseProperties(), tier);
			GUARDIAN_BASES.add(base);
			registerBlock(guardianBaseId(tier), base);
		}
	}

	public static String extractorId(ExtractorTier tier) {
		return tier.getSerializedName() + "_extractor";
	}

	public static String baseId(TurretKind kind, TurretTier tier) {
		return tier.id() + "_" + kind.id() + "_base";
	}

	public static String guardianBaseId(TurretTier tier) {
		return tier.id() + "_guardian_base";
	}

	public static boolean isExtractor(Block block) {
		return block instanceof ExtractorBlock;
	}

	public static boolean isNode(Block block) {
		return NODES.contains(block);
	}

	public static boolean isTurretBase(Block block) {
		return block instanceof TurretBaseBlock;
	}

	public static boolean isGuardianBase(Block block) {
		return block instanceof GuardianBaseBlock;
	}

	private static ExtractorBlock extractorBlock(ExtractorTier tier) {
		return new ExtractorBlock(
			BlockBehaviour.Properties.of()
				.mapColor(MapColor.METAL)
				.strength(3.5F + tier.id() * 0.5F, 6.0F + tier.id())
				.sound(SoundType.METAL)
				.requiresCorrectToolForDrops(),
			tier
		);
	}

	private static Block nodeBlock(MapColor color, SoundType sound) {
		return new Block(
			BlockBehaviour.Properties.of()
				.mapColor(color)
				.strength(-1.0F, 3600000.0F)
				.sound(sound)
				.noLootTable()
				.pushReaction(PushReaction.BLOCK)
		);
	}

	private static BlockBehaviour.Properties defenseBaseProperties() {
		return BlockBehaviour.Properties.of()
			.mapColor(MapColor.METAL)
			.strength(1.5F, 6.0F)
			.sound(SoundType.METAL)
			.requiresCorrectToolForDrops();
	}

	private static void registerBlock(String name, Block block) {
		Registry.register(BuiltInRegistries.BLOCK, ResourceDefense.id(name), block);
		Registry.register(BuiltInRegistries.ITEM, ResourceDefense.id(name), new BlockItem(block, new Item.Properties()));
	}
}
