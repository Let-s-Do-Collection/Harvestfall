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
import net.satisfy.harvestfall.core.entity.Raider;
import org.jetbrains.annotations.NotNull;

@Environment(EnvType.CLIENT)
public class RaiderModel<T extends Raider> extends HierarchicalModel<T> implements ArmedModel, HeadedModel {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Harvestfall.identifier("raider"), "main");
    private final ModelPart root;
    private final ModelPart waist;
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart rightArm;
    private final ModelPart armor;
    private final ModelPart leftArm;
    private final ModelPart rightLeg;
    private final ModelPart leftLeg;

    public RaiderModel(ModelPart root) {
        this.root = root;
        this.waist = root.getChild("waist");
        this.body = this.waist.getChild("Body");
        this.head = this.body.getChild("head");
        this.rightArm = this.body.getChild("RightArm");
        this.armor = this.rightArm.getChild("armor");
        this.leftArm = this.body.getChild("LeftArm");
        this.rightLeg = this.body.getChild("RightLeg");
        this.leftLeg = this.body.getChild("LeftLeg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition waist = partdefinition.addOrReplaceChild("waist", CubeListBuilder.create(), PartPose.offset(0.0F, 12.0F, 0.0F));

        PartDefinition body = waist.addOrReplaceChild("Body", CubeListBuilder.create().texOffs(16, 20).addBox(-4.0F, -24.0F, -3.0F, 8.0F, 12.0F, 6.0F, new CubeDeformation(0.0F))
                .texOffs(0, 38).addBox(-4.0F, -24.0F, -3.0F, 8.0F, 16.0F, 6.0F, new CubeDeformation(0.5F)), PartPose.offset(0.0F, 12.0F, 0.0F));

        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -10.0F, -4.0F, 8.0F, 10.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -24.0F, 0.0F));

        head.addOrReplaceChild("nose", CubeListBuilder.create().texOffs(24, 0).addBox(-1.0F, -1.0F, -6.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -2.0F, 0.0F));

        head.addOrReplaceChild("mask", CubeListBuilder.create().texOffs(32, 0).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 7.0F, 8.0F, new CubeDeformation(0.25F)), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition rightArm = body.addOrReplaceChild("RightArm", CubeListBuilder.create().texOffs(40, 46).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(-5.0F, -22.0F, 0.0F));

        PartDefinition armor = rightArm.addOrReplaceChild("armor", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));

        armor.addOrReplaceChild("cube_r1", CubeListBuilder.create().texOffs(38, 18).addBox(-5.0F, -4.0F, -1.0F, 6.0F, 4.0F, 4.0F, new CubeDeformation(0.2F)), PartPose.offsetAndRotation(1.0F, 0.0F, -1.0F, 0.0F, 0.0F, -0.3927F));

        body.addOrReplaceChild("LeftArm", CubeListBuilder.create().texOffs(40, 46).mirror().addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(5.0F, -22.0F, 0.0F));

        PartDefinition rightLeg = body.addOrReplaceChild("RightLeg", CubeListBuilder.create().texOffs(0, 22).mirror().addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(-2.0F, -12.0F, 0.0F));

        rightLeg.addOrReplaceChild("padding", CubeListBuilder.create().texOffs(49, 17).addBox(-2.0F, 5.0F, -3.0F, 4.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

        body.addOrReplaceChild("LeftLeg", CubeListBuilder.create().texOffs(0, 22).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(2.0F, -12.0F, 0.0F));

        return LayerDefinition.create(meshdefinition, 64, 64);
    }

    @Override
    public void setupAnim(@NotNull T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.root.getAllParts().forEach(ModelPart::resetPose);
        this.armor.visible = !entity.isArcher();
        Motion motion = Motion.of(entity, ageInTicks);
        if (DeathPose.apply(entity, ageInTicks, this.waist, this.body, this.head, this.rightArm, this.leftArm, this.rightLeg, this.leftLeg)) {
            return;
        }
        if (!entity.isHidden() && entity.getAction() != Raider.ACTION_RANGED) {
            Gait.walk(limbSwing, limbSwingAmount, 2.5F, motion, this.waist, this.head, this.rightArm, this.leftArm, this.rightLeg, this.leftLeg);
        }
        HumanoidPoses.idle(ageInTicks, !entity.isHidden() && entity.getAction() == Raider.ACTION_NONE ? 1.0F - Gait.weight(limbSwingAmount) : 0.0F, this.waist, this.body, this.head, this.rightArm, this.leftArm, this.rightLeg, this.leftLeg);
        HumanoidPoses.attack(Pose.seconds(entity.attackAnimationState, ageInTicks), this.waist, this.body, this.head, this.rightArm, this.leftArm, this.rightLeg, this.leftLeg);
        HumanoidPoses.critical(Pose.seconds(entity.criticalAnimationState, ageInTicks), this.waist, this.head, this.rightArm, this.leftArm, this.rightLeg, this.leftLeg);
        HumanoidPoses.ranged(Pose.seconds(entity.rangedAnimationState, ageInTicks), this.waist, this.head, this.rightArm, this.leftArm, this.rightLeg, this.leftLeg);
        Gait.sneak(entity.getSneak(ageInTicks - entity.tickCount), limbSwing, limbSwingAmount, ageInTicks, this.waist, this.body, this.head, this.rightArm, this.leftArm, this.rightLeg, this.leftLeg);
        if (!entity.isHidden() && entity.getAction() == Raider.ACTION_NONE) {
            Gait.run(limbSwing, limbSwingAmount, 2.5F, motion, this.body, this.rightArm, this.leftArm, this.rightLeg, this.leftLeg);
            Gait.turn(motion, limbSwingAmount, this.body);
        }
        this.head.yRot += netHeadYaw * ((float) Math.PI / 180.0F);
        this.head.xRot += headPitch * ((float) Math.PI / 180.0F);
        if (entity.isArcher() && entity.isUsingItem()) {
            this.rightArm.xRot = -Mth.HALF_PI + this.head.xRot;
            this.rightArm.yRot = -0.1F + this.head.yRot;
            this.rightArm.zRot = 0.0F;
            this.leftArm.xRot = -Mth.HALF_PI + this.head.xRot;
            this.leftArm.yRot = 0.5F + this.head.yRot;
            this.leftArm.zRot = 0.0F;
        }
        HumanoidPoses.feint(entity.getFeint(ageInTicks - entity.tickCount), this.waist, this.head, this.rightArm, this.leftArm);
        HitFlinch.apply(entity, ageInTicks - entity.tickCount, this.body, this.head, this.rightArm, this.leftArm);
        StatusPose.apply(entity, ageInTicks, this.head, this.body, this.rightArm, this.leftArm, this.rightLeg, this.leftLeg);
        if (!entity.isHidden()) {
            float storm = StormPose.amount(entity, ageInTicks - entity.tickCount) * motion.calm();
            StormPose.hunch(storm, this.body, this.head);
            if (entity.getAction() == Raider.ACTION_NONE) {
                StormPose.shieldEyes(storm, ageInTicks, this.leftArm);
            }
        }
        RappelPose.apply(entity, ageInTicks, this.body, this.head, this.rightArm, this.leftArm, this.rightLeg, this.leftLeg);
    }

    @Override
    public @NotNull ModelPart root() {
        return this.root;
    }

    public void translateToHead(PoseStack poseStack) {
        this.root.translateAndRotate(poseStack);
        this.waist.translateAndRotate(poseStack);
        this.body.translateAndRotate(poseStack);
        this.head.translateAndRotate(poseStack);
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
