package resourcedefense.entity;

import java.util.EnumSet;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.level.Level;

public class StoneTurretEntity extends CombatUnit {
	public StoneTurretEntity(EntityType<? extends StoneTurretEntity> type, Level level) {
		super(type, level);
		this.maxHp = 10.0F;
		this.hp = this.maxHp;
		this.damage = 4.0F;
		this.projectileSpeed = 9.0;
		this.projectileRange = 5.0;
		this.attackRange = 10.0;
		this.attackSpeed = 1.0;
		this.objectType = ObjectType.TURRET;
		this.targets = EnumSet.of(ObjectType.ENEMY);
		this.movementSpeed = 0.0;
		this.fallSpeed = 0.0;
		this.climbSpeed = 0.0;
		this.guardPosition = null;
		this.guardRange = null;
	}

	public static AttributeSupplier.Builder createAttributes() {
		return createCombatAttributes(10.0, 0.0);
	}

	@Override
	protected double shootHeight() {
		return this.getBbHeight() * 0.7;
	}
}
