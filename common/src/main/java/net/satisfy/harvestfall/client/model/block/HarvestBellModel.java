package net.satisfy.harvestfall.client.model.block;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.RenderType;
import net.satisfy.harvestfall.Harvestfall;

public class HarvestBellModel extends Model {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Harvestfall.identifier("harvest_bell"), "main");
    private final ModelPart bone;

    public HarvestBellModel(ModelPart root) {
        super(RenderType::entityCutoutNoCull);
        this.bone = root.getChild("bone");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();
        PartDefinition bone = partdefinition.addOrReplaceChild("bone", CubeListBuilder.create().texOffs(0, 0).addBox(-15.0F, -2.0F, 1.0F, 14.0F, 2.0F, 14.0F, new CubeDeformation(0.0F))
                .texOffs(0, 16).addBox(-14.0F, -14.0F, 2.0F, 12.0F, 12.0F, 12.0F, new CubeDeformation(0.0F)), PartPose.offset(8.0F, 24.0F, -8.0F));
        bone.addOrReplaceChild("chain_r1", CubeListBuilder.create().texOffs(36, 23).addBox(0.0F, -2.0F, 0.0F, 0.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-9.0607F, -14.0F, 6.9393F, 0.0F, 0.7854F, 0.0F));
        bone.addOrReplaceChild("chain_r2", CubeListBuilder.create().texOffs(30, 23).addBox(0.0F, -2.0F, 0.0F, 0.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-6.9393F, -14.0F, 6.9393F, 0.0F, -0.7854F, 0.0F));
        return LayerDefinition.create(meshdefinition, 64, 64);
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int light, int overlay, int color) {
        bone.render(poseStack, vertexConsumer, light, overlay, color);
    }
}
