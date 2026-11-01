package net.satisfy.harvestfall.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.world.phys.AABB;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.client.renderer.entity.layers.EnergySwirlLayer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.model.EntityModel;
import net.satisfy.harvestfall.Harvestfall;
import net.satisfy.harvestfall.client.model.entity.BigCheeseModel;
import net.satisfy.harvestfall.core.block.entity.LockedRustBandedDoorBlockEntity;
import net.satisfy.harvestfall.core.entity.BigCheese;
import org.jetbrains.annotations.NotNull;

@Environment(EnvType.CLIENT)
public class BigCheeseRenderer extends MobRenderer<BigCheese, BigCheeseModel> {
    private static final ResourceLocation TEXTURE = Harvestfall.identifier("textures/entity/big_cheese/big_cheese.png");
    private static final RenderType GLOW = RenderType.eyes(Harvestfall.identifier("textures/entity/big_cheese/big_cheese_glow.png"));
    private static final float SCALE = 1.1F;

    public BigCheeseRenderer(EntityRendererProvider.Context context) {
        super(context, new BigCheeseModel(context.bakeLayer(BigCheeseModel.LAYER_LOCATION)), 0.6F);
        this.addLayer(new ItemInHandLayer<>(this, context.getItemInHandRenderer()));
        this.addLayer(new ShieldLayer(this, new BigCheeseModel(context.bakeLayer(BigCheeseModel.SHIELD_LOCATION))));
        this.addLayer(new EyesLayer<>(this) {
            @Override
            public @NotNull RenderType renderType() {
                return GLOW;
            }
        });
    }

    @Override
    public void render(@NotNull BigCheese entity, float entityYaw, float partialTick, @NotNull PoseStack poseStack, @NotNull MultiBufferSource buffers, int light) {
        super.render(entity, entityYaw, partialTick, poseStack, buffers, light);
        AABB arena = entity.arena();
        if (arena == null || !entity.isAlive()) {
            return;
        }
        double x = Mth.lerp(partialTick, entity.xOld, entity.getX());
        double y = Mth.lerp(partialTick, entity.yOld, entity.getY());
        double z = Mth.lerp(partialTick, entity.zOld, entity.getZ());
        VertexConsumer consumer = LockedCellarRenderer.swirl(buffers, entity.level().getGameTime() + partialTick);
        PoseStack.Pose pose = poseStack.last();
        for (LockedRustBandedDoorBlockEntity.Face face : entity.hull()) {
            LockedCellarRenderer.renderFace(pose, consumer, face.box().move(-x, -y, -z), face.direction());
        }
    }

    @Override
    public boolean shouldRender(@NotNull BigCheese entity, @NotNull Frustum frustum, double x, double y, double z) {
        AABB arena = entity.arena();
        return super.shouldRender(entity, frustum, x, y, z) || arena != null && frustum.isVisible(arena);
    }

    @Override
    protected void scale(@NotNull BigCheese entity, PoseStack poseStack, float partialTick) {
        poseStack.scale(SCALE, SCALE, SCALE);
    }

    @Override
    protected float getFlipDegrees(@NotNull BigCheese entity) {
        return 0.0F;
    }

    @Override
    public @NotNull ResourceLocation getTextureLocation(@NotNull BigCheese entity) {
        return TEXTURE;
    }

    private static class ShieldLayer extends EnergySwirlLayer<BigCheese, BigCheeseModel> {
        private final BigCheeseModel model;

        ShieldLayer(RenderLayerParent<BigCheese, BigCheeseModel> parent, BigCheeseModel model) {
            super(parent);
            this.model = model;
        }

        @Override
        protected float xOffset(float tickCount) {
            return Mth.cos(tickCount * 0.02F) * 3.0F;
        }

        @Override
        protected @NotNull ResourceLocation getTextureLocation() {
            return LockedCellarRenderer.SWIRL;
        }

        @Override
        protected @NotNull EntityModel<BigCheese> model() {
            return this.model;
        }
    }
}
