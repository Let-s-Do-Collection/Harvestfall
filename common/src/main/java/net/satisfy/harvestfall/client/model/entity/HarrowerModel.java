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
import net.satisfy.harvestfall.core.entity.Courier;
import net.satisfy.harvestfall.core.entity.Harrower;
import org.jetbrains.annotations.NotNull;

@Environment(EnvType.CLIENT)
public class HarrowerModel<T extends Harrower> extends HierarchicalModel<T> implements ArmedModel, HeadedModel {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Harvestfall.identifier("harrower"), "main");
    private final ModelPart root;
    private final ModelPart waist;
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart hat;
    private final ModelPart arms;
    private final ModelPart rightArm;
    private final ModelPart leftArm;
    private final ModelPart rightLeg;
    private final ModelPart leftLeg;
    private boolean blowing;
    private boolean cowering;
    private boolean seller;
    private boolean dying;
    private boolean affected;

    public HarrowerModel(ModelPart root) {
        this.root = root;
        this.waist = root.getChild("waist");
        this.body = this.waist.getChild("Body");
        this.head = this.body.getChild("head");
        this.hat = this.head.getChild("hat");
        this.arms = this.body.getChild("arms");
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

        PartDefinition hat = head.addOrReplaceChild("hat", CubeListBuilder.create().texOffs(32, 0).addBox(-4.0F, -10.0F, -4.0F, 8.0F, 10.0F, 8.0F, new CubeDeformation(0.51F)), PartPose.ZERO);

        hat.addOrReplaceChild("hat_rim", CubeListBuilder.create().texOffs(30, 47).addBox(-8.0F, -8.0F, -6.0F, 16.0F, 16.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.rotation(-Mth.HALF_PI, 0.0F, 0.0F));

        body.addOrReplaceChild("arms", CubeListBuilder.create().texOffs(44, 22).addBox(-8.0F, -2.0F, -2.0F, 4.0F, 8.0F, 4.0F)
                .texOffs(44, 22).addBox(4.0F, -2.0F, -2.0F, 4.0F, 8.0F, 4.0F, true)
                .texOffs(40, 38).addBox(-4.0F, 2.0F, -2.0F, 8.0F, 4.0F, 4.0F), PartPose.offsetAndRotation(0.0F, -21.0F, -1.0F, -0.75F, 0.0F, 0.0F));

        body.addOrReplaceChild("RightArm", CubeListBuilder.create().texOffs(40, 46).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(-5.0F, -22.0F, 0.0F));

        body.addOrReplaceChild("LeftArm", CubeListBuilder.create().texOffs(40, 46).mirror().addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(5.0F, -22.0F, 0.0F));

        body.addOrReplaceChild("RightLeg", CubeListBuilder.create().texOffs(0, 22).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(-2.0F, -12.0F, 0.0F));

        body.addOrReplaceChild("LeftLeg", CubeListBuilder.create().texOffs(0, 22).mirror().addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(2.0F, -12.0F, 0.0F));

        return LayerDefinition.create(meshdefinition, 64, 64);
    }

    @Override
    public void setupAnim(@NotNull T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.root.getAllParts().forEach(ModelPart::resetPose);
        Motion motion = Motion.of(entity, ageInTicks);
        this.blowing = entity.isBlowingHorn();
        this.cowering = entity.isCowering() && !this.blowing;
        this.seller = entity.isTicketSeller() && !this.blowing && !this.cowering;
        this.dying = DeathPose.apply(entity, ageInTicks, this.waist, this.body, this.head, this.rightArm, this.leftArm, this.rightLeg, this.leftLeg);
        if (this.dying) {
            this.affected = false;
            setOverlayPass(false);
            return;
        }
        if (!this.blowing && !this.cowering) {
            Gait.walk(limbSwing, limbSwingAmount, 2.5F, motion, this.waist, this.head, this.rightArm, this.leftArm, this.rightLeg, this.leftLeg);
        }
        HumanoidPoses.idle(ageInTicks, !this.blowing ? 1.0F - Gait.weight(limbSwingAmount) : 0.0F, this.waist, this.body, this.head, this.rightArm, this.leftArm, this.rightLeg, this.leftLeg);
        HumanoidPoses.horn(Pose.seconds(entity.hornAnimationState, ageInTicks), ageInTicks, this.waist, this.head, this.rightArm, this.leftArm, this.rightLeg, this.leftLeg);
        this.head.yRot += netHeadYaw * Mth.DEG_TO_RAD;
        this.head.xRot += headPitch * Mth.DEG_TO_RAD;
        if (this.seller) {
            this.sell(ageInTicks + (entity.getId() % 97));
        }
        CowerPose.apply(CowerPose.amount(entity.getCowerTicks(), Courier.COWER_LENGTH, ageInTicks - entity.tickCount), ageInTicks, this.waist, this.body, this.head, this.rightArm, this.leftArm, this.rightLeg, this.leftLeg);
        this.affected = StatusPose.apply(entity, ageInTicks, this.head, this.body, this.rightArm, this.leftArm, this.rightLeg, this.leftLeg);
        setOverlayPass(false);
    }

    private void sell(float age) {
        float cycle = age % 120.0F;
        float wave = Mth.clamp(Math.min(cycle - 80.0F, 112.0F - cycle) / 6.0F, 0.0F, 1.0F);
        float flap = Mth.sin(age * 0.8F) * wave;
        this.rightArm.xRot = Mth.lerp(wave, -1.05F, -1.6F) + flap * 0.25F + Mth.sin(age * 0.06F) * 0.04F;
        this.rightArm.yRot = -0.15F;
        this.rightArm.zRot = 0.05F + flap * 0.1F;
        this.leftArm.xRot = -0.7F;
        this.leftArm.yRot = 0.55F;
        this.leftArm.zRot = 0.1F;
        this.body.yRot = Mth.sin(age * 0.03F) * 0.04F;
        this.head.zRot = wave * 0.12F;
    }

    public void setOverlayPass(boolean overlay) {
        boolean free = this.blowing || this.seller || this.cowering || this.dying || this.affected;
        this.hat.visible = overlay;
        this.arms.visible = !free;
        this.rightArm.visible = free && !overlay;
        this.leftArm.visible = free && !overlay;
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
