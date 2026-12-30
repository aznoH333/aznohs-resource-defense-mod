package resourcedefense.entity;

import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import resourcedefense.turret.DefenseStats;
import resourcedefense.turret.TurretTier;

public class StoneGuardianEntity extends CombatUnit {
	private static final EntityDataAccessor<Integer> DATA_TIER = SynchedEntityData.defineId(StoneGuardianEntity.class, EntityDataSerializers.INT);
	private double stepDistance;

	public StoneGuardianEntity(EntityType<? extends StoneGuardianEntity> type, Level level) {
		super(type, level);
		this.splashDamage = 1.0;
		this.projectileSpeed = 3.0;
		this.projectileRange = 5.0;
		this.attackRange = DefenseStats.GUARDIAN_ATTACK_RANGE;
		this.attackSpeed = 1.0;
		this.objectType = ObjectType.GUARDIAN;
		this.targets = EnumSet.of(ObjectType.ENEMY);
		this.movementSpeed = 2.0;
		this.fallSpeed = 4.0;
		this.climbSpeed = 1.0;
		this.guardPosition = null;
		this.guardRange = DefenseStats.GUARDIAN_GUARD_RANGE;
		this.hurtSound = SoundEvents.IRON_GOLEM_HURT;
		this.configure(TurretTier.COPPER);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return createCombatAttributes(20.0, 2.0);
	}

	public void configure(TurretTier tier) {
		this.entityData.set(DATA_TIER, tier.ordinal());
		int extra = tier.extraLevels();
		this.maxHp = 20.0F + 5.0F * extra;
		this.damage = 4.0F + 3.0F * extra;
		this.hp = this.maxHp;
		if (this.getAttribute(Attributes.MAX_HEALTH) != null) {
			this.applyMaxHealth();
		}
	}

	public TurretTier getGuardianTier() {
		return TurretTier.byId(this.entityData.get(DATA_TIER));
	}

	public void bind(BlockPos extractorPos, Vec3 spawnPos) {
		super.bind(extractorPos);
		this.guardPosition = spawnPos;
	}

	@Override
	public void tick() {
		double previousX = this.getX();
		double previousZ = this.getZ();
		super.tick();
		if (this.level().isClientSide) {
			return;
		}
		double dx = this.getX() - previousX;
		double dz = this.getZ() - previousZ;
		this.stepDistance += Math.sqrt(dx * dx + dz * dz);
		if (this.stepDistance >= 0.7) {
			this.stepDistance = 0.0;
			this.playStepSound(this.blockPosition(), this.level().getBlockState(this.blockPosition().below()));
		}
	}

	@Override
	protected void playAttackSound() {
		this.playSound(SoundEvents.IRON_GOLEM_ATTACK, 1.0F, 1.0F);
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.IRON_GOLEM_DEATH;
	}

	@Override
	protected void playStepSound(BlockPos pos, BlockState state) {
		this.playSound(SoundEvents.IRON_GOLEM_STEP, 0.6F, 1.0F);
	}

	@Override
	public boolean hurt(DamageSource source, float amount) {
		boolean damaged = super.hurt(source, amount);
		if (damaged && this.getHealth() > 0.0F && this.getHealth() < this.getMaxHealth() * 0.5F && this.random.nextInt(4) == 0) {
			this.playSound(SoundEvents.IRON_GOLEM_DAMAGE, 1.0F, 1.0F);
		}
		return damaged;
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(DATA_TIER, TurretTier.COPPER.ordinal());
	}

	@Override
	public void addAdditionalSaveData(CompoundTag tag) {
		super.addAdditionalSaveData(tag);
		tag.putInt("GuardianTier", this.getGuardianTier().ordinal());
	}

	@Override
	public void readAdditionalSaveData(CompoundTag tag) {
		super.readAdditionalSaveData(tag);
		float health = this.getHealth();
		this.configure(TurretTier.byId(tag.getInt("GuardianTier")));
		this.setHealth(health);
		this.hp = health;
	}
}
