package net.colezy.create_drugs;

import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;

public class CrackheadPlayerModel extends PlayerModel<CrackheadEntity> {
    public CrackheadPlayerModel(ModelPart root) {
        super(root, false);
    }

    @Override
    public void setupAnim(CrackheadEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        young = entity.isBaby();
        float gaitSpeed = entity.isSprinting() ? 1.5F : 1.0F;
        super.setupAnim(entity, limbSwing * gaitSpeed, Math.min(1.0F, limbSwingAmount * gaitSpeed),
                ageInTicks, netHeadYaw, headPitch);

        int remaining = entity.getThrowAnimationTicks();
        if (remaining > 0) {
            float progress = 1.0F - remaining / 12.0F;
            rightArm.xRot = -1.0F - (float) Math.sin(progress * Math.PI) * 0.9F;
            rightArm.yRot = -0.15F;
            rightArm.zRot = -0.25F + progress * 0.9F;
        } else if (entity.getInjectionAnimationTicks() > 0) {
            float progress = 1.0F - entity.getInjectionAnimationTicks() / 8.0F;
            rightArm.xRot = -0.25F - (float) Math.sin(progress * Math.PI) * 1.25F;
            rightArm.yRot = -0.1F;
            rightArm.zRot = -0.12F;
        } else if (entity.isSprinting()) {
            head.xRot -= 0.15F;
            body.xRot = -0.12F;
            rightArm.xRot = -0.85F;
            leftArm.xRot = -0.85F;
            rightArm.zRot = -0.08F;
            leftArm.zRot = 0.08F;
        } else {
            head.xRot += 0.48F;
            body.y += (float) Math.sin(ageInTicks * 0.08F) * 0.04F;
            leftArm.xRot = -0.55F;
            leftArm.yRot = -0.45F;
            leftArm.zRot = 0.25F;
            rightArm.xRot = -0.45F - (float) Math.sin(ageInTicks * 0.22F) * 0.28F;
            rightArm.yRot = -0.35F;
            rightArm.zRot = -0.25F;
        }
    }
}
