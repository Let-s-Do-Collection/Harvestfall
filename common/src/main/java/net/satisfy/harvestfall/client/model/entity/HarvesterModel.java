package net.satisfy.harvestfall.client.model.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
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
import net.satisfy.harvestfall.Harvestfall;
import net.satisfy.harvestfall.client.StatusClientState;
import net.satisfy.harvestfall.core.entity.Harvester;
import net.satisfy.harvestfall.core.network.StatusSyncPayload;
import org.jetbrains.annotations.NotNull;

@Environment(EnvType.CLIENT)
public class HarvesterModel<T extends Harvester> extends HierarchicalModel<T> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Harvestfall.identifier("harvester"), "main");
    private static final float GROUND = 24.0F;
    private static final float BODY_Y = -15.0F;
    private static final float LEG_Y = -13.0F;
    private static final float KNEEL = 1.1F;
    private static final float KNEEL_DROP = 13.0F * (1.0F - 0.4536F);
    private static final float FRONT = 6.0F;
    private static final float BACK = 5.0F;
    private static final float WIDTH = 10.0F;
    private final ModelPart root;
    private final ModelPart bone;
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart arm0;
    private final ModelPart arm1;
    private final ModelPart leg0;
    private final ModelPart leg1;

    public HarvesterModel(ModelPart root) {
        this.root = root;
        this.bone = root.getChild("bone");
        this.body = this.bone.getChild("body");
        this.head = this.body.getChild("Head");
        this.arm0 = this.body.getChild("arm0");
        this.arm1 = this.body.getChild("arm1");
        this.leg0 = this.bone.getChild("leg0");
        this.leg1 = this.bone.getChild("leg1");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition bone = partdefinition.addOrReplaceChild("bone", CubeListBuilder.create(), PartPose.offset(0.0F, 5.0F, 0.0F));

        PartDefinition body = bone.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 15).addBox(-9.0F, -17.0F, -6.0F, 18.0F, 10.0F, 11.0F, new CubeDeformation(0.0F))
                .texOffs(11, 107).addBox(-10.0F, -17.0F, -6.0F, 20.0F, 7.0F, 11.0F, new CubeDeformation(0.2F))
                .texOffs(54, 51).addBox(-7.5F, -7.0F, -4.0F, 15.0F, 8.0F, 8.0F, new CubeDeformation(0.5F))
                .texOffs(1, 53).addBox(-8.0F, -3.0F, -4.5F, 16.0F, 3.0F, 9.0F, new CubeDeformation(0.5F)), PartPose.offset(0.0F, 4.0F, 0.0F));

        PartDefinition head = body.addOrReplaceChild("Head", CubeListBuilder.create().texOffs(96, 30).addBox(-4.0F, -8.0F, -5.5F, 8.0F, 6.0F, 8.0F, new CubeDeformation(0.0F))
                .texOffs(64, 29).addBox(-4.0F, -7.75F, -5.5F, 8.0F, 6.0F, 8.0F, new CubeDeformation(0.2F)), PartPose.offset(0.0F, -15.0F, 0.0F));

        head.addOrReplaceChild("hat", CubeListBuilder.create().texOffs(0, 36).addBox(-8.0F, -11.0F, -9.5F, 16.0F, 0.0F, 16.0F, new CubeDeformation(0.0F))
                .texOffs(58, 17).addBox(-4.0F, -15.0F, -5.5F, 8.0F, 4.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 3.0F, 0.0F));

        body.addOrReplaceChild("arm0", CubeListBuilder.create().texOffs(73, 107).mirror().addBox(-9.0F, -4.0F, -6.0F, 9.0F, 5.0F, 11.0F, new CubeDeformation(0.1F)).mirror(false)
                .texOffs(32, 67).addBox(-6.0F, -2.5F, -3.0F, 6.0F, 16.0F, 6.0F, new CubeDeformation(0.0F))
                .texOffs(24, 89).addBox(-7.0F, -1.5F, -4.0F, 8.0F, 4.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offset(-9.0F, -13.0F, 0.0F));

        body.addOrReplaceChild("arm1", CubeListBuilder.create().texOffs(56, 67).addBox(0.0F, -2.5F, -3.0F, 6.0F, 16.0F, 6.0F, new CubeDeformation(0.0F))
                .texOffs(0, 65).addBox(-1.0F, -1.5F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.0F))
                .texOffs(73, 107).addBox(-1.0F, -4.0F, -6.0F, 9.0F, 5.0F, 11.0F, new CubeDeformation(0.1F)), PartPose.offset(9.0F, -13.0F, 0.0F));

        bone.addOrReplaceChild("leg0", CubeListBuilder.create().texOffs(0, 81).addBox(-3.5F, -1.0F, -3.0F, 6.0F, 13.0F, 6.0F, new CubeDeformation(0.0F, -0.1F, 0.0F))
                .texOffs(92, 47).addBox(-4.5F, 10.0F, -4.0F, 8.0F, 3.0F, 8.0F, new CubeDeformation(0.0F))
                .texOffs(80, 67).addBox(-4.5F, -1.0F, -4.0F, 8.0F, 6.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offset(-4.0F, 6.0F, 0.0F));

        bone.addOrReplaceChild("leg1", CubeListBuilder.create().texOffs(80, 81).addBox(-3.5F, -1.0F, -3.0F, 6.0F, 13.0F, 6.0F, new CubeDeformation(0.0F))
                .texOffs(86, 0).addBox(-4.5F, 9.0F, -4.0F, 8.0F, 4.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offset(5.0F, 6.0F, 0.0F));

        return LayerDefinition.create(meshdefinition, 128, 128);
    }

    @Override
    public void setupAnim(@NotNull T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.root.getAllParts().forEach(ModelPart::resetPose);
        float partialTick = ageInTicks - entity.tickCount;
        if (entity.isRemains()) {
            float rise = entity.getRise(partialTick);
            Pose.play(this, HarvesterPoses.DEATH, HarvesterPoses.DEATH_LENGTH * (1.0F - Harvester.RISE_BACK * rise), 1.0F);
            twitch(entity.getTwitchPart(), entity.getTwitch(ageInTicks));
            return;
        }
        if (entity.isWaking()) {
            float progress = entity.getWakeProgress(partialTick);
            float eased = progress * progress * (3.0F - 2.0F * progress);
            float from = HarvesterPoses.DEATH_LENGTH * (1.0F - Harvester.RISE_BACK * entity.getWakeFrom());
            Pose.play(this, HarvesterPoses.DEATH, from * (1.0F - eased), 1.0F);
            float shudder = Mth.sin(ageInTicks * 2.3F) * 0.04F * (1.0F - progress);
            this.body.zRot += shudder;
            this.head.xRot -= shudder;
            return;
        }
        if (entity.isDeadOrDying()) {
            float t = entity.deathTime + partialTick;
            float side = (entity.getUUID().getMostSignificantBits() & 2L) == 0L ? 1.0F : -1.0F;
            switch (entity.getDeathStyle()) {
                case SIT -> Pose.play(this, HarvesterPoses.DEATH, Pose.seconds(entity.deathAnimationState, ageInTicks), 1.0F);
                case POWER_DOWN -> powerDown(t);
                case OVERLOAD -> overload(t);
                case BUCKLE -> buckle(t, side);
            }
            return;
        }
        if (!entity.isBusy()) {
            Pose.play(this, HarvesterPoses.WALK, limbSwing * 0.125F % HarvesterPoses.WALK_LENGTH, Gait.weight(limbSwingAmount));
            this.head.yRot += netHeadYaw * ((float) Math.PI / 180.0F);
            this.head.xRot += headPitch * ((float) Math.PI / 180.0F);
        }
        float stand = entity.getAction() == Harvester.ACTION_NONE ? 1.0F - Gait.weight(limbSwingAmount) : 0.0F;
        Pose.play(this, HarvesterPoses.IDLE, ageInTicks / 20.0F % HarvesterPoses.IDLE_LENGTH, stand);
        float harvest = Pose.seconds(entity.harvestAnimationState, ageInTicks);
        Pose.play(this, HarvesterPoses.HARVESTING, harvest < 0.0F ? harvest : harvest % HarvesterPoses.HARVESTING_LENGTH, 1.0F);
        Pose.play(this, HarvesterPoses.ATTACK, Pose.seconds(entity.attackAnimationState, ageInTicks), 1.0F);
        Pose.play(this, HarvesterPoses.CRITICAL_ATTACK, Pose.seconds(entity.criticalAnimationState, ageInTicks), 1.0F);
        Pose.play(this, HarvesterPoses.KICK, Pose.seconds(entity.kickAnimationState, ageInTicks), 1.0F);
        if (!entity.isBusy() && limbSwingAmount < 0.1F) {
            this.head.yRot += Mth.sin(ageInTicks * 0.035F) * 0.45F;
            this.head.xRot += 0.12F + Mth.sin(ageInTicks * 0.05F) * 0.05F;
        }
        HitFlinch.apply(entity, partialTick, this.body, this.head, this.arm0, this.arm1);
        StatusPose.apply(entity, ageInTicks, this.head, this.body, this.arm0, this.arm1, this.leg0, this.leg1, false);
        shortCircuit(StatusClientState.strength(entity, StatusSyncPayload.SHOCKED, partialTick), ageInTicks + entity.getId() * 0.71F);
    }

    private void shortCircuit(float s, float t) {
        if (s <= 0.0F) {
            return;
        }
        int step = Mth.floor(t * 0.4F);
        float snapYaw = noise(step) * 0.9F;
        float snapPitch = noise(step + 31) * 0.35F;
        float spasm = (float) Math.pow(Math.max(0.0F, Mth.sin(t * 0.6F)), 8.0D) * 0.6F;
        float buzz = Mth.sin(t * 5.3F) * 0.04F;
        this.body.zRot += buzz * s;
        this.body.xRot += Mth.sin(t * 4.1F) * 0.03F * s;
        this.head.yRot = Mth.lerp(s, this.head.yRot, snapYaw + buzz);
        this.head.xRot = Mth.lerp(s, this.head.xRot, snapPitch - buzz);
        this.head.zRot = Mth.lerp(s, this.head.zRot, noise(step + 77) * 0.2F);
        this.arm0.xRot = Mth.lerp(s, this.arm0.xRot, -0.9F - spasm + buzz);
        this.arm0.yRot = Mth.lerp(s, this.arm0.yRot, 0.0F);
        this.arm0.zRot = Mth.lerp(s, this.arm0.zRot, 0.5F + spasm * 0.5F);
        this.arm1.xRot = Mth.lerp(s, this.arm1.xRot, -0.9F - spasm - buzz);
        this.arm1.yRot = Mth.lerp(s, this.arm1.yRot, 0.0F);
        this.arm1.zRot = Mth.lerp(s, this.arm1.zRot, -0.5F - spasm * 0.5F);
        this.leg0.xRot = Mth.lerp(s, this.leg0.xRot, buzz);
        this.leg1.xRot = Mth.lerp(s, this.leg1.xRot, -buzz);
        this.leg0.zRot = Mth.lerp(s, this.leg0.zRot, 0.06F);
        this.leg1.zRot = Mth.lerp(s, this.leg1.zRot, -0.06F);
    }

    private static float noise(int step) {
        float x = Mth.sin(step * 12.9898F) * 43758.547F;
        return (x - Mth.floor(x)) * 2.0F - 1.0F;
    }

    private void ground() {
        this.bone.y = GROUND;
        this.body.y = BODY_Y;
        this.leg0.y = LEG_Y;
        this.leg1.y = LEG_Y;
    }

    private void powerDown(float t) {
        ground();
        float droop = Pose.span(t, 4.0F, 14.0F);
        float knees = Pose.span(t, 10.0F, 20.0F);
        float fall = drop(t, 20.0F, 32.0F);
        float flicker = Mth.sin(t * 4.1F) * 0.05F * (1.0F - Pose.span(t, 0.0F, 10.0F)) * Pose.span(t, 0.0F, 2.0F);
        float bounce = bounce(t, 32.0F);
        float sink = KNEEL_DROP * knees * (1.0F - fall);
        this.body.y += sink;
        this.leg0.y += sink;
        this.leg1.y += sink;
        float legs = Mth.lerp(fall, KNEEL * knees, 0.2F);
        this.leg0.xRot = legs;
        this.leg1.xRot = legs;
        float tilt = Mth.lerp(fall, 0.12F * knees, Mth.HALF_PI) - bounce;
        this.bone.xRot = tilt;
        this.bone.y -= FRONT * Mth.sin(tilt) * fall;
        this.head.xRot = 0.5F * droop * (1.0F - fall) + flicker;
        this.head.zRot = flicker;
        this.arm0.xRot = Mth.lerp(fall, 0.15F * droop, -2.4F);
        this.arm1.xRot = Mth.lerp(fall, 0.15F * droop, -2.3F);
        this.arm0.zRot = Mth.lerp(fall, -0.05F * droop, -0.3F) - bounce;
        this.arm1.zRot = Mth.lerp(fall, 0.05F * droop, 0.3F) + bounce;
        float lastSpark = Mth.sin(Mth.clamp((t - 44.0F) / 4.0F, 0.0F, 1.0F) * Mth.PI);
        this.head.yRot = 0.35F * lastSpark;
    }

    private void overload(float t) {
        ground();
        float surge = Pose.span(t, 0.0F, 8.0F) * (1.0F - Pose.span(t, 15.0F, 18.0F));
        float raise = Pose.span(t, 0.0F, 10.0F);
        float fall = drop(t, 18.0F, 28.0F);
        float bounce = bounce(t, 28.0F);
        float jerk = Mth.sin(t * 2.9F) + Mth.sin(t * 4.7F) * 0.5F;
        this.body.zRot = 0.06F * Mth.sin(t * 6.1F) * surge;
        this.body.xRot = -0.15F * raise * (1.0F - fall);
        this.head.xRot = -0.6F * raise * (1.0F - fall) + 0.15F * Mth.sin(t * 5.3F) * surge;
        this.head.zRot = 0.2F * Mth.sin(t * 3.7F) * surge;
        this.arm0.xRot = Mth.lerp(fall, -1.2F * raise + 0.3F * Mth.sin(t * 4.1F) * surge, -0.6F);
        this.arm1.xRot = Mth.lerp(fall, -1.2F * raise + 0.3F * Mth.sin(t * 3.6F + 1.0F) * surge, -0.6F);
        this.arm0.zRot = Mth.lerp(fall, 0.6F * raise + 0.25F * jerk * surge, 0.4F) + bounce;
        this.arm1.zRot = Mth.lerp(fall, -0.6F * raise - 0.25F * jerk * surge, -0.4F) - bounce;
        this.leg0.zRot = 0.04F * jerk * surge;
        this.leg1.zRot = -0.04F * jerk * surge;
        float tilt = Mth.lerp(fall, 0.0F, Mth.HALF_PI) - bounce;
        this.bone.xRot = -tilt;
        this.bone.y -= BACK * Mth.sin(tilt) * fall;
    }

    private void buckle(float t, float side) {
        ground();
        float give = Pose.span(t, 0.0F, 7.0F);
        float reach = Pose.span(t, 7.0F, 13.0F);
        float fall = drop(t, 12.0F, 22.0F);
        float bounce = bounce(t, 22.0F);
        ModelPart underLeg = side > 0.0F ? this.leg1 : this.leg0;
        ModelPart overLeg = side > 0.0F ? this.leg0 : this.leg1;
        ModelPart underArm = side > 0.0F ? this.arm1 : this.arm0;
        ModelPart overArm = side > 0.0F ? this.arm0 : this.arm1;
        float dip = 2.0F * give * (1.0F - fall);
        this.body.y += dip;
        this.leg0.y += dip;
        this.leg1.y += dip;
        underLeg.xRot = -0.4F * give * (1.0F - fall);
        underLeg.zRot = -side * 0.35F * give * (1.0F - fall);
        overLeg.xRot = -0.6F * fall;
        float lean = Mth.lerp(fall, 0.2F * give, Mth.HALF_PI) - bounce;
        this.bone.zRot = side * lean;
        this.bone.y -= WIDTH * Mth.sin(lean) * fall;
        underArm.zRot = -side * Mth.lerp(fall, 1.2F * reach, 2.6F);
        overArm.xRot = Mth.lerp(fall, -1.5F * reach, -0.5F);
        overArm.zRot = -side * 0.3F * fall;
        this.head.zRot = side * 0.4F * give * (1.0F - fall);
        this.head.xRot = 0.25F * Pose.span(t, 22.0F, 30.0F);
    }

    private static float drop(float t, float from, float to) {
        float x = Mth.clamp((t - from) / (to - from), 0.0F, 1.0F);
        return x * x;
    }

    private static float bounce(float t, float impact) {
        return Mth.sin(Mth.clamp((t - impact) / 5.0F, 0.0F, 1.0F) * Mth.PI) * 0.08F;
    }

    private void twitch(int part, float amount) {
        if (amount == 0.0F) {
            return;
        }
        ModelPart target = switch (part) {
            case 0 -> this.head;
            case 1 -> this.arm0;
            case 2 -> this.arm1;
            case 3 -> this.leg0;
            default -> this.leg1;
        };
        target.xRot += amount * 0.5F;
        target.zRot += amount * 0.2F;
        this.body.zRot += amount * 0.03F;
    }

    @Override
    public @NotNull ModelPart root() {
        return this.root;
    }
}
