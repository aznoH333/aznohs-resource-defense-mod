package resourcedefense.entity;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.level.Level;

public class WizardEntity extends CombatUnit {
	public WizardEntity(EntityType<? extends WizardEntity> type, Level level) {
		super(type, level);
		this.configureEnemy(15.0F, 8.0F, 2.0, 4.0, 1.5, 2.0);
		this.explodeSound = true;
	}

	public static AttributeSupplier.Builder createAttributes() {
		return createCombatAttributes(15.0, 2.0);
	}

	@Override
	protected void playAttackSound() {
		this.playSound(SoundEvents.FIRECHARGE_USE, 1.0F, 1.0F / (this.random.nextFloat() * 0.4F + 0.8F));
	}
}
