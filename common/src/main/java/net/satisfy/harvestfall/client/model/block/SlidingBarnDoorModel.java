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

public class SlidingBarnDoorModel extends Model {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Harvestfall.identifier("sliding_barn_door"), "main");
    private final ModelPart door;

    public SlidingBarnDoorModel(ModelPart root) {
        super(RenderType::entityCutoutNoCull);
        this.door = root.getChild("door");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();
        partdefinition.addOrReplaceChild("door", CubeListBuilder.create().texOffs(0, 0).addBox(-8.0F, -48.0F, 6.0F, 32.0F, 48.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 24.0F, 0.0F));
        return LayerDefinition.create(meshdefinition, 128, 128);
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int light, int overlay, int color) {
        door.render(poseStack, vertexConsumer, light, overlay, color);
    }
}
