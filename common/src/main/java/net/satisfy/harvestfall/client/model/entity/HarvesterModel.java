package net.satisfy.harvestfall.client.model.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.animation.KeyframeAnimations;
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
import net.satisfy.harvestfall.core.entity.Harvester;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public class HarvesterModel<T extends Harvester> extends HierarchicalModel<T> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Harvestfall.identifier("harvester"), "main");
    private static final long DEATH_END = (long) (HarvesterAnimation.death.lengthInSeconds() * 1000.0F);
    private final Vector3f cache = new Vector3f();
    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart arm0;
    private final ModelPart arm1;
    private final ModelPart leg0;
    private final ModelPart leg1;

    public HarvesterModel(ModelPart root) {
        this.root = root;
        ModelPart bone = root.getChild("bone");
        this.body = bone.getChild("body");
        this.head = this.body.getChild("Head");
        this.arm0 = this.body.getChild("arm0");
        this.arm1 = this.body.getChild("arm1");
        this.leg0 = bone.getChild("leg0");
        this.leg1 = bone.getChild("leg1");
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
            KeyframeAnimations.animate(this, HarvesterAnimation.death, (long) (DEATH_END * (1.0F - Harvester.RISE_BACK * rise)), 1.0F, cache);
            twitch(entity.getTwitchPart(), entity.getTwitch(ageInTicks));
            return;
        }
        if (entity.isWaking()) {
            float progress = entity.getWakeProgress(partialTick);
            float eased = progress * progress * (3.0F - 2.0F * progress);
            float from = DEATH_END * (1.0F - Harvester.RISE_BACK * entity.getWakeFrom());
            KeyframeAnimations.animate(this, HarvesterAnimation.death, (long) (from * (1.0F - eased)), 1.0F, cache);
            float shudder = Mth.sin(ageInTicks * 2.3F) * 0.04F * (1.0F - progress);
            this.body.zRot += shudder;
            this.head.xRot -= shudder;
            return;
        }
        if (entity.isDeadOrDying()) {
            this.animate(entity.deathAnimationState, HarvesterAnimation.death, ageInTicks, 1.0F);
            return;
        }
        if (!entity.isBusy()) {
            this.animateWalk(HarvesterAnimation.walk, limbSwing, limbSwingAmount, 2.0F, 2.5F);
            this.head.yRot += netHeadYaw * ((float) Math.PI / 180.0F);
            this.head.xRot += headPitch * ((float) Math.PI / 180.0F);
        }
        this.animate(entity.idleAnimationState, HarvesterAnimation.idle, ageInTicks, 1.0F);
        this.animate(entity.harvestAnimationState, HarvesterAnimation.harvesting, ageInTicks, 1.0F);
        this.animate(entity.attackAnimationState, HarvesterAnimation.attack, ageInTicks, 1.0F);
        this.animate(entity.criticalAnimationState, HarvesterAnimation.critical_attack, ageInTicks, 1.0F);
        this.animate(entity.kickAnimationState, HarvesterAnimation.kick, ageInTicks, 1.0F);
        if (!entity.isBusy() && limbSwingAmount < 0.1F) {
            this.head.yRot += Mth.sin(ageInTicks * 0.035F) * 0.45F;
            this.head.xRot += 0.12F + Mth.sin(ageInTicks * 0.05F) * 0.05F;
        }
        HitFlinch.apply(entity, partialTick, this.body, this.head, this.arm0, this.arm1);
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
