package resourcedefense.entity;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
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
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;
import resourcedefense.event.ExtractionEventTracker;
import resourcedefense.event.ExtractionZone;

public abstract class CombatUnit extends Mob implements RangedAttackMob {
	public static final int AI_INTERVAL = 10;
	public static final int POST_TELEPORT_NO_GRAVITY_TICKS = 40;
	public static final double VERTICAL_FOLLOW_SPEED = 2.0;

	private static final EntityDataAccessor<Integer> DATA_MODE = SynchedEntityData.defineId(CombatUnit.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<BlockPos> DATA_EXTRACTOR_POS = SynchedEntityData.defineId(CombatUnit.class, EntityDataSerializers.BLOCK_POS);

	protected float hp;
	protected float maxHp;
	protected float damage;
	protected double splashDamage;
	protected double projectileSpeed;
	protected double projectileRange;
	protected double attackRange;
	protected double minimumRange;
	protected double attackSpeed;
	protected boolean fireInArch;
	protected boolean homes;
	protected boolean explodeSound;
	@Nullable
	protected SoundEvent hurtSound;
	protected ObjectType objectType;
	protected Set<ObjectType> targets = EnumSet.noneOf(ObjectType.class);
	protected double movementSpeed;
	protected double fallSpeed;
	protected double climbSpeed;
	@Nullable
	protected Vec3 guardPosition;
	@Nullable
	protected Double guardRange;

	@Nullable
	private UUID targetId;
	private int attackCooldown;
	private int postTeleportNoGravityTicks;
	private List<Vec3> path = List.of();
	private int pathIndex;
	private boolean returningHome;

	protected CombatUnit(EntityType<? extends CombatUnit> type, Level level) {
		super(type, level);
		this.setNoAi(true);
		this.setNoGravity(true);
		this.noPhysics = false;
		this.setPersistenceRequired();
	}

	protected static AttributeSupplier.Builder createCombatAttributes(double maxHp, double movementSpeed) {
		return Mob.createMobAttributes()
			.add(Attributes.MAX_HEALTH, maxHp)
			.add(Attributes.MOVEMENT_SPEED, movementSpeed > 0.0 ? 0.2 : 0.0)
			.add(Attributes.KNOCKBACK_RESISTANCE, movementSpeed > 0.0 ? 0.0 : 1.0)
			.add(Attributes.FOLLOW_RANGE, 64.0);
	}

	protected void applyMaxHealth() {
		if (this.getAttribute(Attributes.MAX_HEALTH) != null) {
			this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(this.maxHp);
		}
		this.setHealth(this.maxHp);
		this.hp = this.maxHp;
	}

	public void bind(BlockPos extractorPos) {
		this.entityData.set(DATA_EXTRACTOR_POS, extractorPos.immutable());
	}

	public BlockPos getExtractorPos() {
		return this.entityData.get(DATA_EXTRACTOR_POS);
	}

	public ObjectType getObjectType() {
		return this.objectType;
	}

	public Set<ObjectType> getTargets() {
		return this.targets;
	}

	public float getHp() {
		return this.getHealth();
	}

	public float getMaxHp() {
		return this.maxHp;
	}

	public GhostTraversalMode getTraversalMode() {
		return GhostTraversalMode.byId(this.entityData.get(DATA_MODE));
	}

	protected void setTraversalMode(GhostTraversalMode mode) {
		this.entityData.set(DATA_MODE, mode.id());
	}

	protected boolean canMove() {
		return this.movementSpeed > 0.0;
	}

	protected boolean isGuarding() {
		return this.guardPosition != null && this.guardRange != null;
	}

	protected double shootHeight() {
		return this.getBbHeight() * 0.5;
	}

	protected void configureEnemy(float maxHp, float damage, double splashDamage, double attackRange, double attackSpeed, double movementSpeed) {
		this.maxHp = maxHp;
		this.hp = maxHp;
		this.damage = damage;
		this.splashDamage = splashDamage;
		this.projectileSpeed = 6.0;
		this.projectileRange = Math.max(5.0, attackRange);
		this.attackRange = attackRange;
		this.attackSpeed = attackSpeed;
		this.objectType = ObjectType.ENEMY;
		this.targets = EnumSet.of(ObjectType.EXTRACTOR, ObjectType.PLAYER, ObjectType.TURRET, ObjectType.GUARDIAN);
		this.movementSpeed = movementSpeed;
		this.fallSpeed = 4.0;
		this.climbSpeed = 1.0;
		this.guardPosition = null;
		this.guardRange = null;
	}

	protected void spawnModeParticles() {
		if (this.objectType != ObjectType.ENEMY || this.getTraversalMode() == GhostTraversalMode.NORMAL) {
			return;
		}
		DustParticleOptions particle = this.getTraversalMode() == GhostTraversalMode.CHEAT
			? new DustParticleOptions(new Vector3f(1.0F, 0.9F, 0.15F), 1.0F)
			: new DustParticleOptions(new Vector3f(1.0F, 0.15F, 0.15F), 1.0F);
		for (int i = 0; i < 3; i++) {
			this.level().addParticle(
				particle,
				this.getX() + (this.random.nextDouble() - 0.5) * this.getBbWidth(),
				this.getY() + this.random.nextDouble() * this.getBbHeight() * 0.4,
				this.getZ() + (this.random.nextDouble() - 0.5) * this.getBbWidth(),
				0.0,
				0.01,
				0.0
			);
		}
	}

	@Override
	public void tick() {
		super.tick();
		this.setNoGravity(true);
		this.hp = this.getHealth();

		if (this.isDeadOrDying()) {
			this.setDeltaMovement(Vec3.ZERO);
			return;
		}

		if (!this.canMove()) {
			this.noPhysics = this.objectType == ObjectType.EXTRACTOR;
			this.setDeltaMovement(Vec3.ZERO);
			if (this.level().isClientSide) {
				this.updateSwingTime();
				return;
			}
			this.tickStationaryCombat();
			return;
		}

		this.noPhysics = this.getTraversalMode() != GhostTraversalMode.NORMAL;
		if (this.level().isClientSide) {
			this.updateAnimationState();
			this.spawnModeParticles();
			return;
		}

		if (this.attackCooldown > 0) {
			this.attackCooldown--;
		}
		if (this.postTeleportNoGravityTicks > 0) {
			this.postTeleportNoGravityTicks--;
		}
		if (this.tickCount % AI_INTERVAL == 0) {
			this.updateAi();
		}
		this.applyModeMovement();
		this.moveWithCustomMotion();
		this.updateAnimationState();
	}

	private void tickStationaryCombat() {
		if (this.isDeadOrDying()) {
			return;
		}
		if (this.attackCooldown > 0) {
			this.attackCooldown--;
		}
		if (this.targets.isEmpty() || this.attackRange <= 0.0 || this.damage <= 0.0F) {
			return;
		}
		LivingEntity target = this.findClosestTarget();
		if (target == null) {
			return;
		}
		this.faceTarget(target);
		if (this.attackCooldown <= 0 && this.inAttackRange(target) && this.canTurretShootAt(target)) {
			this.performRangedAttack(target, 1.0F);
			this.attackCooldown = this.attackCooldownTicks();
		}
	}

	private void updateAnimationState() {
		this.calculateEntityAnimation(false);
		this.updateSwingTime();
	}

	private void updateAi() {
		if (this.isDeadOrDying()) {
			return;
		}
		LivingEntity target = this.findClosestTarget();
		if (target == null) {
			this.targetId = null;
			this.clearPath();
			if (this.isGuarding()) {
				this.returningHome = true;
				this.repathHome();
				this.setTraversalMode(this.shouldStayInClimb() ? GhostTraversalMode.CLIMB : GhostTraversalMode.NORMAL);
				return;
			}
			this.returningHome = false;
			this.setDeltaMovement(Vec3.ZERO);
			this.setTraversalMode(GhostTraversalMode.NORMAL);
			return;
		}

		this.returningHome = false;
		this.targetId = target.getUUID();
		this.faceTarget(target);

		if (this.inAttackRange(target)) {
			this.setDeltaMovement(Vec3.ZERO);
			this.clearPath();
			this.setTraversalMode(GhostTraversalMode.NORMAL);
			this.tryShoot(target);
			return;
		}

		if (this.horizontalDistanceTo(target) <= this.attackRange && target.getY() > this.getY()) {
			this.snapIntoAttackRange(target);
			this.setDeltaMovement(Vec3.ZERO);
			this.clearPath();
			this.setTraversalMode(GhostTraversalMode.NORMAL);
			this.tryShoot(target);
			return;
		}

		this.repath(target);
		this.setTraversalMode(this.shouldStayInClimb() ? GhostTraversalMode.CLIMB : GhostTraversalMode.NORMAL);
	}

	private void applyModeMovement() {
		Vec3 steer = this.currentSteerPoint();
		if (steer == null) {
			this.setDeltaMovement(Vec3.ZERO);
			return;
		}
		this.facePosition(steer.x, steer.z);

		LivingEntity target = this.findCurrentTarget();
		if (target != null && this.inAttackRange(target)) {
			this.setDeltaMovement(Vec3.ZERO);
			return;
		}

		if (this.returningHome && this.guardPosition != null && this.distanceToSqr(this.guardPosition) <= 0.35 * 0.35) {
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
		if (this.returningHome && this.guardPosition != null) {
			this.advancePath();
			if (this.pathIndex < this.path.size()) {
				return this.path.get(this.pathIndex);
			}
			return this.guardPosition;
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
			this.setDeltaMovement(0.0, this.perTick(this.climbSpeed), 0.0);
			return;
		}

		this.setPos(this.getX(), Math.max(this.getY(), destinationY), this.getZ());
		this.moveHorizontallyToward(steer);
	}

	private void moveHorizontallyToward(Vec3 steer) {
		Vec3 horizontal = new Vec3(steer.x - this.getX(), 0.0, steer.z - this.getZ());
		if (horizontal.lengthSqr() > 1.0E-4) {
			this.setDeltaMovement(horizontal.normalize().scale(this.perTick(this.movementSpeed)));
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
		double followSpeed = this.perTick(VERTICAL_FOLLOW_SPEED);

		if (this.isInsideBlock()) {
			vertical = followSpeed;
		} else if (step == 1 && this.getY() < ahead - 0.01) {
			vertical = followSpeed;
		} else if (!this.hasGroundBelow()) {
			vertical = this.postTeleportNoGravityTicks > 0 ? 0.0 : -this.perTick(this.fallSpeed);
		} else if (current != Integer.MIN_VALUE && this.getY() < current - 0.01) {
			vertical = followSpeed;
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
		if (this.guardPosition == null) {
			this.clearPath();
			return;
		}
		this.path = GhostPathfinder.findPath(this.level(), this, this.guardPosition);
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
		if (this.returningHome && this.guardPosition != null) {
			return new Vec3(this.guardPosition.x - this.getX(), 0.0, this.guardPosition.z - this.getZ());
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
		Vec3 offset = this.position().subtract(target.position());
		if (offset.lengthSqr() < 1.0E-6) {
			offset = new Vec3(0.0, -1.0, 0.0);
		}
		Vec3 snapped = target.position().add(offset.normalize().scale(this.attackRange));
		this.setPos(snapped.x, snapped.y, snapped.z);
		this.postTeleportNoGravityTicks = POST_TELEPORT_NO_GRAVITY_TICKS;
	}

	private void tryShoot(LivingEntity target) {
		if (this.attackCooldown <= 0 && !this.isInsideBlock() && this.inAttackRange(target)) {
			this.performRangedAttack(target, 1.0F);
			this.attackCooldown = this.attackCooldownTicks();
		}
	}

	private boolean inAttackRange(LivingEntity target) {
		double distance = this.distanceTo(target);
		if (distance > this.attackRange + 1.0E-3) {
			return false;
		}
		return this.minimumRange <= 0.0 || distance + 1.0E-3 >= this.minimumRange;
	}

	private Vec3 arcVelocity(Vec3 from, Vec3 to) {
		Vec3 delta = to.subtract(from);
		double horizontal = Math.sqrt(delta.x * delta.x + delta.z * delta.z);
		double flightTicks = Math.max(10.0, horizontal / Math.max(0.12, this.perTick(this.projectileSpeed) * 0.55));
		double gravity = DebugGhostProjectile.ARCH_GRAVITY;
		return new Vec3(
			delta.x / flightTicks,
			(delta.y + 0.5 * gravity * flightTicks * flightTicks) / flightTicks,
			delta.z / flightTicks
		);
	}

	@Override
	public void performRangedAttack(LivingEntity target, float pullProgress) {
		if (this.isDeadOrDying() || this.isInsideBlock() || this.damage <= 0.0F || this.projectileSpeed <= 0.0) {
			return;
		}
		DebugGhostProjectile projectile = new DebugGhostProjectile(this.level(), this);
		projectile.bind(this, target);
		Vec3 from = this.position().add(0.0, this.shootHeight(), 0.0);
		Vec3 to = target.position().add(0.0, target.getBbHeight() * 0.5, 0.0);
		Vec3 direction = to.subtract(from);
		if (direction.lengthSqr() < 1.0E-6) {
			return;
		}
		if (this.fireInArch) {
			direction = this.arcVelocity(from, to);
		} else {
			direction = direction.normalize().scale(this.perTick(this.projectileSpeed));
		}
		projectile.setPos(from.x, from.y, from.z);
		projectile.setDeltaMovement(direction);
		this.level().addFreshEntity(projectile);
		ExtractionEventTracker.track(this.level(), this.getExtractorPos(), projectile.getUUID());
		this.playAttackSound();
		this.swing(InteractionHand.MAIN_HAND);
	}

	protected void playAttackSound() {
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return this.hurtSound;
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

	protected boolean isInsideBlock() {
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
			return this.findClosestTarget();
		}
		Entity entity = serverLevel.getEntity(this.targetId);
		if (entity instanceof LivingEntity living && living.isAlive() && this.isValidTarget(living)) {
			return living;
		}
		return this.findClosestTarget();
	}

	@Nullable
	protected LivingEntity findClosestTarget() {
		if (!(this.level() instanceof ServerLevel serverLevel) || this.targets.isEmpty()) {
			return null;
		}

		AABB search = this.searchBox(serverLevel);
		LivingEntity closest = null;
		double closestDist = Double.MAX_VALUE;

		if (this.targets.contains(ObjectType.EXTRACTOR)) {
			Entity core = ExtractionEventTracker.coreAt(serverLevel, this.getExtractorPos());
			if (core instanceof LivingEntity living && this.isValidTarget(living)) {
				closest = living;
				closestDist = this.distanceToSqr(living);
			}
		}

		if (this.targets.contains(ObjectType.PLAYER)) {
			for (Player player : serverLevel.getEntitiesOfClass(Player.class, search, candidate -> candidate.isAlive() && !candidate.isSpectator())) {
				double dist = this.distanceToSqr(player);
				if (dist < closestDist) {
					closest = player;
					closestDist = dist;
				}
			}
		}

		for (CombatUnit unit : serverLevel.getEntitiesOfClass(CombatUnit.class, search, candidate -> candidate.isAlive() && this.isValidTarget(candidate))) {
			double dist = this.distanceToSqr(unit);
			if (dist < closestDist) {
				closest = unit;
				closestDist = dist;
			}
		}

		return closest;
	}

	private AABB searchBox(ServerLevel serverLevel) {
		if (this.isGuarding()) {
			return new AABB(this.guardPosition, this.guardPosition).inflate(this.guardRange);
		}
		if (!this.canMove()) {
			return this.getBoundingBox().inflate(this.attackRange);
		}
		ExtractionZone zone = ExtractionEventTracker.zoneAt(serverLevel, this.getExtractorPos());
		return zone != null ? zone.aabb().inflate(8.0) : this.getBoundingBox().inflate(32.0);
	}

	private boolean isValidTarget(LivingEntity candidate) {
		if (!candidate.isAlive() || candidate == this) {
			return false;
		}
		ObjectType type = ObjectType.of(candidate);
		if (type == null || !this.targets.contains(type)) {
			return false;
		}
		if (candidate instanceof Player player && player.isSpectator()) {
			return false;
		}
		if (candidate instanceof CombatUnit unit && !unit.getExtractorPos().equals(this.getExtractorPos()) && type != ObjectType.EXTRACTOR) {
			return false;
		}
		if (this.isGuarding() && !this.isWithinGuardRange(candidate)) {
			return false;
		}
		if (!this.canMove() && !this.inAttackRange(candidate)) {
			return false;
		}
		if (this.objectType == ObjectType.TURRET && !this.canTurretShootAt(candidate)) {
			return false;
		}
		if (this.canMove() && this.minimumRange > 0.0 && this.distanceTo(candidate) < this.minimumRange) {
			return false;
		}
		return true;
	}

	private boolean canTurretShootAt(LivingEntity target) {
		return this.objectType != ObjectType.TURRET || this.fireInArch || this.hasLineOfSightTo(target);
	}

	private boolean hasLineOfSightTo(LivingEntity target) {
		Vec3 from = this.position().add(0.0, this.shootHeight(), 0.0);
		Vec3 to = target.position().add(0.0, target.getBbHeight() * 0.5, 0.0);
		BlockHitResult hit = this.level().clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
		return hit.getType() == HitResult.Type.MISS;
	}

	private boolean isWithinGuardRange(LivingEntity entity) {
		return this.guardPosition != null
			&& this.guardRange != null
			&& entity.distanceToSqr(this.guardPosition) <= this.guardRange * this.guardRange;
	}

	private void faceTarget(LivingEntity target) {
		this.facePosition(target.getX(), target.getZ());
		this.getLookControl().setLookAt(target, 30.0F, 30.0F);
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

	private int attackCooldownTicks() {
		if (this.attackSpeed <= 0.0) {
			return Integer.MAX_VALUE;
		}
		return Math.max(1, (int) Math.round(20.0 / this.attackSpeed));
	}

	private double perTick(double blocksPerSecond) {
		return blocksPerSecond / 20.0;
	}

	@Override
	public boolean isPushable() {
		return false;
	}

	@Override
	public boolean isInWall() {
		return false;
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(DATA_MODE, GhostTraversalMode.NORMAL.id());
		builder.define(DATA_EXTRACTOR_POS, BlockPos.ZERO);
	}

	@Override
	public void addAdditionalSaveData(CompoundTag tag) {
		super.addAdditionalSaveData(tag);
		BlockPos extractorPos = this.getExtractorPos();
		tag.putInt("ExtractorX", extractorPos.getX());
		tag.putInt("ExtractorY", extractorPos.getY());
		tag.putInt("ExtractorZ", extractorPos.getZ());
		tag.putInt("TraversalMode", this.getTraversalMode().id());
		if (this.targetId != null) {
			tag.putUUID("Target", this.targetId);
		}
		if (this.guardPosition != null) {
			tag.putDouble("GuardX", this.guardPosition.x);
			tag.putDouble("GuardY", this.guardPosition.y);
			tag.putDouble("GuardZ", this.guardPosition.z);
		}
		if (this.guardRange != null) {
			tag.putDouble("GuardRange", this.guardRange);
		}
	}

	@Override
	public void readAdditionalSaveData(CompoundTag tag) {
		super.readAdditionalSaveData(tag);
		this.bind(new BlockPos(tag.getInt("ExtractorX"), tag.getInt("ExtractorY"), tag.getInt("ExtractorZ")));
		this.setTraversalMode(GhostTraversalMode.byId(tag.getInt("TraversalMode")));
		if (tag.hasUUID("Target")) {
			this.targetId = tag.getUUID("Target");
		}
		if (tag.contains("GuardX")) {
			this.guardPosition = new Vec3(tag.getDouble("GuardX"), tag.getDouble("GuardY"), tag.getDouble("GuardZ"));
		}
		if (tag.contains("GuardRange")) {
			this.guardRange = tag.getDouble("GuardRange");
		}
		this.hp = this.getHealth();
	}
}
