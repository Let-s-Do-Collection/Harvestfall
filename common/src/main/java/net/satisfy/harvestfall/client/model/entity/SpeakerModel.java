package net.satisfy.harvestfall.client.model.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.util.Mth;
import net.satisfy.harvestfall.Harvestfall;
import net.satisfy.harvestfall.core.entity.BigCheese;
import net.satisfy.harvestfall.core.entity.Speaker;
import org.jetbrains.annotations.NotNull;

@Environment(EnvType.CLIENT)
public class SpeakerModel extends HierarchicalModel<Speaker> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Harvestfall.identifier("speaker"), "main");
    private static final float THUMP = 0.04F;

    private final ModelPart root;
    private final ModelPart box;

    public SpeakerModel(ModelPart root) {
        this.root = root;
        this.box = root.getChild("box");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        mesh.getRoot().addOrReplaceChild("box", CubeListBuilder.create().texOffs(0, 0).addBox(-8.0F, -32.0F, -8.0F, 16.0F, 32.0F, 16.0F), PartPose.offset(0.0F, 24.0F, 0.0F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(@NotNull Speaker entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        float beats = BigCheese.beats(entity.level().getGameTime(), ageInTicks - entity.tickCount);
        float pulse = Mth.sin(beats * Mth.PI);
        float scale = 1.0F + pulse * pulse * THUMP;
        float tall = 1.0F + pulse * pulse * THUMP * 0.5F;
        this.box.zRot = 0.0F;
        this.box.xRot = 0.0F;
        if (entity.deathTime > 0) {
            float dying = Mth.clamp((entity.deathTime + ageInTicks - entity.tickCount) / Speaker.DEATH_TICKS, 0.0F, 1.0F);
            float wobble = Mth.sin(ageInTicks * (2.0F + dying * 4.0F));
            scale += dying * 0.45F + wobble * 0.06F * dying;
            tall += dying * 0.3F - wobble * 0.05F * dying;
            this.box.zRot = wobble * 0.12F * dying;
            this.box.xRot = Mth.cos(ageInTicks * 3.1F) * 0.08F * dying;
        }
        this.box.xScale = scale;
        this.box.yScale = tall;
        this.box.zScale = scale;
    }

    @Override
    public @NotNull ModelPart root() {
        return this.root;
    }
}
