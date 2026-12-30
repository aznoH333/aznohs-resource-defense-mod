package resourcedefense.entity;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.level.Level;

public class SpiderEntity extends CombatUnit {
	public SpiderEntity(EntityType<? extends SpiderEntity> type, Level level) {
		super(type, level);
		this.configureEnemy(3.0F, 1.0F, 0.0, 1.0, 4.0, 4.0);
		this.hurtSound = SoundEvents.SPIDER_HURT;
	}

	public static AttributeSupplier.Builder createAttributes() {
		return createCombatAttributes(3.0, 4.0);
	}
}
