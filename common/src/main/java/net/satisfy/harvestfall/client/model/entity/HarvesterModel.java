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
    private final ModelPart head;

    public HarvesterModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("bone").getChild("body").getChild("Head");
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

        bone.addOrReplaceChild("leg0", CubeListBuilder.create().texOffs(0, 81).addBox(-3.5F, -1.0F, -3.0F, 6.0F, 13.0F, 6.0F, new CubeDeformation(0.0F))
                .texOffs(92, 47).addBox(-4.5F, 10.0F, -4.0F, 8.0F, 3.0F, 8.0F, new CubeDeformation(0.0F))
                .texOffs(80, 67).addBox(-4.5F, -1.0F, -4.0F, 8.0F, 6.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offset(-4.0F, 6.0F, 0.0F));

        bone.addOrReplaceChild("leg1", CubeListBuilder.create().texOffs(80, 81).addBox(-3.5F, -1.0F, -3.0F, 6.0F, 13.0F, 6.0F, new CubeDeformation(0.0F))
                .texOffs(86, 0).addBox(-4.5F, 9.0F, -4.0F, 8.0F, 4.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offset(5.0F, 6.0F, 0.0F));

        return LayerDefinition.create(meshdefinition, 128, 128);
    }

    @Override
    public void setupAnim(@NotNull T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.root.getAllParts().forEach(ModelPart::resetPose);
        if (entity.isRemains()) {
            KeyframeAnimations.animate(this, HarvesterAnimation.death, DEATH_END, 1.0F, cache);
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
    }

    @Override
    public @NotNull ModelPart root() {
        return this.root;
    }
}
