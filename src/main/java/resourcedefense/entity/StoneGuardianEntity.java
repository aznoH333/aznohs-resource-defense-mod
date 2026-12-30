package resourcedefense.entity;

import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import resourcedefense.turret.TurretTier;

public class StoneGuardianEntity extends CombatUnit {
	private static final EntityDataAccessor<Integer> DATA_TIER = SynchedEntityData.defineId(StoneGuardianEntity.class, EntityDataSerializers.INT);

	public StoneGuardianEntity(EntityType<? extends StoneGuardianEntity> type, Level level) {
		super(type, level);
		this.splashDamage = 1.0;
		this.projectileSpeed = 3.0;
		this.projectileRange = 5.0;
		this.attackRange = 1.0;
		this.attackSpeed = 1.0;
		this.objectType = ObjectType.GUARDIAN;
		this.targets = EnumSet.of(ObjectType.ENEMY);
		this.movementSpeed = 2.0;
		this.fallSpeed = 4.0;
		this.climbSpeed = 1.0;
		this.guardPosition = null;
		this.guardRange = 10.0;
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
