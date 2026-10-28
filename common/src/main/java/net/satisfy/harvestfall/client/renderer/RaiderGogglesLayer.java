package net.satisfy.harvestfall.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.satisfy.harvestfall.Harvestfall;
import net.satisfy.harvestfall.client.model.entity.RaiderModel;
import net.satisfy.harvestfall.core.entity.Raider;
import net.satisfy.harvestfall.core.registry.ObjectRegistry;
import org.jetbrains.annotations.NotNull;

@Environment(EnvType.CLIENT)
public class RaiderGogglesLayer extends RenderLayer<Raider, RaiderModel<Raider>> {
    private static final ResourceLocation TEXTURE = Harvestfall.identifier("textures/models/armor/truesight_goggles.png");
    private static final float LIFT = -0.5F / 16.0F;
    private final ModelPart goggles;

    public RaiderGogglesLayer(RenderLayerParent<Raider, RaiderModel<Raider>> parent, ModelPart goggles) {
        super(parent);
        this.goggles = goggles;
    }

    @Override
    public void render(@NotNull PoseStack poseStack, @NotNull MultiBufferSource buffer, int packedLight, @NotNull Raider raider, float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        if (raider.isInvisible() || !raider.getItemBySlot(EquipmentSlot.HEAD).is(ObjectRegistry.TRUESIGHT_GOGGLES.get())) {
            return;
        }
        poseStack.pushPose();
        this.getParentModel().translateToHead(poseStack);
        poseStack.translate(0.0F, LIFT, 0.0F);
        this.goggles.render(poseStack, buffer.getBuffer(RenderType.entityCutoutNoCull(TEXTURE)), packedLight, OverlayTexture.NO_OVERLAY);
        this.goggles.render(poseStack, buffer.getBuffer(RenderType.eyes(GogglesGlowLayer.RED)), packedLight, OverlayTexture.NO_OVERLAY, 0xFFFF2020);
        poseStack.popPose();
    }
}
