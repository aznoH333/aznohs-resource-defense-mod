package resourcedefense.entity;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.level.Level;

public class MortarCreeperEntity extends CombatUnit {
	public MortarCreeperEntity(EntityType<? extends MortarCreeperEntity> type, Level level) {
		super(type, level);
		this.configureEnemy(60.0F, 6.0F, 6.0, 20.0, 0.25, 0.4);
		this.minimumRange = 4.0;
		this.fireInArch = true;
		this.projectileSpeed = 16.0;
		this.projectileRange = 30.0;
		this.explodeSound = true;
		this.hurtSound = SoundEvents.CREEPER_HURT;
	}

	public static AttributeSupplier.Builder createAttributes() {
		return createCombatAttributes(60.0, 0.4);
	}

	@Override
	protected double shootHeight() {
		return this.getBbHeight() * 0.9;
	}

	@Override
	protected void playAttackSound() {
		this.playSound(SoundEvents.FIRECHARGE_USE, 1.0F, 1.0F / (this.random.nextFloat() * 0.4F + 0.8F));
	}
}
