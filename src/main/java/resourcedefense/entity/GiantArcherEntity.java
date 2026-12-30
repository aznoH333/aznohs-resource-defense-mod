package resourcedefense.entity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

public class GiantArcherEntity extends CombatUnit {
	public GiantArcherEntity(EntityType<? extends GiantArcherEntity> type, Level level) {
		super(type, level);
		this.configureEnemy(40.0F, 10.0F, 3.0, 8.0, 0.5, 4.0);
		this.projectileSpeed = 18.0;
		this.hurtSound = SoundEvents.SKELETON_HURT;
		this.equipBow();
	}

	public static AttributeSupplier.Builder createAttributes() {
		return createCombatAttributes(40.0, 4.0);
	}

	@Override
	public void tick() {
		super.tick();
		this.setAggressive(true);
		if (this.getMainHandItem().isEmpty()) {
			this.equipBow();
		}
	}

	@Override
	public void readAdditionalSaveData(CompoundTag tag) {
		super.readAdditionalSaveData(tag);
		this.equipBow();
	}

	@Override
	protected void playAttackSound() {
		this.playSound(SoundEvents.DISPENSER_LAUNCH, 1.0F, 1.0F / (this.random.nextFloat() * 0.4F + 0.8F));
	}

	private void equipBow() {
		this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.BOW));
		this.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
		this.setAggressive(true);
	}
}
