package resourcedefense.entity;

import java.util.EnumSet;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.level.Level;
import resourcedefense.turret.DefenseStats;
import resourcedefense.turret.TurretKind;
import resourcedefense.turret.TurretTier;

public class StoneTurretEntity extends CombatUnit {
	private static final EntityDataAccessor<Integer> DATA_KIND = SynchedEntityData.defineId(StoneTurretEntity.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Integer> DATA_TIER = SynchedEntityData.defineId(StoneTurretEntity.class, EntityDataSerializers.INT);

	public StoneTurretEntity(EntityType<? extends StoneTurretEntity> type, Level level) {
		super(type, level);
		this.objectType = ObjectType.TURRET;
		this.targets = EnumSet.of(ObjectType.ENEMY);
		this.movementSpeed = 0.0;
		this.fallSpeed = 0.0;
		this.climbSpeed = 0.0;
		this.guardPosition = null;
		this.guardRange = null;
		this.configure(TurretKind.BOW, TurretTier.COPPER);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return createCombatAttributes(15.0, 0.0);
	}

	public void configure(TurretKind kind, TurretTier tier) {
		this.entityData.set(DATA_KIND, kind.ordinal());
		this.entityData.set(DATA_TIER, tier.ordinal());
		int extra = tier.extraLevels();
		this.projectileRange = 8.0;
		this.minimumRange = 0.0;
		this.fireInArch = false;
		this.homes = false;
		this.splashDamage = 0.0;
		this.projectileSpeed = 9.0 * 1.3;
		this.explodeSound = false;
		switch (kind) {
			case BOW -> {
				this.maxHp = 15.0F + 3.0F * extra;
				this.damage = 2.0F + extra;
				this.attackSpeed = attacksPerSecond(1.0);
				this.homes = true;
			}
			case MORTAR -> {
				this.maxHp = 15.0F + 3.0F * extra;
				this.damage = 7.0F + 2.0F * extra;
				this.attackSpeed = attacksPerSecond(3.0);
				this.splashDamage = 2.0;
				this.fireInArch = true;
				this.projectileSpeed = 20.0;
				this.explodeSound = true;
			}
			case XBOW -> {
				this.maxHp = 10.0F + 2.0F * extra;
				this.damage = 3.0F + 2.0F * extra;
				this.attackSpeed = attacksPerSecond(2.0);
				this.homes = true;
			}
			case BOMB -> {
				this.maxHp = 20.0F + 5.0f * extra;
				this.damage = 2.0F + extra;
				this.attackSpeed = attacksPerSecond(1.2);
				this.splashDamage = 2.0;
				this.explodeSound = true;
			}
		}
		this.attackRange = DefenseStats.turretAttackRange(kind, tier);
		this.minimumRange = DefenseStats.turretMinimumRange(kind);
		this.projectileRange = Math.max(this.projectileRange, this.attackRange);
		this.hp = this.maxHp;
		if (this.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH) != null) {
			this.applyMaxHealth();
		}
	}

	private static double attacksPerSecond(double secondsPerShot) {
		return 1.0 / secondsPerShot;
	}

	public TurretKind getTurretKind() {
		return TurretKind.byId(this.entityData.get(DATA_KIND));
	}

	public TurretTier getTurretTier() {
		return TurretTier.byId(this.entityData.get(DATA_TIER));
	}

	@Override
	protected double shootHeight() {
		return this.getTurretKind() == TurretKind.MORTAR ? 0.7 : 0.4;
	}

	@Override
	protected void playAttackSound() {
		SoundEvent sound = switch (this.getTurretKind()) {
			case MORTAR, BOMB -> SoundEvents.FIRECHARGE_USE;
			case BOW, XBOW -> SoundEvents.DISPENSER_LAUNCH;
		};
		this.playSound(sound, 1.0F, 1.0F / (this.random.nextFloat() * 0.4F + 0.8F));
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(DATA_KIND, TurretKind.BOW.ordinal());
		builder.define(DATA_TIER, TurretTier.COPPER.ordinal());
	}

	@Override
	public void addAdditionalSaveData(CompoundTag tag) {
		super.addAdditionalSaveData(tag);
		tag.putInt("TurretKind", this.getTurretKind().ordinal());
		tag.putInt("TurretTier", this.getTurretTier().ordinal());
	}

	@Override
	public void readAdditionalSaveData(CompoundTag tag) {
		super.readAdditionalSaveData(tag);
		float health = this.getHealth();
		this.configure(TurretKind.byId(tag.getInt("TurretKind")), TurretTier.byId(tag.getInt("TurretTier")));
		this.setHealth(health);
		this.hp = health;
	}
}
