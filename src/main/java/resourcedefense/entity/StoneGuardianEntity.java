package resourcedefense.entity;

import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class StoneGuardianEntity extends CombatUnit {
	public StoneGuardianEntity(EntityType<? extends StoneGuardianEntity> type, Level level) {
		super(type, level);
		this.maxHp = 10.0F;
		this.hp = this.maxHp;
		this.damage = 4.0F;
		this.splashDamage = 1.0;
		this.projectileSpeed = 3.0;
		this.projectileRange = 5.0;
		this.attackRange = 1.0;
		this.attackSpeed = 1.0;
		this.objectType = ObjectType.GUARDIAN;
		this.targets = EnumSet.of(ObjectType.ENEMY);
		this.movementSpeed = 2.0;
		this.fallSpeed = 4.0;
		this.climbSpeed = 1.0;
		this.guardPosition = null;
		this.guardRange = 10.0;
	}

	public static AttributeSupplier.Builder createAttributes() {
		return createCombatAttributes(10.0, 2.0);
	}

	public void bind(BlockPos extractorPos, Vec3 spawnPos) {
		super.bind(extractorPos);
		this.guardPosition = spawnPos;
	}
}
