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
import org.jetbrains.annotations.NotNull;

@Environment(EnvType.CLIENT)
public class BigCheeseModel extends HierarchicalModel<BigCheese> implements HeadedModel, ArmedModel {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Harvestfall.identifier("big_cheese"), "main");
    public static final ModelLayerLocation SHIELD_LOCATION = new ModelLayerLocation(Harvestfall.identifier("big_cheese"), "shield");
    private static final float SHIELD_INFLATE = 0.5F;
    private static final float MOVE_BEATS = 8.0F;
    private static final float EASE_BEATS = 1.0F;
    private static final float REST_BEATS = 0.75F;
    private static final float SNAP = 0.3F;
    private static final int MOVES = 7;

    private final ModelPart root;
    private final ModelPart waist;
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart rightArm;
    private final ModelPart leftArm;
    private final ModelPart rightLeg;
    private final ModelPart leftLeg;
    private final ModelPart cape;
    private final Pose pose = new Pose();

    public BigCheeseModel(ModelPart root) {
        this.root = root;
        this.waist = root.getChild("waist");
        this.body = this.waist.getChild("Body");
        this.head = this.body.getChild("head");
        this.rightArm = this.body.getChild("RightArm");
        this.leftArm = this.body.getChild("LeftArm");
        this.rightLeg = this.body.getChild("RightLeg");
        this.leftLeg = this.body.getChild("LeftLeg");
        this.cape = this.body.getChild("cape");
    }

    public static LayerDefinition createBodyLayer() {
        return createLayer(0.0F);
    }

    public static LayerDefinition createShieldLayer() {
        return createLayer(SHIELD_INFLATE);
    }

    private static LayerDefinition createLayer(float inflate) {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition waist = partdefinition.addOrReplaceChild("waist", CubeListBuilder.create(), PartPose.offset(0.0F, 12.0F, 0.0F));

        PartDefinition body = waist.addOrReplaceChild("Body", CubeListBuilder.create().texOffs(16, 20).addBox(-4.0F, -24.0F, -3.0F, 8.0F, 12.0F, 6.0F, new CubeDeformation(0.0F + inflate))
                .texOffs(0, 38).addBox(-4.0F, -24.0F, -3.0F, 8.0F, 19.0F, 6.0F, new CubeDeformation(0.5F + inflate)), PartPose.offset(0.0F, 12.0F, 0.0F));

        body.addOrReplaceChild("cape", CubeListBuilder.create().texOffs(28, 38).addBox(-7.0F, 0.0F, 0.0F, 14.0F, 23.0F, 0.0F, new CubeDeformation(0.0F + inflate)), PartPose.offset(0.0F, -25.0F, 4.0F));

        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -10.0F, -4.0F, 8.0F, 10.0F, 8.0F, new CubeDeformation(0.0F + inflate))
                .texOffs(32, 0).addBox(-4.0F, -20.0F, -4.0F, 8.0F, 10.0F, 8.0F, new CubeDeformation(0.0F + inflate)), PartPose.offset(0.0F, -24.0F, 0.0F));

        head.addOrReplaceChild("nose", CubeListBuilder.create().texOffs(24, 0).addBox(-1.0F, -1.0F, -6.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.0F + inflate)), PartPose.offset(0.0F, -2.0F, 0.0F));

        head.addOrReplaceChild("mask", CubeListBuilder.create().texOffs(0, 63).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 7.0F, 8.0F, new CubeDeformation(0.25F + inflate)), PartPose.offset(0.0F, 0.0F, 0.0F));

        body.addOrReplaceChild("RightArm", CubeListBuilder.create().texOffs(44, 18).addBox(-3.0F, -3.0F, -2.0F, 4.0F, 8.0F, 4.0F, new CubeDeformation(0.2F + inflate))
                .texOffs(32, 63).mirror().addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F + inflate)).mirror(false), PartPose.offset(-5.0F, -22.0F, 0.0F));

        body.addOrReplaceChild("LeftArm", CubeListBuilder.create().texOffs(32, 63).addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F + inflate))
                .texOffs(44, 18).mirror().addBox(-1.0F, -3.0F, -2.0F, 4.0F, 8.0F, 4.0F, new CubeDeformation(0.2F + inflate)).mirror(false), PartPose.offset(5.0F, -22.0F, 0.0F));

        body.addOrReplaceChild("RightLeg", CubeListBuilder.create().texOffs(0, 22).mirror().addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F + inflate)).mirror(false), PartPose.offset(-2.0F, -12.0F, 0.0F));

        body.addOrReplaceChild("LeftLeg", CubeListBuilder.create().texOffs(0, 22).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F + inflate)), PartPose.offset(2.0F, -12.0F, 0.0F));

        return LayerDefinition.create(meshdefinition, 80, 80);
    }

    @Override
    public void setupAnim(@NotNull BigCheese entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.root.getAllParts().forEach(ModelPart::resetPose);
        float beats = BigCheese.beats(entity.level().getGameTime(), ageInTicks - entity.tickCount);
        int segment = Mth.floor(beats / MOVE_BEATS);
        float into = beats - segment * MOVE_BEATS;
        dance(moveOf(entity, segment), beats, into, this.pose);
        this.pose.scale(envelope(into));
        apply(this.pose, beats, netHeadYaw, headPitch);
        spray(entity, ageInTicks, headPitch);
    }

    private void spray(BigCheese entity, float ageInTicks, float headPitch) {
        float weight = entity.sprayWeight(ageInTicks);
        if (weight <= 0.0F) {
            return;
        }
        float shake = Mth.sin(ageInTicks * 2.6F);
        float aim = entity.sprayAim(ageInTicks);
        float x = Mth.lerp(aim, -2.5F + shake * 0.35F, -Mth.HALF_PI - this.body.xRot + headPitch * Mth.DEG_TO_RAD);
        float y = Mth.lerp(aim, shake * 0.15F, -this.body.yRot);
        float z = Mth.lerp(aim, 0.25F, -this.body.zRot);
        this.rightArm.xRot = Mth.lerp(weight, this.rightArm.xRot, x);
        this.rightArm.yRot = Mth.lerp(weight, this.rightArm.yRot, y);
        this.rightArm.zRot = Mth.lerp(weight, this.rightArm.zRot, z);
    }

    private static float envelope(float into) {
        if (into < EASE_BEATS) {
            return smooth(into / EASE_BEATS);
        }
        float out = MOVE_BEATS - REST_BEATS - EASE_BEATS;
        if (into < out) {
            return 1.0F;
        }
        return 1.0F - smooth(Math.min(1.0F, (into - out) / EASE_BEATS));
    }

    private static float smooth(float t) {
        float k = Mth.clamp(t, 0.0F, 1.0F);
        return k * k * (3.0F - 2.0F * k);
    }

    private static float snap(float beats) {
        float whole = Mth.floor(beats);
        return whole + smooth((beats - whole) / SNAP);
    }

    private static float wave(float beats) {
        float s = Mth.sin(beats * Mth.PI);
        return s * s;
    }

    private static int moveOf(BigCheese entity, int segment) {
        return Math.floorMod(Mth.murmurHash3Mixer(segment * 31 + entity.getId()), MOVES);
    }

    private static void dance(int move, float beats, float into, Pose pose) {
        float beat = beats * Mth.TWO_PI;
        float s = Mth.sin(beat);
        float c = Mth.cos(beat);
        float half = Mth.sin(beat * 0.5F);
        float pulse = wave(beats);
        pose.reset();
        pose.bounce = pulse * 1.2F;
        pose.headNod = pulse * 0.25F - 0.05F;
        switch (move) {
            case 0 -> {
                float point = Mth.clamp(half * 2.0F, -1.0F, 1.0F) * 0.5F + 0.5F;
                pose.bodyY = half * 0.15F;
                pose.bodyZ = -half * 0.1F;
                pose.headZ = half * 0.18F;
                pose.right(Mth.lerp(point, -0.2F, -2.75F), Mth.lerp(point, 0.0F, -0.35F), Mth.lerp(point, 0.75F, 0.45F));
                pose.left(Mth.lerp(1.0F - point, -0.2F, -2.75F), Mth.lerp(1.0F - point, 0.0F, 0.35F), -Mth.lerp(1.0F - point, 0.75F, 0.45F));
                pose.rightLegX = Math.min(0.0F, s) * 0.45F;
                pose.leftLegX = Math.min(0.0F, -s) * 0.45F;
            }
            case 1 -> {
                float ticked = snap(beats);
                float swap = 0.5F - 0.5F * Mth.cos(ticked * Mth.PI);
                pose.bounce *= 0.3F;
                pose.headNod = 0.0F;
                pose.headY = Mth.sin(ticked * Mth.HALF_PI) * 0.45F;
                pose.bodyY = (swap - 0.5F) * 0.4F;
                pose.right(Mth.lerp(swap, -1.57F, -0.5F), 0.0F, 0.05F);
                pose.left(Mth.lerp(swap, -0.5F, -1.57F), 0.0F, -0.05F);
            }
            case 2 -> {
                float sweep = into < 6.0F ? snap(into) / 6.0F : 1.0F - smooth((into - 6.0F) / 2.0F);
                pose.bodyY = (sweep - 0.5F) * 1.3F;
                pose.headY = pose.bodyY * 0.4F;
                pose.right(-1.57F, -0.1F, 0.0F);
                pose.left(-2.6F, 0.0F, -0.9F);
                pose.rightLegX = Math.min(0.0F, s) * 0.3F;
            }
            case 3 -> {
                pose.bounce = pulse * 2.0F;
                pose.headNod = pulse * 0.45F - 0.15F;
                pose.right(-2.9F + pulse * 0.5F, 0.0F, 0.3F);
                pose.left(-2.9F + pulse * 0.5F, 0.0F, -0.3F);
            }
            case 4 -> {
                pose.bodyX = 0.12F;
                pose.rightLegX = s * 0.7F;
                pose.leftLegX = -s * 0.7F;
                pose.right(-s * 0.8F, 0.0F, 0.1F);
                pose.left(s * 0.8F, 0.0F, -0.1F);
            }
            case 5 -> {
                float glide = MOVE_BEATS - REST_BEATS - EASE_BEATS;
                pose.glideZ = smooth(into / glide) * 6.0F;
                moonwalkLeg(beats, pose, true);
                moonwalkLeg(beats + 1.0F, pose, false);
                pose.bounce = pulse * 0.4F;
                pose.bodyX = 0.1F;
                pose.headNod = pulse * 0.15F;
                pose.right(-0.25F + s * 0.15F, 0.0F, 0.12F);
                pose.left(0.15F - s * 0.15F, 0.0F, -0.12F);
            }
            default -> {
                pose.hipX = -s * 1.2F;
                pose.bodyZ = -s * 0.15F;
                pose.headZ = s * 0.1F;
                float front = -0.35F * c;
                pose.right(front, 0.0F, 0.15F + s * 0.6F);
                pose.left(-front, 0.0F, -0.15F + s * 0.6F);
            }
        }
    }

    private static void moonwalkLeg(float beats, Pose pose, boolean right) {
        float phase = beats - Mth.floor(beats / 2.0F) * 2.0F;
        float rot;
        float lift;
        if (phase < 1.0F) {
            rot = Mth.lerp(smooth(phase), -0.25F, 0.35F);
            lift = 0.0F;
        } else {
            rot = Mth.lerp(smooth(phase - 1.0F), 0.35F, -0.25F);
            lift = Mth.sin((phase - 1.0F) * Mth.PI) * 1.2F;
        }
        if (right) {
            pose.rightLegX = rot;
            pose.rightLegLift = lift;
        } else {
            pose.leftLegX = rot;
            pose.leftLegLift = lift;
        }
    }

    private void apply(Pose pose, float beats, float netHeadYaw, float headPitch) {
        float beat = beats * Mth.TWO_PI;
        this.waist.y += pose.bounce;
        this.waist.x += pose.hipX;
        this.waist.z += pose.glideZ;
        this.body.xRot = pose.bodyX;
        this.body.yRot = pose.bodyY;
        this.body.zRot = pose.bodyZ;
        this.head.xRot = headPitch * Mth.DEG_TO_RAD + pose.headNod;
        this.head.yRot = netHeadYaw * Mth.DEG_TO_RAD * 0.5F + pose.headY;
        this.head.zRot = pose.headZ;
        this.rightArm.xRot = pose.rightArmX;
        this.rightArm.yRot = pose.rightArmY;
        this.rightArm.zRot = pose.rightArmZ;
        this.leftArm.xRot = pose.leftArmX;
        this.leftArm.yRot = pose.leftArmY;
        this.leftArm.zRot = pose.leftArmZ;
        this.rightLeg.y -= pose.bounce + pose.rightLegLift;
        this.leftLeg.y -= pose.bounce + pose.leftLegLift;
        this.rightLeg.x -= pose.hipX;
        this.leftLeg.x -= pose.hipX;
        this.rightLeg.xRot = pose.rightLegX;
        this.leftLeg.xRot = pose.leftLegX;
        this.rightLeg.zRot = 0.08F;
        this.leftLeg.zRot = -0.08F;
        this.cape.xRot = 0.08F + pose.bounce * 0.12F + Math.abs(pose.bodyY) * 0.25F + (Mth.sin(beat * 0.5F + 1.3F) * 0.5F + 0.5F) * 0.12F;
        this.cape.zRot = -pose.bodyZ * 0.6F - pose.hipX * 0.04F;
        this.cape.yRot = -pose.bodyY * 0.3F;
    }

    private static final class Pose {
        float bounce;
        float hipX;
        float bodyX;
        float bodyY;
        float bodyZ;
        float headNod;
        float headY;
        float headZ;
        float rightArmX;
        float rightArmY;
        float rightArmZ;
        float leftArmX;
        float leftArmY;
        float leftArmZ;
        float rightLegX;
        float leftLegX;
        float rightLegLift;
        float leftLegLift;
        float glideZ;

        void reset() {
            this.bounce = this.hipX = this.bodyX = this.bodyY = this.bodyZ = 0.0F;
            this.headNod = this.headY = this.headZ = 0.0F;
            this.rightArmX = this.rightArmY = this.rightArmZ = 0.0F;
            this.leftArmX = this.leftArmY = this.leftArmZ = 0.0F;
            this.rightLegX = this.leftLegX = 0.0F;
            this.rightLegLift = this.leftLegLift = this.glideZ = 0.0F;
        }

        void right(float x, float y, float z) {
            this.rightArmX = x;
            this.rightArmY = y;
            this.rightArmZ = z;
        }

        void left(float x, float y, float z) {
            this.leftArmX = x;
            this.leftArmY = y;
            this.leftArmZ = z;
        }

        void scale(float k) {
            this.bounce *= k;
            this.hipX *= k;
            this.bodyX *= k;
            this.bodyY *= k;
            this.bodyZ *= k;
            this.headNod *= k;
            this.headY *= k;
            this.headZ *= k;
            this.rightArmX *= k;
            this.rightArmY *= k;
            this.rightArmZ *= k;
            this.leftArmX *= k;
            this.leftArmY *= k;
            this.leftArmZ *= k;
            this.rightLegX *= k;
            this.leftLegX *= k;
            this.rightLegLift *= k;
            this.leftLegLift *= k;
            this.glideZ *= k;
        }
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
