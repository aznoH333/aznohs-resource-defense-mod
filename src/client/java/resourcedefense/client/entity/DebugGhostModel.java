package resourcedefense.client.entity;

import net.minecraft.client.model.AnimationUtils;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import resourcedefense.entity.DebugGhostEntity;
import resourcedefense.entity.GhostTraversalMode;

public class DebugGhostModel extends HumanoidModel<DebugGhostEntity> {
	public DebugGhostModel(ModelPart root) {
		super(root);
	}

	@Override
	public void setupAnim(DebugGhostEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
		boolean idle = entity.getTraversalMode() != GhostTraversalMode.NORMAL;
		if (idle) {
			limbSwing = 0.0F;
			limbSwingAmount = 0.0F;
			this.attackTime = 0.0F;
		}
		super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
		AnimationUtils.animateZombieArms(this.leftArm, this.rightArm, true, idle ? 0.0F : this.attackTime, ageInTicks);
	}
}
