package net.satisfy.harvestfall.mixin.client;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.satisfy.harvestfall.client.ShockedClientState;
import net.satisfy.harvestfall.client.StaggeredClientState;
import net.satisfy.harvestfall.client.model.entity.StatusPose;
import net.satisfy.harvestfall.core.item.ChampagneBottleItem;
import net.satisfy.harvestfall.core.item.FlareGunItem;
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

    @Unique
    private boolean harvestfall$shaken;

    @Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at = @At("HEAD"))
    private void harvestfall$resetPose(LivingEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, CallbackInfo ci) {
        if (!(entity instanceof Player)) {
            return;
        }
        this.head.resetPose();
        this.hat.resetPose();
        this.body.resetPose();
        this.rightArm.resetPose();
        this.leftArm.resetPose();
        this.rightLeg.resetPose();
        this.leftLeg.resetPose();
    }

    @Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at = @At("TAIL"))
    private void harvestfall$staggeredAnim(LivingEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, CallbackInfo ci) {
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

    @Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at = @At("TAIL"))
    private void harvestfall$statusAnim(LivingEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, CallbackInfo ci) {
        if (entity instanceof Player && StatusPose.apply(entity, ageInTicks, this.head, this.body, this.rightArm, this.leftArm, this.rightLeg, this.leftLeg)) {
            this.hat.copyFrom(this.head);
        }
    }

    @Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at = @At("TAIL"))
    private void harvestfall$shockedAnim(LivingEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, CallbackInfo ci) {
        if (!(entity instanceof Player player)) {
            return;
        }
        int remaining = ShockedClientState.remainingTicks(player);
        if (remaining <= 0) {
            if (this.harvestfall$shaken) {
                this.harvestfall$shaken = false;
                this.body.x = 0.0F;
                this.body.zRot = 0.0F;
                this.head.x = 0.0F;
                this.head.zRot = 0.0F;
                this.hat.copyFrom(this.head);
                this.rightArm.x = -5.0F;
                this.leftArm.x = 5.0F;
                this.rightLeg.zRot = 0.0F;
                this.leftLeg.zRot = 0.0F;
            }
            return;
        }
        this.harvestfall$shaken = true;
        float strength = Mth.clamp(remaining / HARVESTFALL_FADE_TICKS, 0.0F, 1.0F);
        float t = ageInTicks * 3.7F;

        this.body.xRot = Mth.sin(t * 1.3F) * 0.08F * strength;
        this.body.zRot = Mth.sin(t * 1.7F) * 0.1F * strength;
        this.body.x = Mth.sin(t * 2.1F) * 0.6F * strength;

        this.head.xRot = Mth.lerp(strength, this.head.xRot, -0.35F + Mth.sin(t * 2.3F) * 0.2F);
        this.head.yRot = Mth.lerp(strength, this.head.yRot, Mth.sin(t * 1.9F) * 0.25F);
        this.head.zRot = Mth.sin(t * 2.7F) * 0.25F * strength;
        this.head.x = this.body.x;
        this.hat.copyFrom(this.head);

        this.rightArm.xRot = Mth.lerp(strength, this.rightArm.xRot, -0.4F + Mth.sin(t * 2.9F) * 0.3F);
        this.rightArm.zRot = Mth.lerp(strength, this.rightArm.zRot, 2.2F + Mth.sin(t * 3.1F) * 0.35F);
        this.leftArm.xRot = Mth.lerp(strength, this.leftArm.xRot, -0.4F + Mth.sin(t * 2.6F) * 0.3F);
        this.leftArm.zRot = Mth.lerp(strength, this.leftArm.zRot, -2.2F + Mth.sin(t * 3.4F) * 0.35F);
        this.rightArm.x = -5.0F + this.body.x;
        this.leftArm.x = 5.0F + this.body.x;

        this.rightLeg.xRot = Mth.lerp(strength, this.rightLeg.xRot, Mth.sin(t * 2.2F) * 0.2F);
        this.rightLeg.zRot = Mth.lerp(strength, this.rightLeg.zRot, 0.55F + Mth.sin(t * 3.3F) * 0.2F);
        this.leftLeg.xRot = Mth.lerp(strength, this.leftLeg.xRot, Mth.sin(t * 2.4F) * 0.2F);
        this.leftLeg.zRot = Mth.lerp(strength, this.leftLeg.zRot, -0.55F + Mth.sin(t * 3.0F) * 0.2F);
    }

    @Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at = @At("TAIL"))
    private void harvestfall$flareGunAnim(LivingEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, CallbackInfo ci) {
        if (!entity.isUsingItem() || !(entity.getUseItem().getItem() instanceof FlareGunItem)) {
            return;
        }
        float ticks = entity.getTicksUsingItem() + Mth.frac(ageInTicks);
        float raise = Mth.clamp(ticks / FlareGunItem.RAISE_TICKS, 0.0F, 1.0F);
        float strength = 1.0F - (1.0F - raise) * (1.0F - raise) * (1.0F - raise);
        float recoil = ticks >= FlareGunItem.RAISE_TICKS ? Mth.clamp(1.0F - (ticks - FlareGunItem.RAISE_TICKS) / 4.0F, 0.0F, 1.0F) * 0.3F : 0.0F;

        boolean right = (entity.getUsedItemHand() == InteractionHand.MAIN_HAND) == (entity.getMainArm() == HumanoidArm.RIGHT);
        ModelPart arm = right ? this.rightArm : this.leftArm;
        ModelPart braceLeg = right ? this.leftLeg : this.rightLeg;
        float side = right ? 1.0F : -1.0F;

        arm.xRot = Mth.lerp(strength, arm.xRot, -2.1F + recoil);
        arm.yRot = Mth.lerp(strength, arm.yRot, -0.15F * side);
        arm.zRot = Mth.lerp(strength, arm.zRot, 0.2F * side);

        this.head.xRot = Mth.lerp(strength, this.head.xRot, -0.55F);
        this.hat.copyFrom(this.head);

        braceLeg.xRot = Mth.lerp(strength, braceLeg.xRot, 0.55F);
        braceLeg.zRot = Mth.lerp(strength, braceLeg.zRot, -0.08F * side);
    }

    @Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at = @At("TAIL"))
    private void harvestfall$champagneAnim(LivingEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, CallbackInfo ci) {
        if (!entity.isUsingItem() || !(entity.getUseItem().getItem() instanceof ChampagneBottleItem)) {
            return;
        }
        float partial = Mth.frac(ageInTicks);
        float ticks = entity.getTicksUsingItem() + partial;
        float raise = Mth.clamp(ticks / 6.0F, 0.0F, 1.0F);
        float shake = ChampagneBottleItem.shake(entity, partial);
        float speed = 1.2F + 1.4F * shake;

        boolean right = (entity.getUsedItemHand() == InteractionHand.MAIN_HAND) == (entity.getMainArm() == HumanoidArm.RIGHT);
        ModelPart arm = right ? this.rightArm : this.leftArm;
        float side = right ? 1.0F : -1.0F;

        arm.xRot = Mth.lerp(raise, arm.xRot, -1.3F + Mth.sin(ticks * speed) * (0.2F + 0.35F * shake));
        arm.yRot = Mth.lerp(raise, arm.yRot, -0.3F * side);
        arm.zRot = Mth.lerp(raise, arm.zRot, Mth.sin(ticks * speed * 1.3F) * 0.15F * shake * side);
    }
}
