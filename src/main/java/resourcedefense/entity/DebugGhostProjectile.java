package resourcedefense.entity;

import java.util.EnumSet;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class DebugGhostProjectile extends Projectile {
	private BlockPos extractorPos = BlockPos.ZERO;
	private float damage = 4.0F;
	private double splashDamage;
	private int lifetimeTicks = 5 * 20;
	private Set<ObjectType> targets = EnumSet.noneOf(ObjectType.class);

	public DebugGhostProjectile(EntityType<? extends DebugGhostProjectile> type, Level level) {
		super(type, level);
		this.noPhysics = true;
		this.setNoGravity(true);
	}

	public DebugGhostProjectile(Level level, LivingEntity owner) {
		this(ModEntities.DEBUG_GHOST_PROJECTILE, level);
		this.setOwner(owner);
	}

	public void bind(CombatUnit shooter) {
		this.extractorPos = shooter.getExtractorPos().immutable();
		this.damage = shooter.damage;
		this.splashDamage = shooter.splashDamage;
		this.lifetimeTicks = Math.max(1, (int) Math.round(shooter.projectileRange * 20.0));
		this.targets = EnumSet.copyOf(shooter.getTargets());
	}

	public BlockPos getExtractorPos() {
		return this.extractorPos;
	}

	@Override
	public void tick() {
		super.tick();
		this.noPhysics = true;
		this.setNoGravity(true);

		Vec3 motion = this.getDeltaMovement();
		AABB startBox = this.getBoundingBox();
		this.setPos(this.getX() + motion.x, this.getY() + motion.y, this.getZ() + motion.z);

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
			if (this.splashDamage > 0.0) {
				this.explode();
			} else {
				target.hurt(this.damageSources().mobProjectile(this, this.getOwner() instanceof LivingEntity living ? living : null), this.damage);
			}
			this.discard();
			return;
		}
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
		this.lifetimeTicks = tag.contains("Lifetime") ? tag.getInt("Lifetime") : 5 * 20;
		this.targets = EnumSet.noneOf(ObjectType.class);
		for (int id : tag.getIntArray("Targets")) {
			ObjectType[] values = ObjectType.values();
			if (id >= 0 && id < values.length) {
				this.targets.add(values[id]);
			}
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
		tag.putInt("Lifetime", this.lifetimeTicks);
		int[] ids = new int[this.targets.size()];
		int index = 0;
		for (ObjectType type : this.targets) {
			ids[index++] = type.ordinal();
		}
		tag.putIntArray("Targets", ids);
	}
}
