package net.satisfy.harvestfall.mixin.worldgen;

import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.biome.MultiNoiseBiomeSource;
import net.minecraft.world.level.biome.MultiNoiseBiomeSourceParameterList;
import com.mojang.datafixers.util.Either;
import net.satisfy.harvestfall.core.world.biome.HarvestfallBiomeSource;
import org.spongepowered.asm.mixin.Final;
import net.satisfy.harvestfall.core.world.biome.HarvestfallBiomeKeys;
import net.satisfy.harvestfall.core.world.biome.HarvestfallRegionSource;
import net.satisfy.harvestfall.core.world.biome.HarvestfallRegions;
import net.satisfy.harvestfall.core.world.biome.HarvestfallTerrain;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.stream.Stream;

@Mixin(MultiNoiseBiomeSource.class)
public abstract class MultiNoiseBiomeSourceMixin implements HarvestfallRegionSource {
    @Unique
    private static final TagKey<Biome> HARVESTFALL$CAVES = TagKey.create(Registries.BIOME, ResourceLocation.fromNamespaceAndPath("c", "is_cave"));

    @Unique
    private static final TagKey<Biome> HARVESTFALL$UNDERGROUND = TagKey.create(Registries.BIOME, ResourceLocation.fromNamespaceAndPath("c", "is_underground"));

    @Unique
    private static final int HARVESTFALL$SURFACE_DEPTH = 16;

    @Unique
    private static final int HARVESTFALL$SKY_Y = 256;

    @Unique
    private static final int HARVESTFALL$BANK_STEPS = 6;

    @Unique
    private static final int HARVESTFALL$BANK_STEP = 2;

    @Unique
    private Boolean harvestfall$overworld;

    @Unique
    private volatile boolean harvestfall$regionSource;

    @Shadow
    @Final
    private Either<Climate.ParameterList<Holder<Biome>>, Holder<MultiNoiseBiomeSourceParameterList>> parameters;

    @Shadow
    protected abstract Climate.ParameterList<Holder<Biome>> parameters();

    @Override
    public void harvestfall$markRegionSource() {
        harvestfall$regionSource = true;
    }

    @Override
    public boolean harvestfall$isRegionSource() {
        return harvestfall$regionSource;
    }

    // this one still guesses "looks like an overworld" because it runs in ChunkMap's constructor (createState) before ChunkMapMixin can mark us.
    // adding the biome as "possible" somewhere it never generates is harmless, missing it would break features and /locate
    // without this minecraft does not know our biome can exist here, so no features, no mob spawns, no /locate
    @Inject(method = "collectPossibleBiomes", at = @At("RETURN"), cancellable = true)
    private void harvestfall$addBiome(CallbackInfoReturnable<Stream<Holder<Biome>>> cir) {
        Holder<Biome> harvestfall = harvestfall$biome();
        if (harvestfall != null && harvestfall$isOverworld()) {
            cir.setReturnValue(Stream.concat(cir.getReturnValue(), Stream.of(harvestfall)).distinct());
        }
    }

