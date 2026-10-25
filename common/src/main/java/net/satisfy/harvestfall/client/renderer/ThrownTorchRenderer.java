package net.satisfy.harvestfall.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.satisfy.harvestfall.client.sound.TorchFlightSoundInstance;
import net.satisfy.harvestfall.core.entity.ThrownTorch;
import org.jetbrains.annotations.NotNull;

public class ThrownTorchRenderer extends ThrownItemRenderer<ThrownTorch> {
    public ThrownTorchRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(@NotNull ThrownTorch torch, float entityYaw, float partialTick, @NotNull PoseStack poseStack, @NotNull MultiBufferSource buffer, int packedLight) {
        TorchFlightSoundInstance.ensurePlaying(torch);
        super.render(torch, entityYaw, partialTick, poseStack, buffer, packedLight);
    }
}
