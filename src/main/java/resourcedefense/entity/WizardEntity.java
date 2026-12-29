package resourcedefense.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.level.Level;

public class WizardEntity extends CombatUnit {
	public WizardEntity(EntityType<? extends WizardEntity> type, Level level) {
		super(type, level);
		this.configureEnemy(15.0F, 10.0F, 2.0, 3.0, 1.5, 2.0);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return createCombatAttributes(15.0, 2.0);
	}
}
