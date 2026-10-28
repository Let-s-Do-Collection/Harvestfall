package net.satisfy.harvestfall.client.model.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.satisfy.harvestfall.client.weather.DustStormClient;
import net.satisfy.harvestfall.core.world.biome.HarvestfallBiomeKeys;
import net.satisfy.harvestfall.core.world.weather.DustStorm;

@Environment(EnvType.CLIENT)
public final class StormPose {
    private StormPose() {
    }

    public static float amount(LivingEntity entity, float partialTick) {
        if (!(entity.level() instanceof ClientLevel level) || entity.isPassenger() || !level.getBiome(entity.blockPosition()).is(HarvestfallBiomeKeys.IS_HARVESTFALL) || !DustStormClient.isOutdoors(level, entity)) {
            return 0.0F;
        }
        return DustStorm.strength(level, partialTick);
    }

    public static void hunch(float amount, ModelPart body, ModelPart head) {
        if (amount <= 0.0F) {
            return;
        }
        body.xRot += 0.3F * amount;
        head.xRot -= 0.1F * amount;
    }

    public static void shieldEyes(float amount, float ageInTicks, ModelPart arm) {
        if (amount <= 0.0F) {
            return;
        }
        float gust = Mth.sin(ageInTicks * 1.7F) * 0.04F * amount;
        arm.xRot = Mth.lerp(amount, arm.xRot, -2.3F) + gust;
        arm.yRot = Mth.lerp(amount, arm.yRot, 0.65F);
        arm.zRot = Mth.lerp(amount, arm.zRot, -0.15F) + gust * 0.5F;
    }
}
