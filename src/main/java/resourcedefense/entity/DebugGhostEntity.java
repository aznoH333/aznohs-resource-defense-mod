package resourcedefense.entity;

import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import resourcedefense.event.ExtractionEventTracker;
import resourcedefense.event.ExtractionZone;

public class DebugGhostEntity extends Mob {
	public static final double MOVE_SPEED = 2.0 / 20.0;
	public static final double VERTICAL_FOLLOW_SPEED = 2.0 / 20.0;
	public static final double ATTACK_RANGE = 5.0;
	public static final double EXTRACTOR_FREE_MOVE_RANGE = 5.0;
	public static final int AI_INTERVAL = 10;
	public static final int ATTACK_COOLDOWN_TICKS = 20;

	private BlockPos extractorPos = BlockPos.ZERO;
	@Nullable
	private UUID targetId;
	private int attackCooldown;

	public DebugGhostEntity(EntityType<? extends DebugGhostEntity> type, Level level) {
		super(type, level);
		this.setNoAi(true);
		this.setNoGravity(true);
		this.noPhysics = true;
		this.setPersistenceRequired();
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Mob.createMobAttributes()
			.add(Attributes.MAX_HEALTH, 10.0)
			.add(Attributes.MOVEMENT_SPEED, 0.2)
			.add(Attributes.FOLLOW_RANGE, 64.0);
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
		this.noPhysics = true;
		this.setNoGravity(true);

		if (this.level().isClientSide) {
			for (int i = 0; i < 3; i++) {
				this.level().addParticle(
					ParticleTypes.SMOKE,
					this.getX() + (this.random.nextDouble() - 0.5) * 0.6,
					this.getY() + this.random.nextDouble() * 0.8,
					this.getZ() + (this.random.nextDouble() - 0.5) * 0.6,
					0.0,
					0.01,
					0.0
				);
			}
			return;
		}

		if (this.attackCooldown > 0) {
			this.attackCooldown--;
		}

		if (this.tickCount % AI_INTERVAL == 0) {
			this.updateAi();
		}

		this.applyGroundFollow();
		this.moveWithCustomMotion();
	}

	private void updateAi() {
		LivingEntity target = this.findClosestTarget();
		if (target == null) {
			this.setDeltaMovement(Vec3.ZERO);
			this.targetId = null;
			return;
		}

		this.targetId = target.getUUID();
		this.getLookControl().setLookAt(target, 30.0F, 30.0F);
		double distance = this.distanceTo(target);
		boolean freeMove = this.isNearExtractor();
		if (distance > ATTACK_RANGE) {
			Vec3 direction = target.position().add(0.0, target.getBbHeight() * 0.5, 0.0)
				.subtract(this.position().add(0.0, this.getBbHeight() * 0.5, 0.0));
			if (direction.lengthSqr() > 1.0E-6) {
				if (freeMove) {
					this.setDeltaMovement(direction.normalize().scale(MOVE_SPEED));
				} else {
					Vec3 horizontal = new Vec3(direction.x, 0.0, direction.z);
					if (horizontal.lengthSqr() > 1.0E-6) {
						this.setDeltaMovement(horizontal.normalize().scale(MOVE_SPEED));
					} else {
						this.setDeltaMovement(Vec3.ZERO);
					}
				}
			}
		} else {
			this.setDeltaMovement(Vec3.ZERO);
			if (this.attackCooldown <= 0 && !this.isInsideBlock()) {
				this.shootAt(target);
				this.attackCooldown = ATTACK_COOLDOWN_TICKS;
			}
		}
	}

	private void applyGroundFollow() {
		if (this.isNearExtractor()) {
			return;
		}

		Vec3 motion = this.getDeltaMovement();
		double vertical = this.isInsideBlock() ? VERTICAL_FOLLOW_SPEED : -VERTICAL_FOLLOW_SPEED;
		this.setDeltaMovement(motion.x, vertical, motion.z);
	}

