package net.satisfy.harvestfall.client.renderer;

import net.minecraft.client.renderer.entity.ArrowRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.satisfy.harvestfall.Harvestfall;
import net.satisfy.harvestfall.core.entity.ShockedArrow;
import org.jetbrains.annotations.NotNull;

public class ShockedArrowRenderer extends ArrowRenderer<ShockedArrow> {
    private static final ResourceLocation TEXTURE = Harvestfall.identifier("textures/entity/projectiles/shocked_arrow.png");

    public ShockedArrowRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public @NotNull ResourceLocation getTextureLocation(@NotNull ShockedArrow arrow) {
        return TEXTURE;
    }
}
