package net.satisfy.harvestfall.core.world.surface;

import com.terraformersmc.biolith.api.surface.BiolithSurfaceBuilder;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.chunk.BlockColumn;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.satisfy.harvestfall.core.registry.ObjectRegistry;

public class HarvestfallSurfaceBuilder extends BiolithSurfaceBuilder {
    @Override
    public void generate(BiomeManager biomeAccess, BlockColumn column, RandomSource rand, ChunkAccess chunk, Biome biome, int x, int z, int vHeight, int seaLevel) {
        vHeight = chunk.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, x & 15, z & 15);
        int coarseLayers = 2 + rand.nextInt(2);
        int topY = vHeight;
        int midStart = Math.max(0, topY - coarseLayers + 1);
        for (int y = 0; y <= topY; y++) {
            if (column.getBlock(y).is(Blocks.DEEPSLATE)) continue;
            if (y == topY) {
                column.setBlock(y, Blocks.GRASS_BLOCK.defaultBlockState());
            } else if (y >= midStart) {
                column.setBlock(y, Blocks.COARSE_DIRT.defaultBlockState());
            } else {
                int r = rand.nextInt(100);
                boolean exposed = column.getBlock(y + 1).isAir();
                if (r < 60) {
                    if (exposed && rand.nextInt(100) < 44) {
                        if (rand.nextBoolean()) {
                            column.setBlock(y, ObjectRegistry.MOSSY_COBBLED_SUNBAKED_STONE.get().defaultBlockState());
                        } else {
                            column.setBlock(y, ObjectRegistry.MOSSY_SUNBAKED_STONE.get().defaultBlockState());
                        }
                    } else {
                        column.setBlock(y, ObjectRegistry.SUNBAKED_STONE.get().defaultBlockState());

                    }
                } else if (r < 85) {
                    column.setBlock(y, ObjectRegistry.COBBLED_SUNBAKED_STONE.get().defaultBlockState());
                } else {
                    column.setBlock(y, Blocks.STONE.defaultBlockState());
                }
            }
        }
    }
}
