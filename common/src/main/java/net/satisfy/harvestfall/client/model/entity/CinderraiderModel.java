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
import net.satisfy.harvestfall.core.entity.Cinderraider;
import org.jetbrains.annotations.NotNull;

@Environment(EnvType.CLIENT)
public class CinderraiderModel<T extends Cinderraider> extends HierarchicalModel<T> implements ArmedModel, HeadedModel {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Harvestfall.identifier("cinderraider"), "main");
    private final ModelPart root;
    private final ModelPart waist;
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart rightArm;
    private final ModelPart leftArm;
    private final ModelPart rightLeg;
    private final ModelPart leftLeg;

    public CinderraiderModel(ModelPart root) {
        this.root = root;
        this.waist = root.getChild("waist");
        this.body = this.waist.getChild("Body");
        this.head = this.body.getChild("head");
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
                .texOffs(0, 38).addBox(-4.0F, -24.0F, -3.0F, 8.0F, 20.0F, 6.0F, new CubeDeformation(0.5F)), PartPose.offset(0.0F, 12.0F, 0.0F));

        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -10.0F, -4.0F, 8.0F, 10.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -24.0F, 0.0F));

        head.addOrReplaceChild("nose", CubeListBuilder.create().texOffs(24, 0).addBox(-1.0F, -1.0F, -6.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -2.0F, 0.0F));

        body.addOrReplaceChild("RightArm", CubeListBuilder.create().texOffs(40, 46).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(-5.0F, -22.0F, 0.0F));

        body.addOrReplaceChild("LeftArm", CubeListBuilder.create().texOffs(40, 46).mirror().addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(5.0F, -22.0F, 0.0F));

        body.addOrReplaceChild("RightLeg", CubeListBuilder.create().texOffs(0, 22).mirror().addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(-2.0F, -12.0F, 0.0F));

        body.addOrReplaceChild("LeftLeg", CubeListBuilder.create().texOffs(0, 22).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(2.0F, -12.0F, 0.0F));

        return LayerDefinition.create(meshdefinition, 64, 64);
    }

    @Override
    public void setupAnim(@NotNull T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.root.getAllParts().forEach(ModelPart::resetPose);
        Motion motion = Motion.of(entity, ageInTicks);
        if (DeathPose.apply(entity, ageInTicks, this.waist, this.body, this.head, this.rightArm, this.leftArm, this.rightLeg, this.leftLeg)) {
            return;
        }
        if (!entity.isBusy()) {
            Gait.walk(limbSwing, limbSwingAmount, 2.2F, motion, this.waist, this.head, this.rightArm, this.leftArm, this.rightLeg, this.leftLeg);
        }
        HumanoidPoses.idle(ageInTicks, !entity.isBusy() ? 1.0F - Gait.weight(limbSwingAmount) : 0.0F, this.waist, this.body, this.head, this.rightArm, this.leftArm, this.rightLeg, this.leftLeg);
        float actionTime = entity.getActionTicks() + ageInTicks - entity.tickCount;
        if (entity.isCasting() && entity.isHealer()) {
            CinderraiderPoses.heal(actionTime, this.waist, this.head, this.rightArm, this.leftArm);
        } else if (entity.isCasting()) {
            CinderraiderPoses.cast(actionTime, headPitch, netHeadYaw, this.waist, this.head, this.rightArm, this.leftArm, this.rightLeg, this.leftLeg);
        } else if (entity.getAction() == Cinderraider.ACTION_RING) {
            CinderraiderPoses.ring(actionTime, this.waist, this.body, this.head, this.rightArm, this.leftArm, this.rightLeg, this.leftLeg);
        }
        if (!entity.isBusy()) {
            Gait.caster(limbSwingAmount, this.body, this.rightArm, this.leftArm, this.rightLeg, this.leftLeg);
            Gait.run(limbSwing, limbSwingAmount, 2.2F, motion, this.body, this.rightArm, this.leftArm, this.rightLeg, this.leftLeg);
            Gait.turn(motion, limbSwingAmount, this.body);
        }
        if (entity.isCasting() && entity.getActionTicks() < Cinderraider.CAST_RELEASE_TICK) {
            float tremble = Mth.sin(ageInTicks * 2.6F) * 0.035F;
            this.rightArm.zRot += tremble;
            this.leftArm.zRot -= tremble;
        }
        this.head.yRot += netHeadYaw * Mth.DEG_TO_RAD;
        this.head.xRot += headPitch * Mth.DEG_TO_RAD;
        HitFlinch.apply(entity, ageInTicks - entity.tickCount, this.body, this.head, this.rightArm, this.leftArm);
        StatusPose.apply(entity, ageInTicks, this.head, this.body, this.rightArm, this.leftArm, this.rightLeg, this.leftLeg);
        float storm = StormPose.amount(entity, ageInTicks - entity.tickCount) * motion.calm();
        StormPose.hunch(storm, this.body, this.head);
        if (!entity.isBusy()) {
            StormPose.shieldEyes(storm, ageInTicks, this.leftArm);
        }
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
