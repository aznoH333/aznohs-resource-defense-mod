package resourcedefense.item;

import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import resourcedefense.ResourceDefense;
import resourcedefense.block.ModBlocks;

public final class ModItemGroups {
	public static final CreativeModeTab MAIN = FabricItemGroup.builder()
		.icon(() -> new ItemStack(ModBlocks.BASIC_EXTRACTOR))
		.title(Component.translatable("itemGroup.resourcedefense"))
		.displayItems((params, output) -> {
			output.accept(ModBlocks.OAK_PLANK_NODE);
			output.accept(ModBlocks.BASIC_EXTRACTOR);
			output.accept(ModBlocks.ADVANCED_EXTRACTOR);
			output.accept(ModBlocks.STONE_TURRET_BASE);
			output.accept(ModBlocks.STONE_GUARD_BASE);
			output.accept(ModItems.RESOURCE_NODE_COMPASS);
		})
		.build();

	private ModItemGroups() {
	}

	public static void register() {
		Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, ResourceDefense.id("main"), MAIN);
	}
}
