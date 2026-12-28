package resourcedefense.item;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import resourcedefense.ResourceDefense;

public final class ModItems {
	public static final Item RESOURCE_NODE_COMPASS = new ResourceNodeCompassItem(new Item.Properties().stacksTo(1));

	private ModItems() {
	}

	public static void register() {
		Registry.register(BuiltInRegistries.ITEM, ResourceDefense.id("resource_node_compass"), RESOURCE_NODE_COMPASS);
	}
}
