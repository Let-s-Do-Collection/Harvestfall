package net.satisfy.harvestfall.client.renderer;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.satisfy.harvestfall.Harvestfall;
import net.satisfy.harvestfall.client.model.entity.SpeakerModel;
import net.satisfy.harvestfall.core.entity.Speaker;
import org.jetbrains.annotations.NotNull;

@Environment(EnvType.CLIENT)
public class SpeakerRenderer extends MobRenderer<Speaker, SpeakerModel> {
    private static final ResourceLocation TEXTURE = Harvestfall.identifier("textures/entity/speaker.png");

    public SpeakerRenderer(EntityRendererProvider.Context context) {
        super(context, new SpeakerModel(context.bakeLayer(SpeakerModel.LAYER_LOCATION)), 0.6F);
    }

    @Override
    public @NotNull ResourceLocation getTextureLocation(@NotNull Speaker entity) {
        return TEXTURE;
    }

    @Override
    protected float getFlipDegrees(@NotNull Speaker entity) {
        return 0.0F;
    }
}
