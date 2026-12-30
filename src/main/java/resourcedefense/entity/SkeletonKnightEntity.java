package resourcedefense.entity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

public class SkeletonKnightEntity extends CombatUnit {
	public SkeletonKnightEntity(EntityType<? extends SkeletonKnightEntity> type, Level level) {
		super(type, level);
		this.configureEnemy(20.0F, 8.0F, 0.0, 1.0, 3.0, 2.5);
		this.hurtSound = SoundEvents.SKELETON_HURT;
		this.equipGear();
	}

	public static AttributeSupplier.Builder createAttributes() {
		return createCombatAttributes(20.0, 2.5);
	}

	@Override
	public void tick() {
		super.tick();
		if (this.getMainHandItem().isEmpty()) {
			this.equipGear();
		}
	}

	@Override
	public void readAdditionalSaveData(CompoundTag tag) {
		super.readAdditionalSaveData(tag);
		this.equipGear();
	}

	private void equipGear() {
		this.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET));
		this.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE));
		this.setItemSlot(EquipmentSlot.LEGS, new ItemStack(Items.IRON_LEGGINGS));
		this.setItemSlot(EquipmentSlot.FEET, new ItemStack(Items.IRON_BOOTS));
		this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_SWORD));
		for (EquipmentSlot slot : EquipmentSlot.values()) {
			this.setDropChance(slot, 0.0F);
		}
	}
}
