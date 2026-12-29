package resourcedefense.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.level.Level;

public class GiantZombieEntity extends CombatUnit {
	public GiantZombieEntity(EntityType<? extends GiantZombieEntity> type, Level level) {
		super(type, level);
		this.configureEnemy(50.0F, 10.0F, 3.0, 1.0, 1.5, 1.75);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return createCombatAttributes(50.0, 1.75);
	}
}
