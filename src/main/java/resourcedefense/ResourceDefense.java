package resourcedefense;

import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import resourcedefense.block.ModBlockEntities;
import resourcedefense.block.ModBlocks;
import resourcedefense.entity.ModEntities;
import resourcedefense.event.ExtractionZoneProtection;
import resourcedefense.item.ModItemGroups;
import resourcedefense.item.ModItems;
import resourcedefense.menu.ModMenus;
import resourcedefense.network.ModNetworking;
import resourcedefense.worldgen.ModWorldgen;

public class ResourceDefense implements ModInitializer {
	public static final String MOD_ID = "resourcedefense";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		ModBlocks.register();
		ModItems.register();
		ModBlockEntities.register();
		ModMenus.register();
		ModEntities.register();
		ModItemGroups.register();
		ModWorldgen.register();
		ModNetworking.register();
		ExtractionZoneProtection.register();

		LOGGER.info("Resource Defense loaded");
	}

	public static ResourceLocation id(String path) {
		return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
	}
}
