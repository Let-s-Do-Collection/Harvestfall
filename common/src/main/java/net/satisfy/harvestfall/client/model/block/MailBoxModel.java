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
    private final ModelPart banner_stand;
    public final ModelPart banner1;
    public final ModelPart banner2;

    public MailBoxModel(ModelPart root) {
        this.base = root.getChild("base");
        this.box = root.getChild("box");
        this.banner_stand = root.getChild("banner_stand");
        this.banner1 = this.banner_stand.getChild("banner1");
        this.banner2 = this.banner_stand.getChild("banner2");
    }

    @SuppressWarnings("unused")
    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition base = partdefinition.addOrReplaceChild("base", CubeListBuilder.create()
                        .texOffs(36, 0)
                        .addBox(-8.0F, -8.0F, 2.0F, 6.0F, 5.0F, 6.0F, new CubeDeformation(0.0F))
                        .texOffs(0, 0)
                        .addBox(-11.0F, -3.0F, -1.0F, 12.0F, 3.0F, 12.0F, new CubeDeformation(0.0F)),
                PartPose.offset(5.0F, 24.0F, -5.0F));

        PartDefinition box = partdefinition.addOrReplaceChild("box", CubeListBuilder.create()
                        .texOffs(0, 15)
                        .addBox(-14.0F, 1.0F, -2.0F, 16.0F, 2.0F, 16.0F, new CubeDeformation(0.0F))
                        .texOffs(0, 39)
                        .addBox(-14.0F, -8.0F, -2.0F, 16.0F, 3.0F, 16.0F, new CubeDeformation(0.0F))
                        .texOffs(0, 19)
                        .addBox(-13.0F, -5.0F, -1.0F, 14.0F, 6.0F, 14.0F, new CubeDeformation(0.0F)),
                PartPose.offset(6.0F, 13.0F, -6.0F));

        PartDefinition banner_stand = partdefinition.addOrReplaceChild("banner_stand", CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(6.0F, -1.0F, -1.0F, 2.0F, 10.0F, 2.0F, new CubeDeformation(0.0F))
                        .texOffs(0, 60)
                        .addBox(0.0F, -3.0F, -1.0F, 14.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)),
                PartPose.offset(-7.0F, -4.0F, 0.0F));

        PartDefinition banner1 = banner_stand.addOrReplaceChild("banner1", CubeListBuilder.create()
                        .texOffs(0, 15)
                        .addBox(1.0F, -1.0F, 0.0F, 4.0F, 9.0F, 0.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition banner2 = banner_stand.addOrReplaceChild("banner2", CubeListBuilder.create()
                        .texOffs(0, 15)
                        .addBox(9.0F, -1.0F, 0.0F, 4.0F, 9.0F, 0.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 0.0F, 0.0F));

        return LayerDefinition.create(meshdefinition, 64, 64);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int i, int j, int k) {
        base.render(poseStack, vertexConsumer, i, j, k);
        box.render(poseStack, vertexConsumer, i, j, k);
        banner_stand.render(poseStack, vertexConsumer, i, j, k);
    }
}
