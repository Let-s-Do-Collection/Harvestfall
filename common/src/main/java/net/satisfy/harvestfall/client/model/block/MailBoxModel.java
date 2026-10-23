package net.satisfy.harvestfall.client.model.block;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.world.entity.Entity;
import net.satisfy.harvestfall.Harvestfall;

public class MailBoxModel<T extends Entity> extends EntityModel<T> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Harvestfall.identifier("mailbox"), "main");
    private final ModelPart base;
    private final ModelPart box;
    private final ModelPart bannerStand;
    public final ModelPart bannerAnim;
    public final ModelPart opening;

    public MailBoxModel(ModelPart root) {
        this.base = root.getChild("base");
        this.box = root.getChild("box");
        this.bannerStand = root.getChild("banner_stand");
        this.bannerAnim = this.bannerStand.getChild("banner_anim");
        this.opening = root.getChild("opening");
    }

    @SuppressWarnings("unused")
    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        partdefinition.addOrReplaceChild("base", CubeListBuilder.create()
                        .texOffs(36, 0).addBox(-8.0F, -8.0F, 2.0F, 6.0F, 5.0F, 6.0F, new CubeDeformation(0.0F))
                        .texOffs(0, 0).addBox(-11.0F, -3.0F, -1.0F, 12.0F, 3.0F, 12.0F, new CubeDeformation(0.0F)),
                PartPose.offset(5.0F, 24.0F, -5.0F));

        partdefinition.addOrReplaceChild("box", CubeListBuilder.create()
                        .texOffs(0, 15).addBox(-14.0F, 1.0F, -2.0F, 16.0F, 2.0F, 16.0F, new CubeDeformation(0.0F))
                        .texOffs(0, 39).addBox(-14.0F, -8.0F, -2.0F, 16.0F, 3.0F, 16.0F, new CubeDeformation(0.0F))
                        .texOffs(0, 19).addBox(0.0F, -5.0F, -1.0F, 1.0F, 6.0F, 14.0F, new CubeDeformation(0.0F))
                        .texOffs(29, 32).addBox(-12.0F, -5.0F, 12.0F, 12.0F, 6.0F, 1.0F, new CubeDeformation(0.0F))
                        .texOffs(0, 19).addBox(-13.0F, -5.0F, -1.0F, 1.0F, 6.0F, 14.0F, new CubeDeformation(0.0F)),
                PartPose.offset(6.0F, 13.0F, -6.0F));

        PartDefinition bannerStand = partdefinition.addOrReplaceChild("banner_stand", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(6.0F, -1.0F, -1.0F, 2.0F, 10.0F, 2.0F, new CubeDeformation(0.0F))
                        .texOffs(0, 60).addBox(0.0F, -3.0F, -1.0F, 14.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)),
                PartPose.offset(-7.0F, -4.0F, 0.0F));

        bannerStand.addOrReplaceChild("banner_anim", CubeListBuilder.create()
                        .texOffs(0, 15).addBox(1.0F, -1.0F, 0.0F, 4.0F, 9.0F, 0.0F, new CubeDeformation(0.0F))
                        .texOffs(0, 15).addBox(9.0F, -1.0F, 0.0F, 4.0F, 9.0F, 0.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 0.0F, 0.0F));

        partdefinition.addOrReplaceChild("opening", CubeListBuilder.create()
                        .texOffs(29, 32).addBox(-6.0F, -6.0F, -0.5F, 12.0F, 6.0F, 1.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 14.0F, -6.5F));

        return LayerDefinition.create(meshdefinition, 64, 64);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int i, int j, int k) {
        base.render(poseStack, vertexConsumer, i, j, k);
        box.render(poseStack, vertexConsumer, i, j, k);
        bannerStand.render(poseStack, vertexConsumer, i, j, k);
        opening.render(poseStack, vertexConsumer, i, j, k);
    }
}
