package resourcedefense.entity;

import java.util.EnumSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class DebugGhostProjectile extends Projectile {
	public static final double ARCH_GRAVITY = 0.04;
	private static final double HOME_ARRIVE_DISTANCE = 0.45;

	private BlockPos extractorPos = BlockPos.ZERO;
	private float damage = 4.0F;
	private double splashDamage;
	private boolean fireInArch;
	private boolean homes;
	private boolean explodeSound;
	private int lifetimeTicks = 5 * 20;
	private Set<ObjectType> targets = EnumSet.noneOf(ObjectType.class);
	@Nullable
	private UUID targetId;
	@Nullable
	private Vec3 lastKnownTargetPos;
	private double homeSpeed;

	public DebugGhostProjectile(EntityType<? extends DebugGhostProjectile> type, Level level) {
		super(type, level);
		this.noPhysics = true;
		this.setNoGravity(true);
	}

	public DebugGhostProjectile(Level level, LivingEntity owner) {
		this(ModEntities.DEBUG_GHOST_PROJECTILE, level);
		this.setOwner(owner);
	}

	public void bind(CombatUnit shooter, LivingEntity target) {
		this.extractorPos = shooter.getExtractorPos().immutable();
		this.damage = shooter.damage;
		this.splashDamage = shooter.splashDamage;
		this.fireInArch = shooter.fireInArch;
		this.homes = shooter.homes;
		this.explodeSound = shooter.explodeSound;
		this.lifetimeTicks = Math.max(1, (int) Math.round(shooter.projectileRange * 20.0));
		this.targets = EnumSet.copyOf(shooter.getTargets());
		this.homeSpeed = shooter.projectileSpeed / 20.0;
		if (this.homes) {
			this.targetId = target.getUUID();
			this.lastKnownTargetPos = target.position().add(0.0, target.getBbHeight() * 0.5, 0.0);
		}
		if (this.fireInArch) {
			this.noPhysics = false;
			this.setNoGravity(false);
		}
	}

	public BlockPos getExtractorPos() {
		return this.extractorPos;
	}

	@Override
	public void tick() {
		super.tick();
		this.noPhysics = !this.fireInArch;
		this.setNoGravity(!this.fireInArch);

		if (this.homes) {
			this.steerTowardTarget();
		}

		Vec3 motion = this.getDeltaMovement();
		if (this.fireInArch) {
			motion = motion.add(0.0, -ARCH_GRAVITY, 0.0);
			this.setDeltaMovement(motion);
		}
		AABB startBox = this.getBoundingBox();
		Vec3 next = new Vec3(this.getX() + motion.x, this.getY() + motion.y, this.getZ() + motion.z);
		if (this.fireInArch && this.hitsTerrain(next)) {
			this.setPos(next.x, next.y, next.z);
			if (!this.level().isClientSide) {
				this.impact();
			}
			return;
		}
		this.setPos(next.x, next.y, next.z);

		if (this.level().isClientSide) {
			this.level().addParticle(ParticleTypes.CRIT, this.getX(), this.getY(), this.getZ(), 0.0, 0.0, 0.0);
			return;
		}

		if (this.tickCount >= this.lifetimeTicks) {
			this.discard();
			return;
		}

		AABB hitBox = startBox.minmax(this.getBoundingBox()).inflate(0.15);
		for (LivingEntity target : this.level().getEntitiesOfClass(LivingEntity.class, hitBox, this::canHitTarget)) {
			this.impact();
			return;
		}

		if (this.homes && this.targetLost() && this.lastKnownTargetPos != null
			&& this.position().distanceTo(this.lastKnownTargetPos) <= HOME_ARRIVE_DISTANCE) {
			this.discard();
		}
	}

	private void steerTowardTarget() {
		LivingEntity target = this.findHomingTarget();
		if (target != null && target.isAlive()) {
			this.lastKnownTargetPos = target.position().add(0.0, target.getBbHeight() * 0.5, 0.0);
		}
		if (this.lastKnownTargetPos == null) {
			return;
		}
		Vec3 toTarget = this.lastKnownTargetPos.subtract(this.position());
		if (toTarget.lengthSqr() < 1.0E-6) {
			return;
		}
		double speed = this.homeSpeed > 0.0 ? this.homeSpeed : this.getDeltaMovement().length();
		this.setDeltaMovement(toTarget.normalize().scale(speed));
	}

	@Nullable
	private LivingEntity findHomingTarget() {
		if (this.targetId == null) {
			return null;
		}
		if (this.level() instanceof ServerLevel serverLevel) {
			Entity entity = serverLevel.getEntity(this.targetId);
			return entity instanceof LivingEntity living ? living : null;
		}
		AABB search = this.getBoundingBox().inflate(64.0);
		for (LivingEntity candidate : this.level().getEntitiesOfClass(LivingEntity.class, search, entity -> entity.getUUID().equals(this.targetId))) {
			return candidate;
		}
		return null;
	}

	private boolean targetLost() {
		LivingEntity target = this.findHomingTarget();
		return target == null || !target.isAlive();
	}

	private boolean hitsTerrain(Vec3 next) {
		BlockPos pos = BlockPos.containing(next.x, next.y, next.z);
		return !this.level().getBlockState(pos).getCollisionShape(this.level(), pos).isEmpty();
	}

	private void impact() {
		if (this.explodeSound) {
			this.playExplosionSound();
		}
		if (this.splashDamage > 0.0) {
			this.explode();
		} else {
			AABB hitBox = this.getBoundingBox().inflate(0.15);
			for (LivingEntity target : this.level().getEntitiesOfClass(LivingEntity.class, hitBox, this::canHitTarget)) {
				target.hurt(this.damageSources().mobProjectile(this, this.getOwner() instanceof LivingEntity living ? living : null), this.damage);
				break;
			}
		}
		this.discard();
	}

	private void explode() {
		if (this.level() instanceof ServerLevel serverLevel) {
			this.spawnSplashParticles(serverLevel);
		}
		AABB splashBox = this.getBoundingBox().inflate(this.splashDamage);
		LivingEntity owner = this.getOwner() instanceof LivingEntity living ? living : null;
		for (LivingEntity target : this.level().getEntitiesOfClass(LivingEntity.class, splashBox, this::canHitTarget)) {
			if (target.distanceTo(this) <= this.splashDamage) {
				target.hurt(this.damageSources().mobProjectile(this, owner), this.damage);
			}
		}
	}

	private void playExplosionSound() {
		float pitch = (1.0F + (this.random.nextFloat() - this.random.nextFloat()) * 0.2F) * 0.7F;
		this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.GENERIC_EXPLODE, SoundSource.BLOCKS, 1.5F, pitch);
	}

	private void spawnSplashParticles(ServerLevel level) {
		double radius = this.splashDamage;
		int count = Math.max(16, (int) Math.round(20.0 * radius * radius));
		for (int i = 0; i < count; i++) {
			double ox = (this.random.nextDouble() * 2.0 - 1.0) * radius;
			double oy = (this.random.nextDouble() * 2.0 - 1.0) * radius;
			double oz = (this.random.nextDouble() * 2.0 - 1.0) * radius;
			if (ox * ox + oy * oy + oz * oz > radius * radius) {
				continue;
			}
			double x = this.getX() + ox;
			double y = this.getY() + oy;
			double z = this.getZ() + oz;
			level.sendParticles(ParticleTypes.POOF, x, y, z, 1, 0.0, 0.0, 0.0, 0.0);
			if (i % 2 == 0) {
				level.sendParticles(ParticleTypes.SMOKE, x, y, z, 1, 0.0, 0.0, 0.0, 0.0);
			}
			if (i % 3 == 0) {
				level.sendParticles(ParticleTypes.FLAME, x, y, z, 1, 0.0, 0.0, 0.0, 0.01);
			}
		}
	}

	private boolean canHitTarget(LivingEntity target) {
		if (!target.isAlive() || target == this.getOwner()) {
			return false;
		}
		ObjectType type = ObjectType.of(target);
		return type != null && this.targets.contains(type);
	}

	@Override
	protected boolean canHitEntity(Entity entity) {
		return entity instanceof LivingEntity living && this.canHitTarget(living);
	}

	@Override
	protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
	}

	@Override
	protected void readAdditionalSaveData(CompoundTag tag) {
		super.readAdditionalSaveData(tag);
		this.extractorPos = new BlockPos(tag.getInt("ExtractorX"), tag.getInt("ExtractorY"), tag.getInt("ExtractorZ"));
		this.damage = tag.contains("Damage") ? tag.getFloat("Damage") : 4.0F;
		this.splashDamage = tag.getDouble("SplashDamage");
		this.fireInArch = tag.getBoolean("FireInArch");
		this.homes = tag.getBoolean("Homes");
		this.explodeSound = tag.getBoolean("ExplodeSound");
		this.homeSpeed = tag.getDouble("HomeSpeed");
		this.lifetimeTicks = tag.contains("Lifetime") ? tag.getInt("Lifetime") : 5 * 20;
		this.targets = EnumSet.noneOf(ObjectType.class);
		for (int id : tag.getIntArray("Targets")) {
			ObjectType[] values = ObjectType.values();
			if (id >= 0 && id < values.length) {
				this.targets.add(values[id]);
			}
		}
		this.targetId = tag.hasUUID("Target") ? tag.getUUID("Target") : null;
		if (tag.contains("LastKnownX")) {
			this.lastKnownTargetPos = new Vec3(tag.getDouble("LastKnownX"), tag.getDouble("LastKnownY"), tag.getDouble("LastKnownZ"));
		}
	}

	@Override
	protected void addAdditionalSaveData(CompoundTag tag) {
		super.addAdditionalSaveData(tag);
		tag.putInt("ExtractorX", this.extractorPos.getX());
		tag.putInt("ExtractorY", this.extractorPos.getY());
		tag.putInt("ExtractorZ", this.extractorPos.getZ());
		tag.putFloat("Damage", this.damage);
		tag.putDouble("SplashDamage", this.splashDamage);
		tag.putBoolean("FireInArch", this.fireInArch);
		tag.putBoolean("Homes", this.homes);
		tag.putBoolean("ExplodeSound", this.explodeSound);
		tag.putDouble("HomeSpeed", this.homeSpeed);
		tag.putInt("Lifetime", this.lifetimeTicks);
		int[] ids = new int[this.targets.size()];
		int index = 0;
		for (ObjectType type : this.targets) {
			ids[index++] = type.ordinal();
		}
		tag.putIntArray("Targets", ids);
		if (this.targetId != null) {
			tag.putUUID("Target", this.targetId);
		}
		if (this.lastKnownTargetPos != null) {
			tag.putDouble("LastKnownX", this.lastKnownTargetPos.x);
			tag.putDouble("LastKnownY", this.lastKnownTargetPos.y);
			tag.putDouble("LastKnownZ", this.lastKnownTargetPos.z);
		}
	}
}
