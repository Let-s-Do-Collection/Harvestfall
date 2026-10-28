package net.satisfy.harvestfall.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.satisfy.foundation.client.armor.ArmorModels;
import net.satisfy.harvestfall.Harvestfall;
import net.satisfy.harvestfall.core.registry.ObjectRegistry;
import org.jetbrains.annotations.NotNull;

@Environment(EnvType.CLIENT)
public class GogglesGlowLayer<T extends LivingEntity, M extends HumanoidModel<T>> extends RenderLayer<T, M> {
    public static final ResourceLocation GREEN = Harvestfall.identifier("textures/models/armor/truesight_goggles_glow.png");
    public static final ResourceLocation RED = Harvestfall.identifier("textures/models/armor/truesight_goggles_glow_red.png");

    public GogglesGlowLayer(RenderLayerParent<T, M> parent) {
        super(parent);
    }

    @Override
    public void render(@NotNull PoseStack poseStack, @NotNull MultiBufferSource buffer, int packedLight, T entity, float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        ItemStack stack = entity.getItemBySlot(EquipmentSlot.HEAD);
        if (entity.isInvisible() || !stack.is(ObjectRegistry.TRUESIGHT_GOGGLES.get())) {
            return;
        }
        HumanoidModel<?> model = ArmorModels.getModel(stack, EquipmentSlot.HEAD, this.getParentModel());
        if (model != null) {
            model.renderToBuffer(poseStack, buffer.getBuffer(RenderType.eyes(GREEN)), packedLight, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
        }
    }
}
