package net.satisfy.harvestfall.mixin;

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
import net.satisfy.harvestfall.core.world.HarvestfallBiomeSource;
import org.spongepowered.asm.mixin.Final;
import net.satisfy.harvestfall.core.world.HarvestfallBiomeKeys;
import net.satisfy.harvestfall.core.world.HarvestfallRegions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.stream.Stream;

@Mixin(MultiNoiseBiomeSource.class)
public abstract class MultiNoiseBiomeSourceMixin {
    @Unique
    private static final TagKey<Biome> HARVESTFALL$CAVES = TagKey.create(Registries.BIOME, ResourceLocation.fromNamespaceAndPath("c", "is_cave"));

    @Unique
    private static final TagKey<Biome> HARVESTFALL$UNDERGROUND = TagKey.create(Registries.BIOME, ResourceLocation.fromNamespaceAndPath("c", "is_underground"));

    @Unique
    private Boolean harvestfall$overworld;

    @Shadow
    @Final
    private Either<Climate.ParameterList<Holder<Biome>>, Holder<MultiNoiseBiomeSourceParameterList>> parameters;

    @Shadow
    protected abstract Climate.ParameterList<Holder<Biome>> parameters();

    @Inject(method = "collectPossibleBiomes", at = @At("RETURN"), cancellable = true)
    private void harvestfall$addBiome(CallbackInfoReturnable<Stream<Holder<Biome>>> cir) {
        Holder<Biome> harvestfall = harvestfall$biome();
        if (harvestfall != null && harvestfall$isOverworld()) {
            cir.setReturnValue(Stream.concat(cir.getReturnValue(), Stream.of(harvestfall)).distinct());
        }
    }

    @Inject(method = "getNoiseBiome(IIILnet/minecraft/world/level/biome/Climate$Sampler;)Lnet/minecraft/core/Holder;", at = @At("RETURN"), cancellable = true)
    private void harvestfall$forceRegion(int x, int y, int z, Climate.Sampler sampler, CallbackInfoReturnable<Holder<Biome>> cir) {
        Holder<Biome> harvestfall = harvestfall$biome();
        if (harvestfall == null || !harvestfall$isOverworld()) {
            return;
        }
        Holder<Biome> original = cir.getReturnValue();
        if (original.is(HarvestfallBiomeKeys.HARVESTFALL) || harvestfall$keepsUnderground(original)) {
            return;
        }
        int blockX = QuartPos.toBlock(x);
        int blockZ = QuartPos.toBlock(z);
        if (original.is(BiomeTags.IS_OCEAN) && HarvestfallRegions.edgeDistance(blockX, blockZ) < HarvestfallRegions.TERRAIN_INNER) {
            return;
        }
        if (HarvestfallRegions.isInside(blockX, blockZ)) {
            cir.setReturnValue(harvestfall);
        }
    }

    @Unique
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