	private boolean isNearExtractor() {
		double dx = this.getX() - (this.extractorPos.getX() + 0.5);
		double dz = this.getZ() - (this.extractorPos.getZ() + 0.5);
		return dx * dx + dz * dz <= EXTRACTOR_FREE_MOVE_RANGE * EXTRACTOR_FREE_MOVE_RANGE;
	}

	private boolean isInsideBlock() {
		AABB box = this.getBoundingBox().deflate(0.05);
		for (BlockPos pos : BlockPos.betweenClosed(
			Mth.floor(box.minX),
			Mth.floor(box.minY),
			Mth.floor(box.minZ),
			Mth.floor(box.maxX),
			Mth.floor(box.maxY),
			Mth.floor(box.maxZ)
		)) {
			BlockState state = this.level().getBlockState(pos);
			if (!state.getCollisionShape(this.level(), pos).isEmpty()) {
				return true;
			}
		}
		return false;
	}

	private void moveWithCustomMotion() {
		Vec3 motion = this.getDeltaMovement();
		if (motion.lengthSqr() > 0.0) {
			this.setPos(this.getX() + motion.x, this.getY() + motion.y, this.getZ() + motion.z);
		}
	}

	@Nullable
	private LivingEntity findClosestTarget() {
		if (!(this.level() instanceof ServerLevel serverLevel)) {
			return null;
		}

		ExtractionZone zone = ExtractionEventTracker.zoneAt(serverLevel, this.extractorPos);
		AABB search = zone != null ? zone.aabb().inflate(8.0) : this.getBoundingBox().inflate(32.0);
		LivingEntity closest = null;
		double closestDist = Double.MAX_VALUE;

		Entity core = ExtractionEventTracker.coreAt(serverLevel, this.extractorPos);
		if (core instanceof LivingEntity living && living.isAlive()) {
			closest = living;
			closestDist = this.distanceToSqr(living);
		}

		for (Player player : serverLevel.getEntitiesOfClass(Player.class, search, candidate -> candidate.isAlive() && !candidate.isSpectator())) {
			double dist = this.distanceToSqr(player);
			if (dist < closestDist) {
				closest = player;
				closestDist = dist;
			}
		}

		return closest;
	}

	private void shootAt(LivingEntity target) {
		if (this.isInsideBlock()) {
			return;
		}
		DebugGhostProjectile projectile = new DebugGhostProjectile(this.level(), this);
		projectile.bind(this.extractorPos);
		Vec3 from = this.position().add(0.0, this.getBbHeight() * 0.5, 0.0);
		Vec3 to = target.position().add(0.0, target.getBbHeight() * 0.5, 0.0);
		Vec3 direction = to.subtract(from);
		if (direction.lengthSqr() < 1.0E-6) {
			return;
		}
		direction = direction.normalize().scale(DebugGhostProjectile.SPEED);
		projectile.setPos(from.x, from.y, from.z);
		projectile.setDeltaMovement(direction);
		this.level().addFreshEntity(projectile);
		ExtractionEventTracker.track(this.level(), this.extractorPos, projectile.getUUID());
	}

	@Override
	public boolean isPushable() {
		return false;
	}

	@Override
	protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
	}

	@Override
	public void addAdditionalSaveData(CompoundTag tag) {
		super.addAdditionalSaveData(tag);
		tag.putInt("ExtractorX", this.extractorPos.getX());
		tag.putInt("ExtractorY", this.extractorPos.getY());
		tag.putInt("ExtractorZ", this.extractorPos.getZ());
		if (this.targetId != null) {
			tag.putUUID("Target", this.targetId);
		}
	}

	@Override
	public void readAdditionalSaveData(CompoundTag tag) {
		super.readAdditionalSaveData(tag);
		this.extractorPos = new BlockPos(tag.getInt("ExtractorX"), tag.getInt("ExtractorY"), tag.getInt("ExtractorZ"));
		if (tag.hasUUID("Target")) {
			this.targetId = tag.getUUID("Target");
		}
	}
}
