package net.satisfy.harvestfall.client.renderer;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.satisfy.harvestfall.Harvestfall;
import net.satisfy.harvestfall.client.model.entity.CinderraiderModel;
import net.satisfy.harvestfall.core.entity.Cinderraider;
import org.jetbrains.annotations.NotNull;

@Environment(EnvType.CLIENT)
public class CinderraiderRenderer extends MobRenderer<Cinderraider, CinderraiderModel<Cinderraider>> {
    private static final ResourceLocation TEXTURE = Harvestfall.identifier("textures/entity/cinderraider.png");

    public CinderraiderRenderer(EntityRendererProvider.Context context) {
        super(context, new CinderraiderModel<>(context.bakeLayer(CinderraiderModel.LAYER_LOCATION)), 0.5F);
    }

    @Override
    protected int getBlockLightLevel(@NotNull Cinderraider entity, @NotNull BlockPos pos) {
        return entity.isCasting() ? 15 : super.getBlockLightLevel(entity, pos);
    }

    @Override
    public @NotNull ResourceLocation getTextureLocation(@NotNull Cinderraider entity) {
        return TEXTURE;
    }
}
