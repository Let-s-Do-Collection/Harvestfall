package net.satisfy.harvestfall.client.renderer;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.resources.ResourceLocation;
import net.satisfy.harvestfall.Harvestfall;
import net.satisfy.harvestfall.client.model.entity.IronwardenModel;
import net.satisfy.harvestfall.core.entity.Ironwarden;
import org.jetbrains.annotations.NotNull;

@Environment(EnvType.CLIENT)
public class IronwardenRenderer extends MobRenderer<Ironwarden, IronwardenModel<Ironwarden>> {
    private static final ResourceLocation TEXTURE = Harvestfall.identifier("textures/entity/ironwarden/ironwarden.png");
    private static final RenderType GLOW = RenderType.eyes(Harvestfall.identifier("textures/entity/ironwarden/ironwarden_glow.png"));

    public IronwardenRenderer(EntityRendererProvider.Context context) {
        super(context, new IronwardenModel<>(context.bakeLayer(IronwardenModel.LAYER_LOCATION)), 0.6F);
        this.addLayer(new EyesLayer<>(this) {
            @Override
            public @NotNull RenderType renderType() {
                return GLOW;
            }
        });
        this.addLayer(new ItemInHandLayer<>(this, context.getItemInHandRenderer()));
    }

    @Override
    protected float getFlipDegrees(@NotNull Ironwarden entity) {
        return 0.0F;
    }

    @Override
    public @NotNull ResourceLocation getTextureLocation(@NotNull Ironwarden entity) {
        return TEXTURE;
    }
}
