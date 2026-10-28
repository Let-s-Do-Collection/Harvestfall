package net.satisfy.harvestfall.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.satisfy.harvestfall.client.model.entity.HarrowerModel;
import net.satisfy.harvestfall.core.entity.Harrower;
import net.satisfy.harvestfall.core.entity.HarrowerProfession;
import org.jetbrains.annotations.NotNull;

import java.util.EnumMap;
import java.util.Map;

@Environment(EnvType.CLIENT)
public class HarrowerRenderer extends MobRenderer<Harrower, HarrowerModel<Harrower>> {
    private static final VariantTextures TEXTURES = new VariantTextures("harrower", "brown", "moss", "wine", "slate");

    public HarrowerRenderer(EntityRendererProvider.Context context) {
        super(context, new HarrowerModel<>(context.bakeLayer(HarrowerModel.LAYER_LOCATION)), 0.5F);
        this.addLayer(new EyeColorLayer<>(this));
        this.addLayer(new RobeLayer(this));
        this.addLayer(new ProfessionLayer(this));
        this.addLayer(new ItemInHandLayer<>(this, context.getItemInHandRenderer()) {
            @Override
            public void render(@NotNull PoseStack poseStack, @NotNull MultiBufferSource buffer, int packedLight, @NotNull Harrower harrower, float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
                if (harrower.isBlowingHorn() || harrower.isTicketSeller() && !harrower.isCowering()) {
                    super.render(poseStack, buffer, packedLight, harrower, limbSwing, limbSwingAmount, partialTick, ageInTicks, netHeadYaw, headPitch);
                }
            }
        });
    }

    @Override
    protected float getFlipDegrees(@NotNull Harrower entity) {
        return 0.0F;
    }

    @Override
    public @NotNull ResourceLocation getTextureLocation(@NotNull Harrower entity) {
        return TEXTURES.get(entity);
    }

    private static class RobeLayer extends RenderLayer<Harrower, HarrowerModel<Harrower>> {
        RobeLayer(RenderLayerParent<Harrower, HarrowerModel<Harrower>> parent) {
            super(parent);
        }

        @Override
        public void render(@NotNull PoseStack poseStack, @NotNull MultiBufferSource buffer, int packedLight, @NotNull Harrower harrower, float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (harrower.isInvisible()) {
                return;
            }
            HarrowerModel<Harrower> model = this.getParentModel();
            model.setOverlayPass(true);
            renderColoredCutoutModel(model, RobeTextures.get(TEXTURES.outfit(harrower)), poseStack, buffer, packedLight, harrower, -1);
            model.setOverlayPass(false);
        }
    }

    private static class ProfessionLayer extends RenderLayer<Harrower, HarrowerModel<Harrower>> {
        private static final Map<HarrowerProfession, ResourceLocation> TEXTURES = new EnumMap<>(HarrowerProfession.class);

        static {
            for (HarrowerProfession profession : HarrowerProfession.values()) {
                TEXTURES.put(profession, ResourceLocation.withDefaultNamespace("textures/entity/villager/profession/" + profession.getSerializedName() + ".png"));
            }
        }

        ProfessionLayer(RenderLayerParent<Harrower, HarrowerModel<Harrower>> parent) {
            super(parent);
        }

        @Override
        public void render(@NotNull PoseStack poseStack, @NotNull MultiBufferSource buffer, int packedLight, @NotNull Harrower harrower, float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (harrower.isInvisible()) {
                return;
            }
            HarrowerModel<Harrower> model = this.getParentModel();
            model.setOverlayPass(true);
            renderColoredCutoutModel(model, TEXTURES.get(harrower.getProfession()), poseStack, buffer, packedLight, harrower, -1);
            model.setOverlayPass(false);
        }
    }
}
