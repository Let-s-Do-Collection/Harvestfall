package net.satisfy.harvestfall.client.model.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.satisfy.harvestfall.core.block.entity.RappelAnchorBlockEntity;

@Environment(EnvType.CLIENT)
public final class RappelPose {
    private static final int SEARCH_HEIGHT = 36;

    private RappelPose() {
    }

    public static boolean isRappelling(LivingEntity entity) {
        if (entity.onGround() || entity.isPassenger() || entity.getDeltaMovement().y > 0.05D) {
            return false;
        }
        BlockPos.MutableBlockPos cursor = entity.blockPosition().mutable();
        for (int i = 0; i < SEARCH_HEIGHT; i++) {
            cursor.move(0, 1, 0);
            if (entity.level().getBlockEntity(cursor) instanceof RappelAnchorBlockEntity anchor) {
                return anchor.getRopeTicks() > 0;
            }
            if (!entity.level().getBlockState(cursor).getCollisionShape(entity.level(), cursor).isEmpty()) {
                return false;
            }
        }
        return false;
    }

    public static boolean apply(LivingEntity entity, float ageInTicks, ModelPart body, ModelPart head, ModelPart rightArm, ModelPart leftArm, ModelPart rightLeg, ModelPart leftLeg) {
        if (!isRappelling(entity)) {
            return false;
        }
        float t = ageInTicks * 0.35F + entity.getId();
        float grip = Mth.sin(t) * 0.12F;
        body.xRot = 0.15F;
        body.zRot = Mth.sin(t * 0.5F) * 0.05F;
        head.xRot = 0.55F;
        head.yRot = Mth.sin(t * 0.4F) * 0.3F;
        rightArm.xRot = -2.85F + grip;
        rightArm.yRot = 0.0F;
        rightArm.zRot = 0.35F;
        leftArm.xRot = -2.65F - grip;
        leftArm.yRot = 0.0F;
        leftArm.zRot = -0.35F;
        rightLeg.xRot = -0.75F;
        rightLeg.yRot = 0.0F;
        rightLeg.zRot = 0.2F;
        leftLeg.xRot = -0.2F;
        leftLeg.yRot = 0.0F;
        leftLeg.zRot = -0.25F;
        return true;
    }
}
