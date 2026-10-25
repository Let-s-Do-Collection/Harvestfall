package net.satisfy.harvestfall.mixin.worldgen;

import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.biome.MultiNoiseBiomeSource;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.RandomState;
import net.satisfy.harvestfall.core.world.biome.HarvestfallRegionRouter;
import net.satisfy.harvestfall.core.world.biome.HarvestfallRegionSource;
import net.satisfy.harvestfall.core.world.biome.HarvestfallRegions;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ChunkMap.class)
public abstract class ChunkMapMixin {
    @Unique
    private static final int HARVESTFALL$SURFACE_Y = 64;

    @Unique
    private static final TagKey<Biome> HARVESTFALL$SAVANNAS = TagKey.create(Registries.BIOME, ResourceLocation.fromNamespaceAndPath("c", "is_savanna"));

    @Unique
    private static final TagKey<Biome> HARVESTFALL$PLAINS = TagKey.create(Registries.BIOME, ResourceLocation.fromNamespaceAndPath("c", "is_plains"));

    @Unique
    private static final TagKey<Biome> HARVESTFALL$MOUNTAINS = TagKey.create(Registries.BIOME, ResourceLocation.fromNamespaceAndPath("c", "is_mountain"));

    @Unique
    private static final TagKey<Biome> HARVESTFALL$WINDSWEPT = TagKey.create(Registries.BIOME, ResourceLocation.fromNamespaceAndPath("c", "is_windswept"));

    @Unique
    private static final TagKey<Biome> HARVESTFALL$SWAMPS = TagKey.create(Registries.BIOME, ResourceLocation.fromNamespaceAndPath("c", "is_swamp"));

    @Shadow
    @Final
    ServerLevel level;

    @Shadow
    @Final
    private RandomState randomState;

    @Shadow
    public abstract ChunkGenerator generator();

    // ChunkMap is the first place where we know for sure "this is the overworld" and have biome source + sampler together.
    // so this is the one place that decides it: flatten the noise router, mark the biome source and build the probe here.
    // the other mixins just check the marks instead of guessing on their own
    // the probe uses getNoiseBiome(TargetPoint) which our biome mixin does NOT touch, so we get the pure vanilla biome and no recursion
    @Inject(method = "<init>", at = @At("RETURN"))
    private void harvestfall$bindProbe(CallbackInfo ci) {
        if (level.dimension() != Level.OVERWORLD) {
            return;
        }
        if (generator() instanceof NoiseBasedChunkGenerator) {
            ((HarvestfallRegionRouter) (Object) randomState).harvestfall$flattenRegions();
        }
        BiomeSource source = generator().getBiomeSource();
        if (source instanceof HarvestfallRegionSource regionSource) {
            regionSource.harvestfall$markRegionSource();
        }
        Climate.Sampler sampler = randomState.sampler();
        int quartY = QuartPos.fromBlock(HARVESTFALL$SURFACE_Y);
        HarvestfallRegions.setProbe(new HarvestfallRegions.BiomeProbe() {
            @Override
            public boolean isSuitable(int blockX, int blockZ) {
                return harvestfall$isSuitable(sample(blockX, blockZ));
            }

            @Override
            public boolean isCoast(int blockX, int blockZ) {
                Holder<Biome> biome = sample(blockX, blockZ);
                return biome.is(BiomeTags.IS_OCEAN) || biome.is(BiomeTags.IS_DEEP_OCEAN) || biome.is(BiomeTags.IS_BEACH)
                        || biome.is(Biomes.SWAMP) || biome.is(Biomes.MANGROVE_SWAMP) || biome.is(HARVESTFALL$SWAMPS)
                        || biome.is(BiomeTags.IS_JUNGLE);
            }

            @Override
            public boolean isRiver(int blockX, int blockZ) {
                return sample(blockX, blockZ).is(BiomeTags.IS_RIVER);
            }

            private Holder<Biome> sample(int blockX, int blockZ) {
                int quartX = QuartPos.fromBlock(blockX);
                int quartZ = QuartPos.fromBlock(blockZ);
                return source instanceof MultiNoiseBiomeSource multiNoise
                        ? multiNoise.getNoiseBiome(sampler.sample(quartX, quartY, quartZ))
                        : source.getNoiseBiome(quartX, quartY, quartZ, sampler);
            }
        });
    }

    @Unique
    private static boolean harvestfall$isSuitable(Holder<Biome> biome) {
        boolean open = biome.is(Biomes.SAVANNA) || biome.is(Biomes.PLAINS) || biome.is(Biomes.SUNFLOWER_PLAINS)
                || biome.is(BiomeTags.IS_SAVANNA) || biome.is(HARVESTFALL$SAVANNAS) || biome.is(HARVESTFALL$PLAINS);
        return open
                && !biome.is(Biomes.SAVANNA_PLATEAU)
                && !biome.is(BiomeTags.IS_MOUNTAIN)
                && !biome.is(HARVESTFALL$MOUNTAINS)
                && !biome.is(HARVESTFALL$WINDSWEPT);
    }
}
