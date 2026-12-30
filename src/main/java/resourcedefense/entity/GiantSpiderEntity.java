package resourcedefense.entity;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.level.Level;
import resourcedefense.event.ExtractionEventTracker;

public class GiantSpiderEntity extends CombatUnit {
	public GiantSpiderEntity(EntityType<? extends GiantSpiderEntity> type, Level level) {
		super(type, level);
		this.configureEnemy(50.0F, 10.0F, 0.0, 2.0, 2.0, 2.0);
		this.hurtSound = SoundEvents.SPIDER_HURT;
	}

	public static AttributeSupplier.Builder createAttributes() {
		return createCombatAttributes(50.0, 2.0);
	}

	@Override
	public void die(DamageSource source) {
		super.die(source);
		if (!(this.level() instanceof ServerLevel serverLevel)) {
			return;
		}
		for (int i = 0; i < 4; i++) {
			SpiderEntity spider = ModEntities.SPIDER.create(serverLevel);
			if (spider == null) {
				continue;
			}
			spider.bind(this.getExtractorPos());
			double ox = (this.random.nextDouble() - 0.5) * 1.5;
			double oz = (this.random.nextDouble() - 0.5) * 1.5;
			spider.moveTo(this.getX() + ox, this.getY(), this.getZ() + oz, this.random.nextFloat() * 360.0F, 0.0F);
			serverLevel.addFreshEntity(spider);
			ExtractionEventTracker.track(serverLevel, this.getExtractorPos(), spider.getUUID());
		}
	}
}
