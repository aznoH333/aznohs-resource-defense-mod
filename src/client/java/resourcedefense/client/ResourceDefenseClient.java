package resourcedefense.client;

import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.item.CompassItemPropertyFunction;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.component.LodestoneTracker;
import resourcedefense.client.entity.ModEntityRenderers;
import resourcedefense.client.screen.ExtractorScreen;
import resourcedefense.client.screen.ResourceNodeCompassScreen;
import resourcedefense.item.ModItems;
import resourcedefense.item.ResourceNodeCompassItem;
import resourcedefense.menu.ModMenus;

public class ResourceDefenseClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		MenuScreens.register(ModMenus.EXTRACTOR, ExtractorScreen::new);
		ModEntityRenderers.register();
		ZonePreviewRenderer.register();
		TurretRangeRenderer.register();
		ExtractorHealthHud.register();
		NodeProximityParticles.register();
		ResourceNodeCompassItem.openScreen = hand -> Minecraft.getInstance().setScreen(new ResourceNodeCompassScreen(hand));
		ItemProperties.register(
			ModItems.RESOURCE_NODE_COMPASS,
			ResourceLocation.withDefaultNamespace("angle"),
			new CompassItemPropertyFunction((level, stack, entity) -> {
				LodestoneTracker tracker = stack.get(DataComponents.LODESTONE_TRACKER);
				return tracker == null ? null : tracker.target().orElse(null);
			})
		);
	}
}
