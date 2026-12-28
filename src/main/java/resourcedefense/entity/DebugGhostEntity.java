package resourcedefense.entity;

import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;
import resourcedefense.event.ExtractionEventTracker;
import resourcedefense.event.ExtractionZone;

public class DebugGhostEntity extends Mob {
	public static final double MOVE_SPEED = 2.0 / 20.0;
	public static final double CLIMB_SPEED = 1.0 / 20.0;
	public static final double VERTICAL_FOLLOW_SPEED = 2.0 / 20.0;
	public static final double FALL_SPEED = 4.0 / 20.0;
	public static final double ATTACK_RANGE = 5.0;
	public static final int AI_INTERVAL = 10;
	public static final int ATTACK_COOLDOWN_TICKS = 20;

	private static final EntityDataAccessor<Integer> DATA_MODE = SynchedEntityData.defineId(DebugGhostEntity.class, EntityDataSerializers.INT);
	private static final DustParticleOptions CLIMB_PARTICLE = new DustParticleOptions(new Vector3f(1.0F, 0.15F, 0.15F), 1.0F);
	private static final DustParticleOptions CHEAT_PARTICLE = new DustParticleOptions(new Vector3f(1.0F, 0.9F, 0.15F), 1.0F);

	private BlockPos extractorPos = BlockPos.ZERO;
	@Nullable
	private UUID targetId;
	private int attackCooldown;
	private List<Vec3> path = List.of();
	private int pathIndex;

