package net.satisfy.harvestfall.core.world.biome;

import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

public final class HarvestfallRegionBiomes {
    private static final TagKey<Biome> CAVES = TagKey.create(Registries.BIOME, ResourceLocation.fromNamespaceAndPath("c", "is_cave"));
    private static final TagKey<Biome> UNDERGROUND = TagKey.create(Registries.BIOME, ResourceLocation.fromNamespaceAndPath("c", "is_underground"));
    private static final int SURFACE_DEPTH = 16;
    private static final ThreadLocal<Boolean> BYPASS = ThreadLocal.withInitial(() -> false);

    private HarvestfallRegionBiomes() {
    }

    public static Holder<Biome> apply(Holder<Biome> original, Holder<Biome> harvestfall, @Nullable Holder<Biome> river, int x, int y, int z) {
        int blockX = QuartPos.toBlock(x);
        int blockZ = QuartPos.toBlock(z);
        if (keepsUnderground(original)) {
            return QuartPos.toBlock(y) >= HarvestfallTerrain.BASE_HEIGHT - SURFACE_DEPTH && HarvestfallRegions.isInside(blockX, blockZ) ? harvestfall : original;
        }
        double edge = HarvestfallRegions.edgeDistance(blockX, blockZ);
        if (original.is(BiomeTags.IS_RIVER) && edge < HarvestfallRegions.RIVER_FADE) {
            return river != null && edge >= 0.0D ? river : original;
        }
        if (original.is(BiomeTags.IS_OCEAN) && edge < HarvestfallRegions.OCEAN_MARGIN) {
            return original;
        }
        return edge >= 0.0D ? harvestfall : original;
    }

    public static boolean isBypassed() {
        return BYPASS.get();
    }

    public static <T> T withoutRegions(Supplier<T> action) {
        boolean previous = BYPASS.get();
        BYPASS.set(true);
        try {
            return action.get();
        } finally {
            BYPASS.set(previous);
        }
    }

    private static boolean keepsUnderground(Holder<Biome> original) {
        return original.is(CAVES)
                || original.is(UNDERGROUND)
                || original.is(Biomes.LUSH_CAVES)
                || original.is(Biomes.DRIPSTONE_CAVES)
                || original.is(Biomes.DEEP_DARK);
    }
}