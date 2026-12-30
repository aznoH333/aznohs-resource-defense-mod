package resourcedefense.entity;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.level.Level;

public class SmallZombieEntity extends CombatUnit {
	public SmallZombieEntity(EntityType<? extends SmallZombieEntity> type, Level level) {
		super(type, level);
		this.configureEnemy(10.0F, 4.0F, 0.0, 1.0, 1.0, 2.0);
		this.hurtSound = SoundEvents.ZOMBIE_HURT;
	}

	public static AttributeSupplier.Builder createAttributes() {
		return createCombatAttributes(10.0, 2.0);
	}
}
