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
		.icon(() -> new ItemStack(ModBlocks.EXTRACTORS.getFirst()))
		.title(Component.translatable("itemGroup.resourcedefense"))
		.displayItems((params, output) -> {
			for (var node : ModBlocks.NODES) {
				output.accept(node);
			}
			for (var extractor : ModBlocks.EXTRACTORS) {
				output.accept(extractor);
			}
			for (var base : ModBlocks.TURRET_BASES) {
				output.accept(base);
			}
			for (var base : ModBlocks.GUARDIAN_BASES) {
				output.accept(base);
			}
			output.accept(ModItems.RESOURCE_NODE_COMPASS);
		})
		.build();

	private ModItemGroups() {
	}

	public static void register() {
		Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, ResourceDefense.id("main"), MAIN);
	}
}
