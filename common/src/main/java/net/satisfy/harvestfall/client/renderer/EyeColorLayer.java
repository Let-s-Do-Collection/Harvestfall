package net.satisfy.harvestfall.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.satisfy.harvestfall.Harvestfall;
import org.jetbrains.annotations.NotNull;

@Environment(EnvType.CLIENT)
public class EyeColorLayer<T extends LivingEntity, M extends EntityModel<T>> extends RenderLayer<T, M> {
    private static final ResourceLocation EYES = Harvestfall.identifier("textures/entity/eyes.png");
    private static final int[] COLORS = {0xFF32663C, 0xFF5A3A1E, 0xFF7A1E1E, 0xFF8A6A1A, 0xFF2E4A6E, 0xFF4A4A4A};

    public EyeColorLayer(RenderLayerParent<T, M> parent) {
        super(parent);
    }

    @Override
    public void render(@NotNull PoseStack poseStack, @NotNull MultiBufferSource buffer, int packedLight, T entity, float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        if (entity.isInvisible()) {
            return;
        }
        int color = COLORS[(int) Math.floorMod(entity.getUUID().getLeastSignificantBits() >>> 8, (long) COLORS.length)];
        renderColoredCutoutModel(this.getParentModel(), EYES, poseStack, buffer, packedLight, entity, color);
    }
}
