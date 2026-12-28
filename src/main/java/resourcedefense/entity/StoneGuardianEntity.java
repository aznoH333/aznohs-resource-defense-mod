package resourcedefense.entity;

import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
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
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import resourcedefense.event.ExtractionEventTracker;

public class StoneGuardianEntity extends Mob implements RangedAttackMob {
	public static final double MOVE_SPEED = 2.0 / 20.0;
	public static final double CLIMB_SPEED = 1.0 / 20.0;
	public static final double VERTICAL_FOLLOW_SPEED = 2.0 / 20.0;
	public static final double FALL_SPEED = 4.0 / 20.0;
	public static final double ATTACK_RANGE = 5.0;
	public static final double LEASH_RANGE = 10.0;
	public static final int AI_INTERVAL = 10;
	public static final int ATTACK_COOLDOWN_TICKS = 20;

	private static final EntityDataAccessor<Integer> DATA_MODE = SynchedEntityData.defineId(StoneGuardianEntity.class, EntityDataSerializers.INT);

	private BlockPos extractorPos = BlockPos.ZERO;
	private Vec3 spawnPos = Vec3.ZERO;
	@Nullable
	private UUID targetId;
	private int attackCooldown;
	private List<Vec3> path = List.of();
	private int pathIndex;
	private boolean returningHome;

	public StoneGuardianEntity(EntityType<? extends StoneGuardianEntity> type, Level level) {
		super(type, level);
		this.setNoAi(true);
		this.setNoGravity(true);
		this.noPhysics = false;
		this.setPersistenceRequired();
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Mob.createMobAttributes()
			.add(Attributes.MAX_HEALTH, 20.0)
			.add(Attributes.MOVEMENT_SPEED, 0.2)
			.add(Attributes.FOLLOW_RANGE, LEASH_RANGE);
	}

	public void bind(BlockPos extractorPos, Vec3 spawnPos) {
		this.extractorPos = extractorPos.immutable();
		this.spawnPos = spawnPos;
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

	private void updateAi() {
		LivingEntity target = this.findClosestGhost();
		if (target == null) {
			this.targetId = null;
			this.returningHome = true;
			this.repathHome();
			if (this.shouldStayInClimb()) {
				this.setTraversalMode(GhostTraversalMode.CLIMB);
			} else {
				this.setTraversalMode(GhostTraversalMode.NORMAL);
			}
			return;
		}

		this.returningHome = false;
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
		Vec3 steer = this.currentSteerPoint();
		if (steer == null) {
			this.setDeltaMovement(Vec3.ZERO);
			return;
		}
		this.facePosition(steer.x, steer.z);

		LivingEntity target = this.findCurrentTarget();
		if (target != null && this.distanceTo(target) <= ATTACK_RANGE) {
			this.setDeltaMovement(Vec3.ZERO);
			return;
		}

		if (this.returningHome && this.distanceToSqr(this.spawnPos) <= 0.35 * 0.35) {
			this.setDeltaMovement(Vec3.ZERO);
			this.setTraversalMode(GhostTraversalMode.NORMAL);
			return;
		}

		if (this.getTraversalMode() == GhostTraversalMode.CLIMB) {
			this.applyClimbMovement(steer);
		} else {
			this.applyNormalMovement(steer);
		}
	}

	@Nullable
	private Vec3 currentSteerPoint() {
		if (this.returningHome) {
			this.advancePath();
			if (this.pathIndex < this.path.size()) {
				return this.path.get(this.pathIndex);
			}
			return this.spawnPos;
		}
		LivingEntity target = this.findCurrentTarget();
		if (target == null) {
			return null;
		}
		return this.steeringPoint(target);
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

	private void repathHome() {
		this.path = GhostPathfinder.findPath(this.level(), this, this.spawnPos);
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
		if (this.returningHome) {
			return new Vec3(this.spawnPos.x - this.getX(), 0.0, this.spawnPos.z - this.getZ());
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
			this.performRangedAttack(target, 1.0F);
			this.attackCooldown = ATTACK_COOLDOWN_TICKS;
		}
	}

	@Override
	public void performRangedAttack(LivingEntity target, float pullProgress) {
		if (this.isInsideBlock()) {
			return;
		}
		DebugGhostProjectile projectile = new DebugGhostProjectile(this.level(), this);
		projectile.bind(this.extractorPos, true);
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
		if (this.returningHome) {
			return null;
		}
		if (this.targetId == null || !(this.level() instanceof ServerLevel serverLevel)) {
			return this.findClosestGhost();
		}
		Entity entity = serverLevel.getEntity(this.targetId);
		if (entity instanceof DebugGhostEntity ghost && ghost.isAlive() && this.isWithinLeash(ghost)) {
			return ghost;
		}
		return this.findClosestGhost();
	}

	@Nullable
	private LivingEntity findClosestGhost() {
		if (!(this.level() instanceof ServerLevel serverLevel)) {
			return null;
		}
		AABB search = new AABB(this.spawnPos, this.spawnPos).inflate(LEASH_RANGE);
		LivingEntity closest = null;
		double closestDist = Double.MAX_VALUE;
		for (DebugGhostEntity ghost : serverLevel.getEntitiesOfClass(DebugGhostEntity.class, search, candidate -> candidate.isAlive() && this.isWithinLeash(candidate))) {
			double dist = this.distanceToSqr(ghost);
			if (dist < closestDist) {
				closest = ghost;
				closestDist = dist;
			}
		}
		return closest;
	}

	private boolean isWithinLeash(LivingEntity entity) {
		return entity.distanceToSqr(this.spawnPos) <= LEASH_RANGE * LEASH_RANGE;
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
		tag.putDouble("SpawnX", this.spawnPos.x);
		tag.putDouble("SpawnY", this.spawnPos.y);
		tag.putDouble("SpawnZ", this.spawnPos.z);
		tag.putInt("TraversalMode", this.getTraversalMode().id());
		if (this.targetId != null) {
			tag.putUUID("Target", this.targetId);
		}
	}

	@Override
	public void readAdditionalSaveData(CompoundTag tag) {
		super.readAdditionalSaveData(tag);
		this.extractorPos = new BlockPos(tag.getInt("ExtractorX"), tag.getInt("ExtractorY"), tag.getInt("ExtractorZ"));
		this.spawnPos = new Vec3(tag.getDouble("SpawnX"), tag.getDouble("SpawnY"), tag.getDouble("SpawnZ"));
		this.setTraversalMode(GhostTraversalMode.byId(tag.getInt("TraversalMode")));
		if (tag.hasUUID("Target")) {
			this.targetId = tag.getUUID("Target");
		}
	}
}
