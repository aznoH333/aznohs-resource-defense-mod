package resourcedefense.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import resourcedefense.extractor.ExtractorTier;

public class ExtractionCoreEntity extends Mob {
	private static final EntityDataAccessor<BlockPos> DATA_EXTRACTOR_POS = SynchedEntityData.defineId(ExtractionCoreEntity.class, EntityDataSerializers.BLOCK_POS);
	private static final EntityDataAccessor<Integer> DATA_TIER = SynchedEntityData.defineId(ExtractionCoreEntity.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Integer> DATA_WAVE_REMAINING = SynchedEntityData.defineId(ExtractionCoreEntity.class, EntityDataSerializers.INT);

	public ExtractionCoreEntity(EntityType<? extends ExtractionCoreEntity> type, Level level) {
		super(type, level);
		this.setNoAi(true);
		this.setNoGravity(true);
		this.noPhysics = true;
		this.setPersistenceRequired();
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Mob.createMobAttributes()
			.add(Attributes.MAX_HEALTH, 50.0)
			.add(Attributes.MOVEMENT_SPEED, 0.0)
			.add(Attributes.KNOCKBACK_RESISTANCE, 1.0);
	}

	public void bind(BlockPos extractorPos, ExtractorTier tier) {
		this.entityData.set(DATA_EXTRACTOR_POS, extractorPos.immutable());
		this.entityData.set(DATA_TIER, tier.id());
		this.entityData.set(DATA_WAVE_REMAINING, tier.waveDurationTicks());
		if (this.getAttribute(Attributes.MAX_HEALTH) != null) {
			this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(tier.coreHealth());
		}
		this.setHealth(tier.coreHealth());
	}

	public BlockPos getExtractorPos() {
		return this.entityData.get(DATA_EXTRACTOR_POS);
	}

	public ExtractorTier getTier() {
		return ExtractorTier.byId(this.entityData.get(DATA_TIER));
	}

	public int getWaveRemainingTicks() {
		return this.entityData.get(DATA_WAVE_REMAINING);
	}

	public void setWaveRemainingTicks(int ticks) {
		this.entityData.set(DATA_WAVE_REMAINING, Math.max(0, ticks));
	}

	@Override
	public void tick() {
		super.tick();
		this.setDeltaMovement(0.0, 0.0, 0.0);
		BlockPos extractorPos = this.getExtractorPos();
		this.setPos(extractorPos.getX() + 0.5, extractorPos.getY() + 0.15, extractorPos.getZ() + 0.5);
		if (this.level().isClientSide) {
			this.spawnProgressParticles(extractorPos);
		}
	}

	private void spawnProgressParticles(BlockPos extractorPos) {
		double centerX = extractorPos.getX() + 0.5;
		double centerZ = extractorPos.getZ() + 0.5;
		this.level().addParticle(
			ParticleTypes.END_ROD,
			centerX,
			extractorPos.getY() + 1.15,
			centerZ,
			0.0,
			0.02,
			0.0
		);

		for (int i = 0; i < 6; i++) {
			double angle = this.random.nextDouble() * Math.PI * 2.0;
			double radius = 0.55 + this.random.nextDouble() * 0.35;
			this.level().addParticle(
				DustParticleOptions.REDSTONE,
				centerX + Math.cos(angle) * radius,
				extractorPos.getY() + 1.05 + this.random.nextDouble() * 0.55,
				centerZ + Math.sin(angle) * radius,
				0.0,
				0.0,
				0.0
			);
		}
	}

	@Override
	public boolean isPushable() {
		return false;
	}

	@Override
	public boolean causeFallDamage(float fallDistance, float multiplier, DamageSource source) {
		return false;
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(DATA_EXTRACTOR_POS, BlockPos.ZERO);
		builder.define(DATA_TIER, ExtractorTier.BASIC.id());
		builder.define(DATA_WAVE_REMAINING, 0);
	}

	@Override
	public void addAdditionalSaveData(CompoundTag tag) {
		super.addAdditionalSaveData(tag);
		BlockPos extractorPos = this.getExtractorPos();
		tag.putInt("ExtractorX", extractorPos.getX());
		tag.putInt("ExtractorY", extractorPos.getY());
		tag.putInt("ExtractorZ", extractorPos.getZ());
		tag.putInt("Tier", this.getTier().id());
		tag.putInt("WaveRemainingTicks", this.getWaveRemainingTicks());
	}

	@Override
	public void readAdditionalSaveData(CompoundTag tag) {
		super.readAdditionalSaveData(tag);
		BlockPos extractorPos = new BlockPos(tag.getInt("ExtractorX"), tag.getInt("ExtractorY"), tag.getInt("ExtractorZ"));
		ExtractorTier tier = ExtractorTier.byId(tag.getInt("Tier"));
		this.entityData.set(DATA_EXTRACTOR_POS, extractorPos);
		this.entityData.set(DATA_TIER, tier.id());
		this.entityData.set(DATA_WAVE_REMAINING, tag.getInt("WaveRemainingTicks"));
		if (this.getAttribute(Attributes.MAX_HEALTH) != null) {
			this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(tier.coreHealth());
		}
	}
}