	public DebugGhostEntity(EntityType<? extends DebugGhostEntity> type, Level level) {
		super(type, level);
		this.setNoAi(true);
		this.setNoGravity(true);
		this.noPhysics = false;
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

	public GhostTraversalMode getTraversalMode() {
		return GhostTraversalMode.byId(this.entityData.get(DATA_MODE));
	}

	private void setTraversalMode(GhostTraversalMode mode) {
		this.entityData.set(DATA_MODE, mode.id());
	}

	@Override
	public void tick() {
		super.tick();
		this.setNoGravity(true);
		this.noPhysics = this.getTraversalMode() != GhostTraversalMode.NORMAL;

		if (this.level().isClientSide) {
			this.updateAnimationState();
			this.spawnModeParticles();
			return;
		}

		if (this.attackCooldown > 0) {
			this.attackCooldown--;
		}

		if (this.tickCount % AI_INTERVAL == 0) {
			this.updateAi();
		}

		this.applyModeMovement();
		this.moveWithCustomMotion();
		this.updateAnimationState();
	}

	private void updateAnimationState() {
		this.calculateEntityAnimation(false);
		this.updateSwingTime();
	}

	private void spawnModeParticles() {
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

	private void updateAi() {
		LivingEntity target = this.findClosestTarget();
		if (target == null) {
			this.setDeltaMovement(Vec3.ZERO);
			this.targetId = null;
			this.clearPath();
			this.setTraversalMode(GhostTraversalMode.NORMAL);
			return;
		}

		this.targetId = target.getUUID();
		this.faceTarget(target);

		if (this.distanceTo(target) <= ATTACK_RANGE) {
			this.setDeltaMovement(Vec3.ZERO);
			this.clearPath();
			this.setTraversalMode(GhostTraversalMode.NORMAL);
			this.tryShoot(target);
			return;
		}

		if (this.horizontalDistanceTo(target) <= ATTACK_RANGE) {
			this.snapIntoAttackRange(target);
			this.setDeltaMovement(Vec3.ZERO);
			this.clearPath();
			this.setTraversalMode(GhostTraversalMode.NORMAL);
			this.tryShoot(target);
			return;
		}

		this.repath(target);
		if (this.shouldStayInClimb()) {
			this.setTraversalMode(GhostTraversalMode.CLIMB);
		} else {
			this.setTraversalMode(GhostTraversalMode.NORMAL);
		}
	}

	private void applyModeMovement() {
		LivingEntity target = this.findCurrentTarget();
		if (target == null) {
			this.setDeltaMovement(Vec3.ZERO);
			return;
		}
		Vec3 steer = this.steeringPoint(target);
		this.facePosition(steer.x, steer.z);
		if (this.distanceTo(target) <= ATTACK_RANGE) {
			this.setDeltaMovement(Vec3.ZERO);
			return;
		}

		if (this.getTraversalMode() == GhostTraversalMode.CLIMB) {
			this.applyClimbMovement(steer);
		} else {
			this.applyNormalMovement(steer);
		}
	}

	private void applyNormalMovement(Vec3 steer) {
		this.moveHorizontallyToward(steer);
		this.applyGroundFollow();
	}

	private void applyClimbMovement(Vec3 steer) {
		if (!this.shouldStayInClimb()) {
			this.setTraversalMode(GhostTraversalMode.NORMAL);
			this.applyNormalMovement(steer);
			return;
		}

		double destinationY = this.climbDestinationY(steer);
		double dy = destinationY - this.getY();
		if (dy > 0.05) {
			this.setDeltaMovement(0.0, CLIMB_SPEED, 0.0);
			return;
		}

		this.setPos(this.getX(), Math.max(this.getY(), destinationY), this.getZ());
		this.moveHorizontallyToward(steer);
	}

	private void moveHorizontallyToward(Vec3 steer) {
		Vec3 horizontal = new Vec3(steer.x - this.getX(), 0.0, steer.z - this.getZ());
		if (horizontal.lengthSqr() > 1.0E-4) {
			this.setDeltaMovement(horizontal.normalize().scale(MOVE_SPEED));
		} else {
			this.setDeltaMovement(Vec3.ZERO);
		}
	}

	private void applyGroundFollow() {
		Vec3 motion = this.getDeltaMovement();
		double vertical;
		int ahead = this.groundHeightAhead(this.getDeltaMovement());
		int current = this.groundHeightAt(this.getX(), this.getZ());
		int step = ahead != Integer.MIN_VALUE && current != Integer.MIN_VALUE ? ahead - current : 0;

		if (this.isInsideBlock()) {
			vertical = VERTICAL_FOLLOW_SPEED;
		} else if (step == 1 && this.getY() < ahead - 0.01) {
			vertical = VERTICAL_FOLLOW_SPEED;
		} else if (!this.hasGroundBelow()) {
			vertical = -FALL_SPEED;
		} else if (current != Integer.MIN_VALUE && this.getY() < current - 0.01) {
			vertical = VERTICAL_FOLLOW_SPEED;
		} else {
			vertical = 0.0;
		}
		this.setDeltaMovement(motion.x, vertical, motion.z);
	}

	private boolean shouldClimb() {
		int current = this.groundHeightAt(this.getX(), this.getZ());
		int ahead = this.groundHeightAhead(this.steeringDirection());
		if (current == Integer.MIN_VALUE || ahead == Integer.MIN_VALUE) {
			return false;
		}
		return ahead - current >= 2;
	}

	private boolean shouldStayInClimb() {
		if (this.shouldClimb()) {
			return true;
		}
		if (this.getTraversalMode() != GhostTraversalMode.CLIMB) {
			return false;
		}
		return this.isInsideBlock() || !this.hasGroundBelow();
	}

	private double climbDestinationY(Vec3 steer) {
		int aheadGround = this.groundHeightAhead(new Vec3(steer.x - this.getX(), 0.0, steer.z - this.getZ()));
		return aheadGround != Integer.MIN_VALUE ? aheadGround : steer.y;
	}

	private int groundHeightAhead(Vec3 direction) {
		Vec3 horizontal = new Vec3(direction.x, 0.0, direction.z);
		if (horizontal.lengthSqr() < 1.0E-4) {
			return this.groundHeightAt(this.getX(), this.getZ());
		}
		Vec3 step = horizontal.normalize();
		return this.groundHeightAt(this.getX() + step.x, this.getZ() + step.z);
	}

	private void repath(LivingEntity target) {
		this.path = GhostPathfinder.findPath(this.level(), this, target);
		this.pathIndex = 0;
		this.advancePath();
	}

	private void clearPath() {
		this.path = List.of();
		this.pathIndex = 0;
	}

	private Vec3 steeringPoint(LivingEntity target) {
		this.advancePath();
		if (this.pathIndex < this.path.size()) {
			return this.path.get(this.pathIndex);
		}
		return target.position();
	}

	private Vec3 steeringDirection() {
		if (this.pathIndex < this.path.size()) {
			Vec3 waypoint = this.path.get(this.pathIndex);
			return new Vec3(waypoint.x - this.getX(), 0.0, waypoint.z - this.getZ());
		}
		LivingEntity target = this.findCurrentTarget();
		if (target != null) {
			return new Vec3(target.getX() - this.getX(), 0.0, target.getZ() - this.getZ());
		}
		return this.getDeltaMovement();
	}

	private void advancePath() {
		while (this.pathIndex < this.path.size()) {
			Vec3 waypoint = this.path.get(this.pathIndex);
			double dx = waypoint.x - this.getX();
			double dz = waypoint.z - this.getZ();
			if (dx * dx + dz * dz > 0.35 * 0.35) {
				return;
			}
			this.pathIndex++;
		}
	}

	private int groundHeightAt(double x, double z) {
		int startY = Mth.floor(this.getY()) + 2;
		int minY = this.level().getMinBuildHeight();
		BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
		for (int y = startY; y >= minY; y--) {
			cursor.set(Mth.floor(x), y, Mth.floor(z));
			if (this.hasCollision(cursor)) {
				return y + 1;
			}
		}
		return Integer.MIN_VALUE;
	}

	private boolean hasGroundBelow() {
		AABB feet = this.getBoundingBox().move(0.0, -0.08, 0.0).deflate(0.05, 0.0, 0.05);
		return !this.level().noCollision(this, feet);
	}

	private boolean hasCollision(BlockPos pos) {
		BlockState state = this.level().getBlockState(pos);
		return !state.getCollisionShape(this.level(), pos).isEmpty();
	}

	private void snapIntoAttackRange(LivingEntity target) {
		Vec3 targetPos = target.position().add(0.0, target.getBbHeight() * 0.5, 0.0);
		Vec3 ghostPos = this.position().add(0.0, this.getBbHeight() * 0.5, 0.0);
		Vec3 offset = ghostPos.subtract(targetPos);
		if (offset.lengthSqr() < 1.0E-6) {
			offset = new Vec3(0.0, -1.0, 0.0);
		}
		Vec3 snappedCenter = targetPos.add(offset.normalize().scale(ATTACK_RANGE));
		this.setPos(snappedCenter.x, snappedCenter.y - this.getBbHeight() * 0.5, snappedCenter.z);
	}

	private void tryShoot(LivingEntity target) {
		if (this.attackCooldown <= 0 && !this.isInsideBlock() && this.distanceTo(target) <= ATTACK_RANGE) {
			this.shootAt(target);
			this.attackCooldown = ATTACK_COOLDOWN_TICKS;
		}
	}

	private double horizontalDistanceTo(LivingEntity target) {
		double dx = target.getX() - this.getX();
		double dz = target.getZ() - this.getZ();
		return Math.sqrt(dx * dx + dz * dz);
	}

	private void moveWithCustomMotion() {
		Vec3 motion = this.getDeltaMovement();
		if (motion.lengthSqr() <= 0.0) {
			return;
		}

		if (this.getTraversalMode() != GhostTraversalMode.NORMAL) {
			this.setPos(this.getX() + motion.x, this.getY() + motion.y, this.getZ() + motion.z);
			return;
		}

		double nextX = this.getX();
		double nextY = this.getY();
		double nextZ = this.getZ();
		boolean blockedX = motion.x != 0.0 && !this.canOccupyAt(this.getX() + motion.x, this.getY(), this.getZ());
		boolean blockedZ = motion.z != 0.0 && !this.canOccupyAt(this.getX(), this.getY(), this.getZ() + motion.z);

		if (blockedX || blockedZ) {
			double stepY = this.findStepUpY(motion.x, motion.z);
			if (!Double.isNaN(stepY)) {
				nextY = stepY;
			}
		}

		if (this.canOccupyAt(this.getX() + motion.x, nextY, this.getZ())) {
			nextX += motion.x;
		}
		if (this.canOccupyAt(nextX, nextY, this.getZ() + motion.z)) {
			nextZ += motion.z;
		}
		if (this.canOccupyAt(nextX, nextY + motion.y, nextZ)) {
			nextY += motion.y;
		} else if (motion.y < 0.0) {
			nextY = this.settleDown(nextX, nextY, nextZ, nextY + motion.y);
		}
		this.setPos(nextX, nextY, nextZ);
	}

	private double settleDown(double x, double y, double z, double targetY) {
		double settledY = y;
		while (settledY - 0.05 >= targetY && this.canOccupyAt(x, settledY - 0.05, z)) {
			settledY -= 0.05;
		}
		return settledY;
	}

	private double findStepUpY(double dx, double dz) {
		for (double step = 0.1; step <= 1.05; step += 0.1) {
			double candidateY = this.getY() + step;
			if (this.canOccupyAt(this.getX(), candidateY, this.getZ())
				&& this.canOccupyAt(this.getX() + dx, candidateY, this.getZ() + dz)) {
				return candidateY;
			}
		}
		return Double.NaN;
	}

	private boolean canOccupyAt(double x, double y, double z) {
		AABB box = this.getBoundingBox().move(x - this.getX(), y - this.getY(), z - this.getZ()).deflate(0.02);
		return this.level().noCollision(this, box);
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
			if (this.hasCollision(pos)) {
				return true;
			}
		}
		return false;
	}

	@Nullable
	private LivingEntity findCurrentTarget() {
		if (this.targetId == null || !(this.level() instanceof ServerLevel serverLevel)) {
			return this.findClosestTarget();
		}
		Entity entity = serverLevel.getEntity(this.targetId);
		if (entity instanceof LivingEntity living && living.isAlive()) {
			return living;
		}
		return this.findClosestTarget();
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

		for (StoneTurretEntity turret : serverLevel.getEntitiesOfClass(StoneTurretEntity.class, search, candidate -> candidate.isAlive() && candidate.getExtractorPos().equals(this.extractorPos))) {
			double dist = this.distanceToSqr(turret);
			if (dist < closestDist) {
				closest = turret;
				closestDist = dist;
			}
		}

		for (StoneGuardianEntity guardian : serverLevel.getEntitiesOfClass(StoneGuardianEntity.class, search, candidate -> candidate.isAlive() && candidate.getExtractorPos().equals(this.extractorPos))) {
			double dist = this.distanceToSqr(guardian);
			if (dist < closestDist) {
				closest = guardian;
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
		this.swing(InteractionHand.MAIN_HAND);
	}

	private void faceTarget(LivingEntity target) {
		this.facePosition(target.getX(), target.getZ());
	}

	private void facePosition(double x, double z) {
		double dx = x - this.getX();
		double dz = z - this.getZ();
		if (dx * dx + dz * dz < 1.0E-6) {
			return;
		}
		float yaw = (float) (Mth.atan2(dz, dx) * (180.0 / Math.PI)) - 90.0F;
		this.setYRot(yaw);
		this.setYBodyRot(yaw);
		this.setYHeadRot(yaw);
	}

	@Override
	public boolean isPushable() {
		return false;
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(DATA_MODE, GhostTraversalMode.NORMAL.id());
	}

	@Override
	public void addAdditionalSaveData(CompoundTag tag) {
		super.addAdditionalSaveData(tag);
		tag.putInt("ExtractorX", this.extractorPos.getX());
		tag.putInt("ExtractorY", this.extractorPos.getY());
		tag.putInt("ExtractorZ", this.extractorPos.getZ());
		tag.putInt("TraversalMode", this.getTraversalMode().id());
		if (this.targetId != null) {
			tag.putUUID("Target", this.targetId);
		}
	}

	@Override
	public void readAdditionalSaveData(CompoundTag tag) {
		super.readAdditionalSaveData(tag);
		this.extractorPos = new BlockPos(tag.getInt("ExtractorX"), tag.getInt("ExtractorY"), tag.getInt("ExtractorZ"));
		this.setTraversalMode(GhostTraversalMode.byId(tag.getInt("TraversalMode")));
		if (tag.hasUUID("Target")) {
			this.targetId = tag.getUUID("Target");
		}
	}
}
