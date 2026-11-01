package net.satisfy.harvestfall.client.model.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import com.mojang.blaze3d.vertex.PoseStack;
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
import net.satisfy.harvestfall.core.entity.BigCheese;
import net.satisfy.harvestfall.core.entity.RavingPillager;
import org.jetbrains.annotations.NotNull;

@Environment(EnvType.CLIENT)
public class RavingPillagerModel extends HierarchicalModel<RavingPillager> implements HeadedModel, ArmedModel {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Harvestfall.identifier("raving_pillager"), "main");
    private static final float BOUNCE = 1.6F;
    private static final int HAIR_STYLES = 3;
    private static final int DANCES = 10;
    private static final int HAIR_SALT = 23;
    private static final int DANCE_SALT = 37;
    private static final int WAITS = 3;
    private static final int WAIT_SALT = 53;

    private final ModelPart root;
    private final ModelPart waist;
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart hair1;
    private final ModelPart hair2;
    private final ModelPart rightArm;
    private final ModelPart leftArm;
    private final ModelPart rightLeg;
    private final ModelPart leftLeg;

    public RavingPillagerModel(ModelPart root) {
        this.root = root;
        this.waist = root.getChild("waist");
        this.body = this.waist.getChild("Body");
        this.head = this.body.getChild("head");
        this.hair1 = this.head.getChild("hair_1");
        this.hair2 = this.head.getChild("hair_2");
        this.rightArm = this.body.getChild("RightArm");
        this.leftArm = this.body.getChild("LeftArm");
        this.rightLeg = this.body.getChild("RightLeg");
        this.leftLeg = this.body.getChild("LeftLeg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition waist = partdefinition.addOrReplaceChild("waist", CubeListBuilder.create(), PartPose.offset(0.0F, 12.0F, 0.0F));

        PartDefinition body = waist.addOrReplaceChild("Body", CubeListBuilder.create().texOffs(16, 20).addBox(-4.0F, -24.0F, -3.0F, 8.0F, 12.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 12.0F, 0.0F));

        body.addOrReplaceChild("cape", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -10.0F, -4.0F, 8.0F, 10.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -24.0F, 0.0F));

        head.addOrReplaceChild("hair_1", CubeListBuilder.create().texOffs(0, 50).addBox(-4.0F, -30.0F, -4.0F, 8.0F, 6.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 14.0F, 0.0F));

        head.addOrReplaceChild("hair_2", CubeListBuilder.create().texOffs(0, 34).addBox(0.0F, -30.0F, -4.0F, 0.0F, 6.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 14.0F, 0.0F));

        head.addOrReplaceChild("nose", CubeListBuilder.create().texOffs(24, 0).addBox(-1.0F, -1.0F, -6.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -2.0F, 0.0F));

        head.addOrReplaceChild("mask", CubeListBuilder.create().texOffs(32, 0).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 7.0F, 8.0F, new CubeDeformation(0.25F)), PartPose.offset(0.0F, 0.0F, 0.0F));

        body.addOrReplaceChild("RightArm", CubeListBuilder.create().texOffs(40, 46).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.2F))
                .texOffs(32, 63).mirror().addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(-5.0F, -22.0F, 0.0F));

        body.addOrReplaceChild("LeftArm", CubeListBuilder.create().texOffs(32, 63).addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F))
                .texOffs(40, 46).mirror().addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.2F)).mirror(false), PartPose.offset(5.0F, -22.0F, 0.0F));

        body.addOrReplaceChild("RightLeg", CubeListBuilder.create().texOffs(0, 22).mirror().addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(-2.0F, -12.0F, 0.0F));

        body.addOrReplaceChild("LeftLeg", CubeListBuilder.create().texOffs(0, 22).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(2.0F, -12.0F, 0.0F));

        return LayerDefinition.create(meshdefinition, 64, 64);
    }

    @Override
    public void setupAnim(@NotNull RavingPillager entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.root.getAllParts().forEach(ModelPart::resetPose);
        int hair = entity.trait(HAIR_SALT, HAIR_STYLES);
        this.hair1.visible = hair == 1;
        this.hair2.visible = hair == 2;

        float beats = BigCheese.beats(entity.level().getGameTime(), ageInTicks - entity.tickCount);
        float beat = beats * Mth.TWO_PI;
        float pulse = Mth.sin(beats * Mth.PI);
        pulse *= pulse;
        float sway = Mth.sin(beat * 0.5F);
        float s = Mth.sin(beat);

        this.head.yRot = netHeadYaw * Mth.DEG_TO_RAD * 0.5F;
        this.head.xRot = headPitch * Mth.DEG_TO_RAD;
        if (entity.isWaiting()) {
            this.waiting(entity, ageInTicks + entity.trait(WAIT_SALT + 1, 400));
            return;
        }
        float bounce;
        switch (entity.trait(DANCE_SALT, DANCES)) {
            case 1 -> {
                bounce = pulse * 1.2F;
                float punch = pulse;
                this.rightArm.xRot = Mth.lerp(punch, -2.2F, -3.0F);
                this.rightArm.zRot = Mth.lerp(punch, 0.35F, 0.1F);
                this.leftArm.xRot = -0.3F;
                this.leftArm.zRot = -0.9F;
                this.head.xRot += pulse * 0.4F - 0.1F;
                this.body.yRot = sway * 0.12F;
                this.rightLeg.xRot = Math.min(0.0F, s) * 0.3F;
            }
            case 2 -> {
                bounce = pulse * 1.0F;
                this.rightLeg.xRot = -Math.max(0.0F, s) * 0.8F;
                this.leftLeg.xRot = -Math.max(0.0F, -s) * 0.8F;
                this.rightArm.xRot = s * 0.7F - 0.2F;
                this.leftArm.xRot = -s * 0.7F - 0.2F;
                this.rightArm.zRot = 0.15F;
                this.leftArm.zRot = -0.15F;
                this.body.xRot = 0.08F;
                this.body.yRot = s * 0.15F;
                this.head.xRot += pulse * 0.2F;
            }
            case 3 -> {
                bounce = pulse * 0.6F;
                this.body.zRot = -sway * 0.15F;
                this.head.zRot = sway * 0.2F;
                this.rightArm.xRot = -2.8F;
                this.rightArm.zRot = 0.6F + sway * 0.25F;
                this.leftArm.xRot = -2.8F;
                this.leftArm.zRot = -0.6F + sway * 0.25F;
                this.rightLeg.zRot = 0.06F;
                this.leftLeg.zRot = -0.06F;
            }
            case 4 -> {
                float hop = Math.max(0.0F, Mth.sin(beats * Mth.PI));
                bounce = -hop * hop * 4.0F + pulse * 0.6F;
                this.rightArm.xRot = -3.05F;
                this.leftArm.xRot = -3.05F;
                this.rightArm.zRot = 0.1F;
                this.leftArm.zRot = -0.1F;
                this.rightLeg.xRot = -hop * 0.35F;
                this.leftLeg.xRot = -hop * 0.35F;
                this.head.xRot += pulse * 0.3F;
            }
            case 5 -> {
                bounce = pulse * 0.8F;
                float wipe = Mth.sin(beat * 0.5F);
                this.rightArm.xRot = -2.5F;
                this.leftArm.xRot = -2.5F;
                this.rightArm.zRot = 0.35F + wipe * 0.6F;
                this.leftArm.zRot = -0.35F + wipe * 0.6F;
                this.body.yRot = -wipe * 0.2F;
                this.head.zRot = wipe * 0.15F;
            }
            case 6 -> {
                bounce = pulse * 1.4F;
                this.body.xRot = 0.25F;
                this.head.xRot += pulse * 0.9F - 0.2F;
                this.rightArm.xRot = -0.4F + pulse * 0.3F;
                this.leftArm.xRot = -0.4F + pulse * 0.3F;
                this.rightArm.zRot = 0.2F;
                this.leftArm.zRot = -0.2F;
                this.rightLeg.xRot = Math.min(0.0F, s) * 0.25F;
            }
            case 7 -> {
                bounce = pulse * 0.9F;
                float clap = 1.0F - pulse;
                this.rightArm.xRot = -2.75F;
                this.leftArm.xRot = -2.75F;
                this.rightArm.zRot = Mth.lerp(clap, 0.6F, -0.12F);
                this.leftArm.zRot = Mth.lerp(clap, -0.6F, 0.12F);
                this.head.xRot += pulse * 0.25F - 0.1F;
            }
            case 8 -> {
                bounce = pulse * 1.0F;
                float point = Mth.clamp(sway * 2.0F, -1.0F, 1.0F) * 0.5F + 0.5F;
                this.rightArm.xRot = Mth.lerp(point, -0.3F, -2.9F);
                this.rightArm.zRot = Mth.lerp(point, 0.7F, 0.3F);
                this.leftArm.xRot = Mth.lerp(1.0F - point, -0.3F, -2.9F);
                this.leftArm.zRot = -Mth.lerp(1.0F - point, 0.7F, 0.3F);
                this.body.yRot = sway * 0.18F;
                this.head.zRot = sway * 0.15F;
            }
            case 9 -> {
                bounce = pulse * 0.7F;
                this.waist.x += sway * 1.2F;
                this.rightLeg.x -= sway * 1.2F;
                this.leftLeg.x -= sway * 1.2F;
                this.rightLeg.zRot = 0.06F + Math.max(0.0F, sway) * 0.3F;
                this.leftLeg.zRot = -0.06F + Math.min(0.0F, sway) * 0.3F;
                this.body.zRot = -sway * 0.1F;
                this.rightArm.xRot = -0.6F - pulse * 0.4F;
                this.leftArm.xRot = -0.6F - pulse * 0.4F;
                this.rightArm.zRot = 0.3F;
                this.leftArm.zRot = -0.3F;
                this.head.xRot += pulse * 0.25F;
            }
            default -> {
                bounce = pulse * BOUNCE;
                this.body.zRot = -sway * 0.08F;
                this.head.xRot += pulse * 0.55F - 0.2F;
                this.head.zRot = sway * 0.12F;
                float pump = 0.5F - 0.5F * Mth.cos(beat);
                arm(this.rightArm, pump, sway, 1.0F);
                arm(this.leftArm, 1.0F - pump * 0.6F, sway, -1.0F);
                this.rightLeg.xRot = Math.min(0.0F, s) * 0.35F;
                this.leftLeg.xRot = Math.min(0.0F, -s) * 0.35F;
            }
        }
        this.waist.y += bounce;
        if (bounce > 0.0F) {
            this.rightLeg.y -= bounce;
            this.leftLeg.y -= bounce;
        }
    }

    private void waiting(RavingPillager entity, float age) {
        switch (entity.trait(WAIT_SALT, WAITS)) {
            case 1 -> {
                float cycle = age % 160.0F;
                float check = Mth.clamp(Math.min(cycle - 100.0F, 150.0F - cycle) / 8.0F, 0.0F, 1.0F);
                this.leftArm.xRot = Mth.lerp(check, Mth.sin(age * 0.067F) * 0.05F, -1.4F);
                this.leftArm.yRot = check * 0.7F;
                this.leftArm.zRot = check * 0.15F;
                this.head.xRot = Mth.lerp(check, this.head.xRot, 0.6F);
                this.head.yRot = Mth.lerp(check, this.head.yRot, 0.35F);
                float shift = Mth.sin(age * 0.04F);
                this.waist.x = shift * 0.6F;
                this.body.zRot = -shift * 0.04F;
                this.rightLeg.zRot = 0.04F + Math.max(0.0F, shift) * 0.08F;
                this.leftLeg.zRot = -0.04F + Math.min(0.0F, shift) * 0.08F;
                this.rightArm.zRot = 0.06F;
                this.rightArm.xRot = Mth.sin(age * 0.067F) * 0.05F;
            }
            case 2 -> {
                float beats = BigCheese.beats(entity.level().getGameTime(), 0.0F);
                float nod = Mth.sin(beats * Mth.PI);
                nod *= nod;
                this.head.xRot += nod * 0.18F;
                this.waist.y += nod * 0.4F;
                this.rightLeg.y -= nod * 0.4F;
                this.leftLeg.y -= nod * 0.4F;
                this.rightArm.xRot = 0.45F;
                this.leftArm.xRot = 0.45F;
                this.rightArm.zRot = -0.12F;
                this.leftArm.zRot = 0.12F;
                this.body.xRot = -0.04F;
                float rock = Mth.sin(age * 0.05F);
                this.body.yRot = rock * 0.06F;
                this.head.yRot += rock * 0.2F;
            }
            default -> {
                float swing = Mth.sin(age * 0.067F);
                this.rightArm.xRot = swing * 0.06F;
                this.leftArm.xRot = -swing * 0.06F;
                this.rightArm.zRot = 0.08F;
                this.leftArm.zRot = -0.08F;
                float scratch = Mth.clamp(Math.min(age % 200.0F - 150.0F, 190.0F - age % 200.0F) / 8.0F, 0.0F, 1.0F);
                this.rightArm.xRot = Mth.lerp(scratch, this.rightArm.xRot, -2.7F);
                this.rightArm.zRot = Mth.lerp(scratch, this.rightArm.zRot, -0.45F + Mth.sin(age * 1.2F) * 0.08F);
                this.head.zRot = scratch * -0.12F;
                float tap = Math.max(0.0F, Mth.sin(age * 0.9F)) * Math.max(0.0F, Mth.sin(age * 0.05F));
                this.rightLeg.xRot = -tap * 0.25F;
                this.head.yRot += Mth.sin(age * 0.02F) * 0.3F;
                this.body.yRot = Mth.sin(age * 0.02F) * 0.05F;
            }
        }
    }

    private static void arm(ModelPart arm, float pump, float sway, float side) {
        arm.xRot = Mth.lerp(pump, -2.4F, -3.05F);
        arm.yRot = side * sway * 0.25F;
        arm.zRot = side * Mth.lerp(pump, 0.55F, 0.2F);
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
