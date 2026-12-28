package resourcedefense.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class DebugGhostProjectile extends Projectile {
	public static final double SPEED = 3.0 / 20.0;
	public static final double TURRET_SPEED = 9.0 / 20.0;
	public static final int LIFETIME_TICKS = 5 * 20;
	public static final float DAMAGE = 4.0F;

	private BlockPos extractorPos = BlockPos.ZERO;
	private boolean defenseShot;

	public DebugGhostProjectile(EntityType<? extends DebugGhostProjectile> type, Level level) {
		super(type, level);
		this.noPhysics = true;
		this.setNoGravity(true);
	}

	public DebugGhostProjectile(Level level, LivingEntity owner) {
		this(ModEntities.DEBUG_GHOST_PROJECTILE, level);
		this.setOwner(owner);
	}

	public void bind(BlockPos extractorPos) {
		this.bind(extractorPos, false);
	}

	public void bind(BlockPos extractorPos, boolean defenseShot) {
		this.extractorPos = extractorPos.immutable();
		this.defenseShot = defenseShot;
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

		if (this.tickCount >= LIFETIME_TICKS) {
			this.discard();
			return;
		}

		AABB hitBox = startBox.minmax(this.getBoundingBox()).inflate(0.15);
		for (LivingEntity target : this.level().getEntitiesOfClass(LivingEntity.class, hitBox, this::canHitTarget)) {
			target.hurt(this.damageSources().mobProjectile(this, this.getOwner() instanceof LivingEntity living ? living : null), DAMAGE);
			this.discard();
			return;
		}
	}

	private boolean canHitTarget(LivingEntity target) {
		if (!target.isAlive() || target == this.getOwner()) {
			return false;
		}
		if (this.defenseShot) {
			return target instanceof DebugGhostEntity;
		}
		if (target instanceof DebugGhostEntity) {
			return false;
		}
		return target instanceof Player
			|| target instanceof ExtractionCoreEntity
			|| target instanceof StoneTurretEntity
			|| target instanceof StoneGuardianEntity;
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
		this.defenseShot = tag.getBoolean("DefenseShot");
	}

	@Override
	protected void addAdditionalSaveData(CompoundTag tag) {
		super.addAdditionalSaveData(tag);
		tag.putInt("ExtractorX", this.extractorPos.getX());
		tag.putInt("ExtractorY", this.extractorPos.getY());
		tag.putInt("ExtractorZ", this.extractorPos.getZ());
		tag.putBoolean("DefenseShot", this.defenseShot);
	}
}
