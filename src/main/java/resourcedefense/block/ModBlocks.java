package resourcedefense.block;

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

public final class ModBlocks {
	public static final Block OAK_PLANK_NODE = new Block(
		BlockBehaviour.Properties.of()
			.mapColor(MapColor.WOOD)
			.strength(-1.0F, 3600000.0F)
			.sound(SoundType.WOOD)
			.noLootTable()
			.pushReaction(PushReaction.BLOCK)
	);

	public static final Block BASIC_EXTRACTOR = new ExtractorBlock(
		BlockBehaviour.Properties.of()
			.mapColor(MapColor.METAL)
			.strength(3.5F, 6.0F)
			.sound(SoundType.METAL)
			.requiresCorrectToolForDrops(),
		ExtractorTier.BASIC
	);

	public static final Block ADVANCED_EXTRACTOR = new ExtractorBlock(
		BlockBehaviour.Properties.of()
			.mapColor(MapColor.METAL)
			.strength(4.0F, 8.0F)
			.sound(SoundType.METAL)
			.requiresCorrectToolForDrops(),
		ExtractorTier.ADVANCED
	);

	public static final Block STONE_TURRET_BASE = new Block(
		BlockBehaviour.Properties.of()
			.mapColor(MapColor.STONE)
			.strength(1.5F, 6.0F)
			.sound(SoundType.STONE)
			.requiresCorrectToolForDrops()
	);

	public static final Block STONE_GUARD_BASE = new Block(
		BlockBehaviour.Properties.of()
			.mapColor(MapColor.STONE)
			.strength(1.5F, 6.0F)
			.sound(SoundType.STONE)
			.requiresCorrectToolForDrops()
	);

	private ModBlocks() {
	}

	public static void register() {
		registerBlock("oak_plank_node", OAK_PLANK_NODE);
		registerBlock("basic_extractor", BASIC_EXTRACTOR);
		registerBlock("advanced_extractor", ADVANCED_EXTRACTOR);
		registerBlock("stone_turret_base", STONE_TURRET_BASE);
		registerBlock("stone_guard_base", STONE_GUARD_BASE);
	}

	private static void registerBlock(String name, Block block) {
		Registry.register(BuiltInRegistries.BLOCK, ResourceDefense.id(name), block);
		Registry.register(BuiltInRegistries.ITEM, ResourceDefense.id(name), new BlockItem(block, new Item.Properties()));
	}
}
