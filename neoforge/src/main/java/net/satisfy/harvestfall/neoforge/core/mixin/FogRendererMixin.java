package net.satisfy.harvestfall.neoforge.core.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.biome.Biomes;
import net.satisfy.harvestfall.core.world.HarvestfallBiomeKeys;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FogRenderer.class)
public class FogRendererMixin {

    @Shadow private static float fogRed;
    @Shadow private static float fogGreen;
    @Shadow private static float fogBlue;

    @Unique
    private static float harvestfall_cachedFogEnd = -1.0F;
    @Unique
    private static float harvestfall_biomeFogFactor = 0.0F;

    @Inject(method = "setupFog", at = @At("TAIL"))
    private static void harvestfall_applyFog(Camera camera, FogRenderer.FogMode fogMode, float viewDistance, boolean thickFog, float partialTick, CallbackInfo ci) {
        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel level = minecraft.level;
        if (level == null) {
            return;
        }

        BlockPos cameraPos = camera.getBlockPosition();
        boolean isHarvestfall = level.getBiome(cameraPos).is(HarvestfallBiomeKeys.HARVESTFALL);

        float transitionSpeed = 0.05F;

        if (!isHarvestfall) {
            harvestfall_biomeFogFactor = Mth.lerp(transitionSpeed, harvestfall_biomeFogFactor, 0.0F);
            if (harvestfall_biomeFogFactor < 0.01F) {
                harvestfall_cachedFogEnd = -1.0F;
                harvestfall_biomeFogFactor = 0.0F;
                return;
            }
        } else {
            harvestfall_biomeFogFactor = Mth.lerp(transitionSpeed, harvestfall_biomeFogFactor, 1.0F);
        }

        boolean isGrove = level.getBiome(cameraPos).is(Biomes.GROVE);

        float dayTime = level.getTimeOfDay(partialTick);
        float sunHeight = 1.0F - Math.abs(dayTime - 0.5F) * 2.0F;

        boolean isSnowing = level.isRaining();
        boolean isThundering = level.isThundering();

        float clamped = harvestfall_getClamped(sunHeight, isSnowing, isThundering);

        float timeOfDay = level.getDayTime() % 24000L;

        float minEnd;
        float maxEnd;

        if (isThundering) {
            minEnd = 18.0F;
            maxEnd = viewDistance * 0.78F;
        } else if (isSnowing) {
            minEnd = 20.0F;
            maxEnd = viewDistance * 0.86F;
        } else if (timeOfDay >= 13000L && timeOfDay <= 23000L) {
            minEnd = 20.0F;
            maxEnd = viewDistance * 0.80F;
        } else if (timeOfDay >= 6000L) {
            minEnd = 22.0F;
            maxEnd = viewDistance * 0.90F;
        } else {
            minEnd = 24.0F;
            maxEnd = viewDistance * 0.96F;
        }

        float endFactor = 1.0F - clamped;
        float targetEnd = Mth.lerp(endFactor, minEnd, maxEnd);

        if (isGrove) {
            targetEnd *= 0.82F;
        }

        float dustFactor = harvestfall_getDustFactor(camera, level, partialTick, isSnowing, isThundering);
        targetEnd *= (1.0F - dustFactor * 0.03F);

        if (harvestfall_cachedFogEnd < 0.0F) {
            harvestfall_cachedFogEnd = targetEnd;
        } else {
            harvestfall_cachedFogEnd = Mth.lerp(0.08F, harvestfall_cachedFogEnd, targetEnd);
        }

        float blendedEnd = Mth.lerp(harvestfall_biomeFogFactor, viewDistance, harvestfall_cachedFogEnd);

        if (thickFog) {
            blendedEnd *= 0.92F;
        }

        float targetStart = Mth.clamp(viewDistance * 0.08F, 0.0F, blendedEnd - 1.0F);
        float blendedStart = Mth.lerp(harvestfall_biomeFogFactor, 0.0F, targetStart);

        RenderSystem.setShaderFogStart(blendedStart);
        RenderSystem.setShaderFogEnd(blendedEnd);
    }

    @Inject(method = "setupColor", at = @At("TAIL"))
    private static void harvestfall_applyFogColor(Camera camera, float partialTick, ClientLevel level, int renderDistanceChunks, float bossColorModifier, CallbackInfo ci) {
        BlockPos cameraPos = camera.getBlockPosition();
        if (!level.getBiome(cameraPos).is(HarvestfallBiomeKeys.HARVESTFALL)) {
            return;
        }

        boolean isSnowing = level.isRaining();
        boolean isThundering = level.isThundering();

        float dustFactor = harvestfall_getDustFactor(camera, level, partialTick, isSnowing, isThundering);
        if (dustFactor <= 0.001F) {
            return;
        }

        float dustRed = 0.86F;
        float dustGreen = 0.78F;
        float dustBlue = 0.56F;

        float colorStrength = dustFactor * 0.40F;

        fogRed = Mth.lerp(colorStrength, fogRed, dustRed);
        fogGreen = Mth.lerp(colorStrength, fogGreen, dustGreen);
        fogBlue = Mth.lerp(colorStrength, fogBlue, dustBlue);

        RenderSystem.setShaderFogColor(fogRed, fogGreen, fogBlue, 1.0F);
    }

    @Unique
    private static float harvestfall_getDustFactor(Camera camera, ClientLevel level, float partialTick, boolean isSnowing, boolean isThundering) {
        if (isSnowing || isThundering) {
            return 0.0F;
        }

        float dayTime = level.getTimeOfDay(partialTick);
        float noonFactor = 1.0F - Math.abs(dayTime - 0.5F) * 2.0F;

        double cameraX = camera.getPosition().x;
        double cameraZ = camera.getPosition().z;

        float gameTime = (float) (level.getGameTime() + partialTick);
        float swirl = (Mth.sin(gameTime * 0.02F + (float) cameraX * 0.08F + (float) cameraZ * 0.08F) + 1.0F) * 0.5F;

        float baseDust = 0.025F + (1.0F - noonFactor) * 0.04F;
        float swirledDust = baseDust + swirl * 0.03F;

        return Mth.clamp(swirledDust, 0.0F, 0.12F);
    }

    @Unique
    private static float harvestfall_getClamped(float sunHeight, boolean isSnowing, boolean isThundering) {
        float baseStrength = 0.055F;
        float dawnDuskStrength = 0.14F;
        float nightStrength = 0.18F;
        float weatherStrength = 0.30F;

        float timeStrength;
        if (sunHeight > 0.65F) {
            timeStrength = baseStrength;
        } else if (sunHeight > 0.25F) {
            timeStrength = dawnDuskStrength;
        } else {
            timeStrength = nightStrength;
        }

        float fogStrength = timeStrength;
        if (isSnowing || isThundering) {
            fogStrength = weatherStrength;
        }

        return Mth.clamp(fogStrength, 0.01F, 0.55F);
    }
}