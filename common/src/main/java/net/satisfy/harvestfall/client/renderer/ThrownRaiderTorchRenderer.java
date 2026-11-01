package net.satisfy.harvestfall.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.satisfy.harvestfall.client.sound.RaiderTorchFlightSoundInstance;
import net.satisfy.harvestfall.core.entity.ThrownRaiderTorch;
import org.jetbrains.annotations.NotNull;

public class ThrownRaiderTorchRenderer extends ThrownItemRenderer<ThrownRaiderTorch> {
    public ThrownRaiderTorchRenderer(EntityRendererProvider.Context context) {
        super(context, 1.0F, true);
    }

    @Override
    public void render(@NotNull ThrownRaiderTorch torch, float entityYaw, float partialTick, @NotNull PoseStack poseStack, @NotNull MultiBufferSource buffer, int packedLight) {
        RaiderTorchFlightSoundInstance.ensurePlaying(torch);
        super.render(torch, entityYaw, partialTick, poseStack, buffer, packedLight);
    }
}
