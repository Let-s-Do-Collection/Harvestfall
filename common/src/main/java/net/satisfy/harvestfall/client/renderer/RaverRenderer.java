package net.satisfy.harvestfall.client.renderer;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;
import net.satisfy.harvestfall.Harvestfall;
import net.satisfy.harvestfall.client.model.entity.RaverModel;
import net.satisfy.harvestfall.core.entity.Raver;
import org.jetbrains.annotations.NotNull;

@Environment(EnvType.CLIENT)
public class RaverRenderer extends MobRenderer<Raver, RaverModel> {
    private static final int SHIRT_SALT = 11;
    private static final String[] SHIRTS = {"blue", "red", "green", "purple"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[SHIRTS.length];
    private static final RenderType GLOW = RenderType.eyes(Harvestfall.identifier("textures/entity/raver/raver_glow.png"));

    static {
        for (int i = 0; i < SHIRTS.length; i++) {
            TEXTURES[i] = Harvestfall.identifier("textures/entity/raver/" + SHIRTS[i] + ".png");
        }
    }

    public RaverRenderer(EntityRendererProvider.Context context) {
        super(context, new RaverModel(context.bakeLayer(RaverModel.LAYER_LOCATION)), 0.5F);
        this.addLayer(new GlowingItemInHandLayer<>(this, context.getItemInHandRenderer()));
        this.addLayer(new EyesLayer<>(this) {
            @Override
            public @NotNull RenderType renderType() {
                return GLOW;
            }
        });
    }

    @Override
    public @NotNull ResourceLocation getTextureLocation(@NotNull Raver entity) {
        return TEXTURES[entity.trait(SHIRT_SALT, SHIRTS.length)];
    }
}
