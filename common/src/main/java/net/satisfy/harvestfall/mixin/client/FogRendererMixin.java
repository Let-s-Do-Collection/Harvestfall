package net.satisfy.harvestfall.mixin.client;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.util.Mth;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.satisfy.harvestfall.client.weather.DustStormClient;
import net.satisfy.harvestfall.core.world.biome.HarvestfallBiomeKeys;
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
    private static final float HARVESTFALL_STORM_FOG_END = 14.0F;
    @Unique
    private static final float HARVESTFALL_STORM_RED = 0.66F;
    @Unique
    private static final float HARVESTFALL_STORM_GREEN = 0.5F;
    @Unique
    private static final float HARVESTFALL_STORM_BLUE = 0.32F;

    @Unique
    private static float harvestfall_cachedFogEnd = -1.0F;
    @Unique
    private static float harvestfall_biomeFogFactor = 0.0F;
    @Unique
    private static ClientLevel harvestfall_biomeLevel;
    @Unique
    private static long harvestfall_biomePos = Long.MIN_VALUE;
    @Unique
    private static boolean harvestfall_inHarvestfall;
    @Unique
    private static boolean harvestfall_inGrove;

    @Inject(method = "setupFog", at = @At("TAIL"))
    private static void harvestfall_applyFog(Camera camera, FogRenderer.FogMode fogMode, float viewDistance, boolean thickFog, float partialTick, CallbackInfo ci) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }

        BlockPos cameraPos = camera.getBlockPosition();
        harvestfall_updateBiome(level, cameraPos);
        boolean isHarvestfall = harvestfall_inHarvestfall;
        float storm = DustStormClient.fogStrength(partialTick);

        if (!isHarvestfall) {
            harvestfall_biomeFogFactor = Mth.lerp(0.05F, harvestfall_biomeFogFactor, 0.0F);
            if (harvestfall_biomeFogFactor < 0.01F && storm <= 0.001F) {
                harvestfall_cachedFogEnd = -1.0F;
                harvestfall_biomeFogFactor = 0.0F;
                return;
            }
        } else {
            harvestfall_biomeFogFactor = Mth.lerp(0.05F, harvestfall_biomeFogFactor, 1.0F);
        }

        float dayTime = level.getTimeOfDay(partialTick);
        float sunHeight = 1.0F - Math.abs(dayTime - 0.5F) * 2.0F;
        float timeOfDay = level.getDayTime() % 24000L;

        float minEnd;
        float maxEnd;
        if (timeOfDay >= 13000L && timeOfDay <= 23000L) {
            minEnd = 20.0F;
            maxEnd = viewDistance * 0.80F;
        } else if (timeOfDay >= 6000L) {
            minEnd = 22.0F;
            maxEnd = viewDistance * 0.90F;
        } else {
            minEnd = 24.0F;
            maxEnd = viewDistance * 0.96F;
        }

        float targetEnd = Mth.lerp(1.0F - harvestfall_getClamped(sunHeight), minEnd, maxEnd);
        if (harvestfall_inGrove) {
            targetEnd *= 0.82F;
        }
        targetEnd *= 1.0F - harvestfall_getHaze(camera, level, partialTick) * 0.03F;

        if (harvestfall_cachedFogEnd < 0.0F) {
            harvestfall_cachedFogEnd = targetEnd;
        } else {
            harvestfall_cachedFogEnd = Mth.lerp(0.08F, harvestfall_cachedFogEnd, targetEnd);
        }

        float blendedEnd = Mth.lerp(harvestfall_biomeFogFactor, viewDistance, harvestfall_cachedFogEnd);
        if (thickFog) {
            blendedEnd *= 0.92F;
        }
        float blendedStart = Mth.lerp(harvestfall_biomeFogFactor, 0.0F, Mth.clamp(viewDistance * 0.08F, 0.0F, blendedEnd - 1.0F));

        if (storm > 0.001F) {
            float stormEnd = Math.min(blendedEnd, HARVESTFALL_STORM_FOG_END);
            blendedEnd = Mth.lerp(storm, blendedEnd, stormEnd);
            blendedStart = Mth.lerp(storm, blendedStart, -4.0F);
        }

        RenderSystem.setShaderFogStart(blendedStart);
        RenderSystem.setShaderFogEnd(blendedEnd);
    }

    @Inject(method = "setupColor", at = @At("TAIL"))
    private static void harvestfall_applyFogColor(Camera camera, float partialTick, ClientLevel level, int renderDistanceChunks, float bossColorModifier, CallbackInfo ci) {
        float storm = DustStormClient.fogStrength(partialTick);
        harvestfall_updateBiome(level, camera.getBlockPosition());
        boolean isHarvestfall = harvestfall_inHarvestfall;
        float haze = isHarvestfall ? harvestfall_getHaze(camera, level, partialTick) * 0.40F : 0.0F;
        if (storm <= 0.001F && haze <= 0.001F) {
            return;
        }

        if (haze > 0.001F) {
            fogRed = Mth.lerp(haze, fogRed, 0.86F);
            fogGreen = Mth.lerp(haze, fogGreen, 0.78F);
            fogBlue = Mth.lerp(haze, fogBlue, 0.56F);
        }

        if (storm > 0.001F) {
            float light = Mth.clamp(Mth.cos(level.getTimeOfDay(partialTick) * Mth.TWO_PI) * 2.0F + 0.5F, 0.0F, 1.0F);
            float brightness = 0.12F + light * 0.88F;
            float strength = Math.min(1.0F, storm * 1.1F);
            fogRed = Mth.lerp(strength, fogRed, HARVESTFALL_STORM_RED * brightness);
            fogGreen = Mth.lerp(strength, fogGreen, HARVESTFALL_STORM_GREEN * brightness);
            fogBlue = Mth.lerp(strength, fogBlue, HARVESTFALL_STORM_BLUE * brightness);
        }

        RenderSystem.clearColor(fogRed, fogGreen, fogBlue, 0.0F);
        RenderSystem.setShaderFogColor(fogRed, fogGreen, fogBlue, 1.0F);
    }

    @Unique
    private static void harvestfall_updateBiome(ClientLevel level, BlockPos pos) {
        long packed = pos.asLong();
        if (level == harvestfall_biomeLevel && packed == harvestfall_biomePos) {
            return;
        }
        harvestfall_biomeLevel = level;
        harvestfall_biomePos = packed;
        Holder<Biome> biome = level.getBiome(pos);
        harvestfall_inHarvestfall = biome.is(HarvestfallBiomeKeys.IS_HARVESTFALL);
        harvestfall_inGrove = biome.is(Biomes.GROVE);
    }

    @Unique
    private static float harvestfall_getHaze(Camera camera, ClientLevel level, float partialTick) {
        if (level.isRaining()) {
            return 0.0F;
        }
        float dayTime = level.getTimeOfDay(partialTick);
        float noonFactor = 1.0F - Math.abs(dayTime - 0.5F) * 2.0F;
        double cameraX = camera.getPosition().x;
        double cameraZ = camera.getPosition().z;
        float gameTime = (float) (level.getGameTime() + partialTick);
        float swirl = (Mth.sin(gameTime * 0.02F + (float) cameraX * 0.08F + (float) cameraZ * 0.08F) + 1.0F) * 0.5F;
        float baseDust = 0.025F + (1.0F - noonFactor) * 0.04F;
        return Mth.clamp(baseDust + swirl * 0.03F, 0.0F, 0.12F);
    }

    @Unique
    private static float harvestfall_getClamped(float sunHeight) {
        if (sunHeight > 0.65F) {
            return 0.055F;
        }
        if (sunHeight > 0.25F) {
            return 0.14F;
        }
        return 0.18F;
    }
}
