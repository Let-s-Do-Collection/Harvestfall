package net.satisfy.harvestfall.client.model.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.animation.definitions.BreezeAnimation;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.satisfy.harvestfall.core.entity.DustDevil;
import org.jetbrains.annotations.NotNull;

@Environment(EnvType.CLIENT)
public class DustDevilModel<T extends DustDevil> extends HierarchicalModel<T> {
    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart eyes;
    private final ModelPart wind;
    private final ModelPart windTop;
    private final ModelPart windMid;
    private final ModelPart windBottom;
    private final ModelPart rods;

    public DustDevilModel(ModelPart root) {
        this.root = root;
        this.wind = root.getChild("wind_body");
        this.windBottom = this.wind.getChild("wind_bottom");
        this.windMid = this.windBottom.getChild("wind_mid");
        this.windTop = this.windMid.getChild("wind_top");
        this.head = root.getChild("body").getChild("head");
        this.eyes = this.head.getChild("eyes");
        this.rods = root.getChild("body").getChild("rods");
    }

    @Override
    public void setupAnim(@NotNull T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.root().getAllParts().forEach(ModelPart::resetPose);
        float swirl = ageInTicks * Mth.PI * -0.1F;
        this.windTop.x = Mth.cos(swirl) * 0.6F;
        this.windTop.z = Mth.sin(swirl) * 0.6F;
        this.windMid.x = Mth.sin(swirl) * 0.5F * 0.8F;
        this.windMid.z = Mth.cos(swirl) * 0.8F;
        this.windBottom.x = Mth.cos(swirl) * -0.25F;
        this.windBottom.z = Mth.sin(swirl) * -0.25F;
        this.head.y = 4.0F + Mth.cos(swirl) / 4.0F;
        this.rods.yRot = ageInTicks * Mth.PI * 0.1F;
        this.animate(entity.shootAnimationState, BreezeAnimation.SHOOT, ageInTicks);
    }

    @Override
    public @NotNull ModelPart root() {
        return this.root;
    }

    public ModelPart head() {
        return this.head;
    }

    public ModelPart eyes() {
        return this.eyes;
    }

    public ModelPart rods() {
        return this.rods;
    }

    public ModelPart wind() {
        return this.wind;
    }
}
