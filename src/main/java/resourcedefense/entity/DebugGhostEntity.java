package resourcedefense.entity;

import java.util.EnumSet;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.level.Level;
import org.joml.Vector3f;

public class DebugGhostEntity extends CombatUnit {
	private static final DustParticleOptions CLIMB_PARTICLE = new DustParticleOptions(new Vector3f(1.0F, 0.15F, 0.15F), 1.0F);
	private static final DustParticleOptions CHEAT_PARTICLE = new DustParticleOptions(new Vector3f(1.0F, 0.9F, 0.15F), 1.0F);

	public DebugGhostEntity(EntityType<? extends DebugGhostEntity> type, Level level) {
		super(type, level);
		this.maxHp = 10.0F;
		this.hp = this.maxHp;
		this.damage = 4.0F;
		this.projectileSpeed = 3.0;
		this.projectileRange = 5.0;
		this.attackRange = 5.0;
		this.attackSpeed = 1.0;
		this.objectType = ObjectType.ENEMY;
		this.targets = EnumSet.of(ObjectType.EXTRACTOR, ObjectType.PLAYER, ObjectType.TURRET, ObjectType.GUARDIAN);
		this.movementSpeed = 2.0;
		this.fallSpeed = 4.0;
		this.climbSpeed = 1.0;
		this.guardPosition = null;
		this.guardRange = null;
	}

	public static AttributeSupplier.Builder createAttributes() {
		return createCombatAttributes(10.0, 2.0);
	}

	@Override
	protected void spawnModeParticles() {
		if (this.getTraversalMode() == GhostTraversalMode.NORMAL) {
			return;
		}
		ParticleOptions particle = this.getTraversalMode() == GhostTraversalMode.CHEAT ? CHEAT_PARTICLE : CLIMB_PARTICLE;
		for (int i = 0; i < 3; i++) {
			this.level().addParticle(
				particle,
				this.getX() + (this.random.nextDouble() - 0.5) * 0.6,
				this.getY() + this.random.nextDouble() * 0.8,
				this.getZ() + (this.random.nextDouble() - 0.5) * 0.6,
				0.0,
				0.01,
				0.0
			);
		}
	}
}
