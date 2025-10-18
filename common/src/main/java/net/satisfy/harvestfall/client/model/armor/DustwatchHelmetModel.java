package net.satisfy.harvestfall.client.model.armor;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.world.entity.Entity;
import net.satisfy.harvestfall.Harvestfall;
import org.jetbrains.annotations.NotNull;

public class DustwatchHelmetModel<T extends Entity> extends EntityModel<T> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Harvestfall.identifier("dustwatch_helmet"), "main");
    private final ModelPart head_anchor;
    private final ModelPart dustwatch_helmet;
    private final float baseLocalY;

    public DustwatchHelmetModel(ModelPart root) {
        this.head_anchor = root.getChild("head_anchor");
        this.dustwatch_helmet = this.head_anchor.getChild("dustwatch_helmet");
        this.baseLocalY = this.dustwatch_helmet.y;
    }

    @SuppressWarnings("unused")
    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition head_anchor = partdefinition.addOrReplaceChild("head_anchor", CubeListBuilder.create(), PartPose.ZERO);

        PartDefinition dustwatch_helmet = head_anchor.addOrReplaceChild("dustwatch_helmet", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -2.7184F, -4.5153F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.25F)).texOffs(28, 14).addBox(0.0F, -5.7184F, -0.5153F, 0.0F, 11.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 16.7184F, 0.5153F));

        PartDefinition helmet_lid_r1 = dustwatch_helmet.addOrReplaceChild("helmet_lid_r1", CubeListBuilder.create().texOffs(56, 32).addBox(-4.0F, -2.5F, -3.0F, 8.0F, 5.0F, 6.0F, new CubeDeformation(0.275F)), net.minecraft.client.model.geom.PartPose.offsetAndRotation(0.0F, -1.0633F, -2.9694F, -0.7854F, 0.0F, 0.0F));

        return LayerDefinition.create(meshdefinition, 128, 128);
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, int color) {
        poseStack.pushPose();
        head_anchor.render(poseStack, vertexConsumer, packedLight, packedOverlay, color);
        poseStack.popPose();
    }

    @Override
    public void setupAnim(@NotNull T entity, float f, float g, float h, float i, float j) {
    }

    public void copyHead(ModelPart model) {
        head_anchor.xRot = model.xRot;
        head_anchor.yRot = model.yRot;
        head_anchor.zRot = model.zRot;
        head_anchor.setPos(model.x, model.y, model.z);
    }

    public void setVerticalOffset(float dy) {
        dustwatch_helmet.y = baseLocalY + dy;
    }
}