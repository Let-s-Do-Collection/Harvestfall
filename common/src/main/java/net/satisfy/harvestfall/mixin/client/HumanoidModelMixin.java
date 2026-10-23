package net.satisfy.harvestfall.mixin.client;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.satisfy.harvestfall.client.StaggeredClientState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HumanoidModel.class)
public class HumanoidModelMixin {
    @Shadow @Final public ModelPart head;
    @Shadow @Final public ModelPart hat;
    @Shadow @Final public ModelPart body;
    @Shadow @Final public ModelPart rightArm;
    @Shadow @Final public ModelPart leftArm;
    @Shadow @Final public ModelPart rightLeg;
    @Shadow @Final public ModelPart leftLeg;

    @Unique
    private static final float HARVESTFALL_FADE_TICKS = 10.0F;

    @Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at = @At("TAIL"))
    private void harvestfall_staggeredAnim(LivingEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, CallbackInfo ci) {
        if (!(entity instanceof Player player)) {
            return;
        }
        int remaining = StaggeredClientState.remainingTicks(player);
        if (remaining <= 0) {
            return;
        }
        float strength = Mth.clamp(remaining / HARVESTFALL_FADE_TICKS, 0.0F, 1.0F);
        float t = ageInTicks * 0.18F;
        float sway = Mth.sin(t) * strength;
        float bob = Mth.cos(t * 2.0F) * strength;
        float bend = 0.75F * strength;

        this.body.xRot = Mth.lerp(strength, this.body.xRot, bend);
        this.body.zRot = sway * 0.1F;
        this.body.y = Mth.lerp(strength, this.body.y, 4.5F);

        this.head.y = Mth.lerp(strength, this.head.y, 5.5F);
        this.head.xRot = Mth.lerp(strength, this.head.xRot, 0.5F + bob * 0.1F);
        this.head.yRot += sway * 0.35F;
        this.head.zRot = sway * 0.3F;
        this.hat.copyFrom(this.head);

        float dangle = Mth.sin(t * 1.3F) * 0.35F * strength;
        this.rightArm.y = Mth.lerp(strength, this.rightArm.y, 6.0F);
        this.rightArm.xRot = Mth.lerp(strength, this.rightArm.xRot, -bend * 0.3F) + dangle;
        this.rightArm.yRot = Mth.lerp(strength, this.rightArm.yRot, 0.0F);
        this.rightArm.zRot = Mth.lerp(strength, this.rightArm.zRot, 0.05F) + sway * 0.25F;
        this.leftArm.y = Mth.lerp(strength, this.leftArm.y, 6.0F);
        this.leftArm.xRot = Mth.lerp(strength, this.leftArm.xRot, -bend * 0.3F) - dangle;
        this.leftArm.yRot = Mth.lerp(strength, this.leftArm.yRot, 0.0F);
        this.leftArm.zRot = Mth.lerp(strength, this.leftArm.zRot, -0.05F) + sway * 0.25F;

        this.rightLeg.z = Mth.lerp(strength, this.rightLeg.z, 5.0F);
        this.leftLeg.z = Mth.lerp(strength, this.leftLeg.z, 5.0F);
        this.rightLeg.y = Mth.lerp(strength, this.rightLeg.y, 12.2F);
        this.leftLeg.y = Mth.lerp(strength, this.leftLeg.y, 12.2F);
    }
}
