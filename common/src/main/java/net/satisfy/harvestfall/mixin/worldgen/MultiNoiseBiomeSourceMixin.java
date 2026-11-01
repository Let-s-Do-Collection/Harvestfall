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
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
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

    @Inject(method = "collectPossibleBiomes", at = @At("RETURN"), cancellable = true)
    private void harvestfall$addBiome(CallbackInfoReturnable<Stream<Holder<Biome>>> cir) {
        Holder<Biome> harvestfall = harvestfall$biome();
        if (harvestfall != null && harvestfall$isOverworld()) {
            Holder<Biome> river = harvestfall$river();
            Stream<Holder<Biome>> added = river != null ? Stream.of(harvestfall, river) : Stream.of(harvestfall);
            cir.setReturnValue(Stream.concat(cir.getReturnValue(), added).distinct());
        }
    }

    @WrapMethod(method = "getNoiseBiome(IIILnet/minecraft/world/level/biome/Climate$Sampler;)Lnet/minecraft/core/Holder;")
    private Holder<Biome> harvestfall$forceRegion(int x, int y, int z, Climate.Sampler sampler, Operation<Holder<Biome>> operation) {
        Holder<Biome> original = operation.call(x, y, z, sampler);
        Holder<Biome> harvestfall = harvestfall$biome();
        if (!harvestfall$regionSource || harvestfall == null || original.is(HarvestfallBiomeKeys.IS_HARVESTFALL)) {
            return original;
        }
        int blockX = QuartPos.toBlock(x);
        int blockZ = QuartPos.toBlock(z);
        if (harvestfall$keepsUnderground(original)) {
            return QuartPos.toBlock(y) >= HarvestfallTerrain.BASE_HEIGHT - HARVESTFALL$SURFACE_DEPTH && HarvestfallRegions.isInside(blockX, blockZ) ? harvestfall : original;
        }
        double edge = HarvestfallRegions.edgeDistance(blockX, blockZ);
        if (original.is(BiomeTags.IS_RIVER) && edge < HarvestfallRegions.RIVER_FADE) {
            Holder<Biome> river = harvestfall$river();
            return river != null && edge >= 0.0D ? river : original;
        }
        if (original.is(BiomeTags.IS_OCEAN) && edge < HarvestfallRegions.OCEAN_MARGIN) {
            return original;
        }
        return edge >= 0.0D ? harvestfall : original;
    }

    @Unique
    private Holder<Biome> harvestfall$biome() {
        Holder<Biome> fromPreset = parameters.right().map(holder -> holder.isBound() ? ((HarvestfallBiomeSource) (Object) holder.value()).harvestfall$biome() : null).orElse(null);
        return fromPreset != null ? fromPreset : HarvestfallRegions.biome();
    }

    @Unique
    private Holder<Biome> harvestfall$river() {
        Holder<Biome> fromPreset = parameters.right().map(holder -> holder.isBound() ? ((HarvestfallBiomeSource) (Object) holder.value()).harvestfall$river() : null).orElse(null);
        return fromPreset != null ? fromPreset : HarvestfallRegions.river();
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
