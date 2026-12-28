package resourcedefense.menu;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import resourcedefense.ResourceDefense;

public final class ModMenus {
	public static final MenuType<ExtractorMenu> EXTRACTOR = Registry.register(
		BuiltInRegistries.MENU,
		ResourceDefense.id("extractor"),
		new MenuType<>(ExtractorMenu::new, FeatureFlags.VANILLA_SET)
	);

	private ModMenus() {
	}

	public static void register() {
		// Trigger class loading so the type is registered.
	}
}
