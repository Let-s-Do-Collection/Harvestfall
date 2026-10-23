package net.satisfy.harvestfall.client.model.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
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
import net.satisfy.harvestfall.Harvestfall;
import net.satisfy.harvestfall.core.entity.Strawlurker;
import org.jetbrains.annotations.NotNull;

@Environment(EnvType.CLIENT)
public class StrawlurkerModel<T extends Strawlurker> extends HierarchicalModel<T> implements HeadedModel {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Harvestfall.identifier("strawlurker"), "main");
    private final ModelPart root;
    private final ModelPart head;

    public StrawlurkerModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("waist").getChild("head");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition waist = partdefinition.addOrReplaceChild("waist", CubeListBuilder.create(), PartPose.offset(0.0F, 12.0F, 0.0F));

        waist.addOrReplaceChild("Body", CubeListBuilder.create().texOffs(16, 20).addBox(-4.0F, -6.0F, -3.0F, 8.0F, 12.0F, 6.0F, new CubeDeformation(0.0F))
                .texOffs(0, 38).addBox(-5.0F, -7.0F, -4.0F, 10.0F, 18.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -6.0F, 0.0F));

        PartDefinition head = waist.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -10.0F, -4.0F, 8.0F, 10.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -12.0F, 0.0F));

        head.addOrReplaceChild("nose", CubeListBuilder.create().texOffs(24, 0).addBox(-1.0F, -1.0F, -6.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -2.0F, 0.0F));

        head.addOrReplaceChild("mask", CubeListBuilder.create().texOffs(32, 0).mirror().addBox(-4.0F, -4.0F, -4.0F, 8.0F, 7.0F, 8.0F, new CubeDeformation(0.25F)).mirror(false), PartPose.offset(0.0F, 0.0F, 0.0F));

        head.addOrReplaceChild("hat", CubeListBuilder.create().texOffs(27, 49).addBox(-6.0F, -6.0F, -6.0F, 12.0F, 0.0F, 12.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition rightArm = waist.addOrReplaceChild("RightArm", CubeListBuilder.create().texOffs(44, 26).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(-5.0F, -10.0F, 0.0F));

        rightArm.addOrReplaceChild("armor", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));

        waist.addOrReplaceChild("LeftArm", CubeListBuilder.create().texOffs(44, 26).mirror().addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(5.0F, -10.0F, 0.0F));

        PartDefinition rightLeg = waist.addOrReplaceChild("RightLeg", CubeListBuilder.create().texOffs(0, 22).mirror().addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(-2.0F, 0.0F, 0.0F));

        rightLeg.addOrReplaceChild("padding", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));

        waist.addOrReplaceChild("LeftLeg", CubeListBuilder.create().texOffs(0, 22).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(2.0F, 0.0F, 0.0F));

        return LayerDefinition.create(meshdefinition, 64, 64);
    }

    @Override
    public void setupAnim(@NotNull T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.root.getAllParts().forEach(ModelPart::resetPose);
        if (entity.getAction() == Strawlurker.ACTION_NONE) {
            this.animateWalk(StrawlurkerAnimation.walk, limbSwing, limbSwingAmount, 2.0F, 2.5F);
        }
        this.animate(entity.idleAnimationState, StrawlurkerAnimation.idle, ageInTicks, 1.0F);
        this.animate(entity.attackAnimationState, StrawlurkerAnimation.attack, ageInTicks, 1.0F);
        this.animate(entity.criticalAnimationState, StrawlurkerAnimation.critical_attack, ageInTicks, 1.0F);
        this.animate(entity.jumpAnimationState, StrawlurkerAnimation.jump, ageInTicks, 1.0F);
        this.head.yRot += netHeadYaw * ((float) Math.PI / 180.0F);
        this.head.xRot += headPitch * ((float) Math.PI / 180.0F);
    }

    @Override
    public @NotNull ModelPart root() {
        return this.root;
    }

    @Override
    public @NotNull ModelPart getHead() {
        return this.head;
    }
}
