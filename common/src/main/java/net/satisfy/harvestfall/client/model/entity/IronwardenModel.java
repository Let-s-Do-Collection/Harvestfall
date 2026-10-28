package net.satisfy.harvestfall.client.model.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.ArmedModel;
import net.minecraft.client.model.HeadedModel;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.satisfy.harvestfall.Harvestfall;
import net.satisfy.harvestfall.core.entity.Ironwarden;
import org.jetbrains.annotations.NotNull;

@Environment(EnvType.CLIENT)
public class IronwardenModel<T extends Ironwarden> extends HierarchicalModel<T> implements ArmedModel, HeadedModel {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Harvestfall.identifier("ironwarden"), "main");
    private final ModelPart root;
    private final ModelPart waist;
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart helmetBand;
    private final ModelPart rightArm;
    private final ModelPart leftArm;
    private final ModelPart rightLeg;
    private final ModelPart leftLeg;

    public IronwardenModel(ModelPart root) {
        this.root = root;
        this.waist = root.getChild("waist");
        this.body = this.waist.getChild("Body");
        this.head = this.body.getChild("head");
        this.helmetBand = this.head.getChild("helmet_band");
        this.rightArm = this.body.getChild("RightArm");
        this.leftArm = this.body.getChild("LeftArm");
        this.rightLeg = this.body.getChild("RightLeg");
        this.leftLeg = this.body.getChild("LeftLeg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition waist = partdefinition.addOrReplaceChild("waist", CubeListBuilder.create(), PartPose.offset(0.0F, 12.0F, 0.0F));

        PartDefinition body = waist.addOrReplaceChild("Body", CubeListBuilder.create().texOffs(16, 20).addBox(-4.0F, -24.0F, -3.0F, 8.0F, 12.0F, 6.0F, new CubeDeformation(0.0F))
                .texOffs(60, 18).addBox(-5.0F, -24.0F, -3.0F, 10.0F, 14.0F, 6.0F, new CubeDeformation(0.5F)), PartPose.offset(0.0F, 12.0F, 0.0F));

        body.addOrReplaceChild("Chestplate_r1", CubeListBuilder.create().texOffs(60, 39).addBox(-7.0F, -13.0F, -3.0F, 11.0F, 7.0F, 3.0F, new CubeDeformation(-0.1F)), PartPose.offsetAndRotation(1.5F, -10.2F, -2.5F, -0.1571F, 0.0F, 0.0F));

        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -9.0F, -4.0F, 8.0F, 10.0F, 8.0F, new CubeDeformation(0.0F))
                .texOffs(64, 0).addBox(-5.0F, -10.0F, -4.5F, 10.0F, 10.0F, 9.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -24.0F, 0.0F));

        head.addOrReplaceChild("nose", CubeListBuilder.create().texOffs(24, 0).addBox(-1.0F, -1.0F, -6.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -2.0F, 0.0F));

        PartDefinition helmetBand = head.addOrReplaceChild("helmet_band", CubeListBuilder.create(), PartPose.offset(0.0F, -9.0F, 3.0F));

        helmetBand.addOrReplaceChild("head_r1", CubeListBuilder.create().texOffs(40, 62).addBox(-6.0F, -32.0F, -4.0F, 10.0F, 8.0F, 2.0F, new CubeDeformation(-0.1F)), PartPose.offsetAndRotation(1.0F, 20.0F, 25.5F, 0.7854F, 0.0F, 0.0F));

        head.addOrReplaceChild("mask", CubeListBuilder.create().texOffs(64, 49).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 7.0F, 8.0F, new CubeDeformation(0.275F)), PartPose.offset(0.0F, 0.0F, 0.0F));

        body.addOrReplaceChild("RightArm", CubeListBuilder.create().texOffs(0, 58).addBox(-3.0F, 2.0F, -2.0F, 4.0F, 3.0F, 4.0F, new CubeDeformation(0.1F))
                .texOffs(32, 2).mirror().addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F)).mirror(false)
                .texOffs(102, 0).mirror().addBox(-3.0F, -2.0F, -3.0F, 4.0F, 6.0F, 6.0F, new CubeDeformation(0.2F)).mirror(false), PartPose.offset(-5.0F, -22.0F, 0.0F));

        body.addOrReplaceChild("LeftArm", CubeListBuilder.create().texOffs(48, 2).addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F))
                .texOffs(102, 0).addBox(-1.0F, -2.0F, -3.0F, 4.0F, 6.0F, 6.0F, new CubeDeformation(0.2F))
                .texOffs(0, 58).addBox(-1.0F, 2.0F, -2.0F, 4.0F, 3.0F, 4.0F, new CubeDeformation(0.1F)), PartPose.offset(5.0F, -22.0F, 0.0F));

        body.addOrReplaceChild("RightLeg", CubeListBuilder.create().texOffs(44, 22).mirror().addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F)).mirror(false)
                .texOffs(110, 36).mirror().addBox(-2.0F, 8.0F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.2F)).mirror(false)
                .texOffs(95, 37).mirror().addBox(-2.0F, 6.0F, -3.0F, 4.0F, 2.0F, 1.0F, new CubeDeformation(0.2F)).mirror(false), PartPose.offset(-2.0F, -12.0F, 0.0F));

        body.addOrReplaceChild("LeftLeg", CubeListBuilder.create().texOffs(0, 22).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F))
                .texOffs(110, 36).mirror().addBox(-2.0F, 8.0F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.2F)).mirror(false)
                .texOffs(95, 37).mirror().addBox(-2.0F, 6.0F, -3.0F, 4.0F, 2.0F, 1.0F, new CubeDeformation(0.2F)).mirror(false), PartPose.offset(2.0F, -12.0F, 0.0F));

        return LayerDefinition.create(meshdefinition, 128, 128);
    }

    @Override
    public void setupAnim(@NotNull T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.root.getAllParts().forEach(ModelPart::resetPose);
        Motion motion = Motion.of(entity, ageInTicks);
        if (DeathPose.apply(entity, ageInTicks, this.waist, this.body, this.head, this.rightArm, this.leftArm, this.rightLeg, this.leftLeg)) {
            return;
        }
        Gait.walk(limbSwing, limbSwingAmount, 1.8F, motion, this.waist, this.head, this.rightArm, this.leftArm, this.rightLeg, this.leftLeg);
        HumanoidPoses.idle(ageInTicks, entity.getAction() == Ironwarden.ACTION_NONE ? 1.0F - Gait.weight(limbSwingAmount) : 0.0F, this.waist, this.body, this.head, this.rightArm, this.leftArm, this.rightLeg, this.leftLeg);
        HumanoidPoses.attack(Pose.seconds(entity.attackAnimationState, ageInTicks), this.waist, this.body, this.head, this.rightArm, this.leftArm, this.rightLeg, this.leftLeg);
        HumanoidPoses.critical(Pose.seconds(entity.criticalAnimationState, ageInTicks), this.waist, this.head, this.rightArm, this.leftArm, this.rightLeg, this.leftLeg);
        if (entity.getAction() == Ironwarden.ACTION_NONE || entity.isBlocking() || entity.isCharging()) {
            Gait.heavy(limbSwing, limbSwingAmount, 1.8F, this.waist, this.body, this.rightArm, this.leftArm);
            Gait.run(limbSwing, limbSwingAmount, 1.8F, motion, this.body, this.rightArm, this.leftArm, this.rightLeg, this.leftLeg);
            Gait.turn(motion, limbSwingAmount, this.body);
        }
        this.head.yRot += netHeadYaw * Mth.DEG_TO_RAD;
        this.head.xRot += headPitch * Mth.DEG_TO_RAD;
        if (entity.isCharging()) {
            this.waist.xRot += 0.35F;
            this.head.xRot -= 0.3F;
            this.rightArm.xRot = 0.6F;
        }
        if (entity.isBlocking() || entity.isCharging()) {
            this.leftArm.xRot = -1.3F;
            this.leftArm.yRot = 0.6F;
            this.leftArm.zRot = 0.0F;
        }
        float walk = Math.min(limbSwingAmount, 1.0F);
        this.helmetBand.xRot += walk * 0.45F + Mth.sin(limbSwing * 1.3324F) * 0.12F * walk + Mth.sin(ageInTicks * 0.08F) * 0.03F;
        this.helmetBand.zRot += Mth.cos(limbSwing * 0.6662F) * 0.06F * walk;
        StormPose.hunch(StormPose.amount(entity, ageInTicks - entity.tickCount) * motion.calm(), this.body, this.head);
        HumanoidPoses.feint(entity.getFeint(ageInTicks - entity.tickCount), this.waist, this.head, this.rightArm, this.leftArm);
        HitFlinch.apply(entity, ageInTicks - entity.tickCount, this.body, this.head, this.rightArm, this.leftArm);
        StatusPose.apply(entity, ageInTicks, this.head, this.body, this.rightArm, this.leftArm, this.rightLeg, this.leftLeg);
        RappelPose.apply(entity, ageInTicks, this.body, this.head, this.rightArm, this.leftArm, this.rightLeg, this.leftLeg);
    }

    @Override
    public @NotNull ModelPart root() {
        return this.root;
    }

    @Override
    public @NotNull ModelPart getHead() {
        return this.head;
    }

    @Override
    public void translateToHand(HumanoidArm side, PoseStack poseStack) {
        this.root.translateAndRotate(poseStack);
        this.waist.translateAndRotate(poseStack);
        this.body.translateAndRotate(poseStack);
        (side == HumanoidArm.LEFT ? this.leftArm : this.rightArm).translateAndRotate(poseStack);
    }
}