    // the actual biome stamping. this overload is what chunks and /locate use.
    // caves, rivers at the edge and oceans are special cased on purpose, see below
    @Inject(method = "getNoiseBiome(IIILnet/minecraft/world/level/biome/Climate$Sampler;)Lnet/minecraft/core/Holder;", at = @At("RETURN"), cancellable = true)
    private void harvestfall$forceRegion(int x, int y, int z, Climate.Sampler sampler, CallbackInfoReturnable<Holder<Biome>> cir) {
        Holder<Biome> harvestfall = harvestfall$biome();
        if (!harvestfall$regionSource || harvestfall == null) {
            return;
        }
        Holder<Biome> original = cir.getReturnValue();
        if (original.is(HarvestfallBiomeKeys.HARVESTFALL)) {
            return;
        }
        int blockX = QuartPos.toBlock(x);
        int blockZ = QuartPos.toBlock(z);
        // keep cave biomes underground, but near the surface swap them for the biome above so lush caves dont poke out of the flattened terrain
        if (harvestfall$keepsUnderground(original)) {
            if (QuartPos.toBlock(y) < HarvestfallTerrain.BASE_HEIGHT - HARVESTFALL$SURFACE_DEPTH || HarvestfallRegions.terrainInfluence(blockX, blockZ) <= 0.0D) {
                return;
            }
            if (HarvestfallRegions.isInside(blockX, blockZ)) {
                cir.setReturnValue(harvestfall);
                return;
            }
            Holder<Biome> surface = ((MultiNoiseBiomeSource) (Object) this).getNoiseBiome(sampler.sample(x, QuartPos.fromBlock(HARVESTFALL$SKY_Y), z));
            if (!harvestfall$keepsUnderground(surface)) {
                cir.setReturnValue(surface);
            }
            return;
        }
        // rivers get cut off by the flat terrain at the edge, so turn them into the nearest land biome (river bank)
        if (original.is(BiomeTags.IS_RIVER) && !HarvestfallRegions.isInside(blockX, blockZ) && HarvestfallRegions.terrainInfluence(blockX, blockZ) > 0.0D) {
            Holder<Biome> bank = harvestfall$bank(x, y, z, sampler);
            if (bank != null) {
                cir.setReturnValue(bank);
            }
            return;
        }
        if (original.is(BiomeTags.IS_OCEAN) && HarvestfallRegions.edgeDistance(blockX, blockZ) < HarvestfallRegions.TERRAIN_INNER) {
            return;
        }
        if (HarvestfallRegions.isInside(blockX, blockZ)) {
            cir.setReturnValue(harvestfall);
        }
    }

    @Unique
    private Holder<Biome> harvestfall$bank(int x, int y, int z, Climate.Sampler sampler) {
        for (int reach = 1; reach <= HARVESTFALL$BANK_STEPS; reach++) {
            int offset = reach * HARVESTFALL$BANK_STEP;
            for (int direction = 0; direction < 4; direction++) {
                int quartX = x + (direction == 0 ? offset : direction == 1 ? -offset : 0);
                int quartZ = z + (direction == 2 ? offset : direction == 3 ? -offset : 0);
                Holder<Biome> candidate = ((MultiNoiseBiomeSource) (Object) this).getNoiseBiome(sampler.sample(quartX, y, quartZ));
                if (!candidate.is(BiomeTags.IS_RIVER) && !candidate.is(BiomeTags.IS_OCEAN) && !harvestfall$keepsUnderground(candidate)) {
                    return candidate;
                }
            }
        }
        return null;
    }

    @Unique
    // BiomeSource has no registry access, so we try the holder from the parameter list first and fall back to the static one from server start
    private Holder<Biome> harvestfall$biome() {
        Holder<Biome> fromPreset = parameters.right().map(holder -> holder.isBound() ? ((HarvestfallBiomeSource) (Object) holder.value()).harvestfall$biome() : null).orElse(null);
        return fromPreset != null ? fromPreset : HarvestfallRegions.biome();
    }

    @Unique
    private boolean harvestfall$isOverworld() {
        if (harvestfall$overworld == null) {
            harvestfall$overworld = parameters().values().stream().anyMatch(entry -> entry.getSecond().is(Biomes.PLAINS) || entry.getSecond().is(BiomeTags.IS_OVERWORLD));
        }
        return harvestfall$overworld;
    }

    @Unique
    private static boolean harvestfall$keepsUnderground(Holder<Biome> original) {
        return original.is(HARVESTFALL$CAVES)
                || original.is(HARVESTFALL$UNDERGROUND)
                || original.is(Biomes.LUSH_CAVES)
                || original.is(Biomes.DRIPSTONE_CAVES)
                || original.is(Biomes.DEEP_DARK);
    }
}
