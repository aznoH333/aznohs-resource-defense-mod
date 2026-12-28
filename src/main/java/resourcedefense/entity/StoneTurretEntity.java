package resourcedefense.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import resourcedefense.event.ExtractionEventTracker;

public class StoneTurretEntity extends Mob implements RangedAttackMob {
	public static final double ATTACK_RANGE = 10.0;
	public static final int ATTACK_COOLDOWN_TICKS = 20;

	private BlockPos extractorPos = BlockPos.ZERO;
	private int attackCooldown;

	public StoneTurretEntity(EntityType<? extends StoneTurretEntity> type, Level level) {
		super(type, level);
		this.setNoAi(true);
		this.setNoGravity(true);
		this.noPhysics = false;
		this.setPersistenceRequired();
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Mob.createMobAttributes()
			.add(Attributes.MAX_HEALTH, 10.0)
			.add(Attributes.MOVEMENT_SPEED, 0.0)
			.add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
			.add(Attributes.FOLLOW_RANGE, ATTACK_RANGE);
	}

	public void bind(BlockPos extractorPos) {
		this.extractorPos = extractorPos.immutable();
	}

	public BlockPos getExtractorPos() {
		return this.extractorPos;
	}

	@Override
	public void tick() {
		super.tick();
		this.setNoGravity(true);
		this.setDeltaMovement(Vec3.ZERO);

		if (this.level().isClientSide) {
			this.updateSwingTime();
			return;
		}

		if (this.attackCooldown > 0) {
			this.attackCooldown--;
		}

		LivingEntity target = this.findClosestGhost();
		if (target == null) {
			return;
		}

		this.faceTarget(target);
		if (this.attackCooldown <= 0 && this.distanceTo(target) <= ATTACK_RANGE) {
			this.performRangedAttack(target, 1.0F);
			this.attackCooldown = ATTACK_COOLDOWN_TICKS;
		}
	}

	@Override
	public void performRangedAttack(LivingEntity target, float pullProgress) {
		DebugGhostProjectile projectile = new DebugGhostProjectile(this.level(), this);
		projectile.bind(this.extractorPos, true);
		Vec3 from = this.position().add(0.0, this.getBbHeight() * 0.7, 0.0);
		Vec3 to = target.position().add(0.0, target.getBbHeight() * 0.5, 0.0);
		Vec3 direction = to.subtract(from);
		if (direction.lengthSqr() < 1.0E-6) {
			return;
		}
		direction = direction.normalize().scale(DebugGhostProjectile.TURRET_SPEED);
		projectile.setPos(from.x, from.y, from.z);
		projectile.setDeltaMovement(direction);
		this.level().addFreshEntity(projectile);
		ExtractionEventTracker.track(this.level(), this.extractorPos, projectile.getUUID());
		this.swing(InteractionHand.MAIN_HAND);
	}

	@Nullable
	private LivingEntity findClosestGhost() {
		if (!(this.level() instanceof ServerLevel serverLevel)) {
			return null;
		}
		AABB search = this.getBoundingBox().inflate(ATTACK_RANGE);
		LivingEntity closest = null;
		double closestDist = Double.MAX_VALUE;
		for (DebugGhostEntity ghost : serverLevel.getEntitiesOfClass(DebugGhostEntity.class, search, DebugGhostEntity::isAlive)) {
			double dist = this.distanceToSqr(ghost);
			if (dist <= ATTACK_RANGE * ATTACK_RANGE && dist < closestDist) {
				closest = ghost;
				closestDist = dist;
			}
		}
		return closest;
	}

	private void faceTarget(LivingEntity target) {
		double dx = target.getX() - this.getX();
		double dz = target.getZ() - this.getZ();
		if (dx * dx + dz * dz < 1.0E-6) {
			return;
		}
		float yaw = (float) (Mth.atan2(dz, dx) * (180.0 / Math.PI)) - 90.0F;
		this.setYRot(yaw);
		this.setYBodyRot(yaw);
		this.setYHeadRot(yaw);
		this.getLookControl().setLookAt(target, 30.0F, 30.0F);
	}

	@Override
	public boolean isPushable() {
		return false;
	}

	@Override
	public void addAdditionalSaveData(CompoundTag tag) {
		super.addAdditionalSaveData(tag);
		tag.putInt("ExtractorX", this.extractorPos.getX());
		tag.putInt("ExtractorY", this.extractorPos.getY());
		tag.putInt("ExtractorZ", this.extractorPos.getZ());
	}

	@Override
	public void readAdditionalSaveData(CompoundTag tag) {
		super.readAdditionalSaveData(tag);
		this.extractorPos = new BlockPos(tag.getInt("ExtractorX"), tag.getInt("ExtractorY"), tag.getInt("ExtractorZ"));
	}
}
