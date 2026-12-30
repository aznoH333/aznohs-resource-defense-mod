package resourcedefense.entity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

public class SmallSkeletonEntity extends CombatUnit {
	public SmallSkeletonEntity(EntityType<? extends SmallSkeletonEntity> type, Level level) {
		super(type, level);
		this.configureEnemy(8.0F, 3.0F, 0.0, 5.0, 1.0, 2.0);
		this.hurtSound = SoundEvents.SKELETON_HURT;
		this.equipBow();
	}

	public static AttributeSupplier.Builder createAttributes() {
		return createCombatAttributes(8.0, 2.0);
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

	private void equipBow() {
		this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.BOW));
		this.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
		this.setAggressive(true);
	}
}
