package net.satisfy.harvestfall.core.world.feature;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.satisfy.harvestfall.core.block.PillarBlock;
import net.satisfy.harvestfall.core.block.SupportBlock;
import net.satisfy.harvestfall.core.registry.ObjectRegistry;
import net.satisfy.harvestfall.core.world.biome.surface.HarvestfallRoadLayer;
import org.jetbrains.annotations.Nullable;

public class StreetLampFeature extends Feature<StreetLampConfiguration> {
    public StreetLampFeature(Codec<StreetLampConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<StreetLampConfiguration> context) {
        WorldGenLevel level = context.level();
        StreetLampConfiguration config = context.config();
        int minX = context.origin().getX() & ~15;
        int minZ = context.origin().getZ() & ~15;
        boolean placed = false;
        for (int localX = 0; localX < 16; localX++) {
            for (int localZ = 0; localZ < 16; localZ++) {
                int x = minX + localX;
                int z = minZ + localZ;
                if (RoadWallFeature.unit(x, z, 0x1F83D9ABFB41BD6BL) < config.chance()) {
                    placed |= placeLamp(level, config, x, z);
                }
            }
        }
        return placed;
    }

    private static boolean placeLamp(WorldGenLevel level, StreetLampConfiguration config, int x, int z) {
        BlockPos ground = new BlockPos(x, level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, x, z) - 1, z);
        if (!level.getBlockState(ground).is(Blocks.GRASS_BLOCK) || !RoadWallFeature.besideRoadEdge(level, ground)) {
            return false;
        }
        Direction road = roadSide(level, ground);
        if (road == null) {
            return false;
        }
        RandomSource random = RandomSource.create(HarvestfallRoadLayer.hash2D(x, z) ^ 0x6A09E667F3BCC908L);
        int height = 2 + config.height().sample(random);
        BlockPos top = ground.above(height);
        BlockPos arm = top.relative(road);
        if (!RoadWallFeature.canReplace(level, arm) || !RoadWallFeature.canReplace(level, arm.below())) {
            return false;
        }
        for (int step = 1; step <= height; step++) {
            if (!RoadWallFeature.canReplace(level, ground.above(step))) {
                return false;
            }
        }
        BlockState lantern = config.lantern().getState(random, arm.below());
        if (lanternNearby(level, ground, lantern.getBlock(), config.spacing())) {
            return false;
        }

        level.setBlock(ground.above(), config.base().getState(random, ground.above()), Block.UPDATE_CLIENTS);
        for (int step = 2; step < height; step++) {
            level.setBlock(ground.above(step), config.pillar().getState(random, ground.above(step)), Block.UPDATE_CLIENTS);
        }
        level.setBlock(top, connect(config.top().getState(random, top), road), Block.UPDATE_CLIENTS);
        level.setBlock(arm, orient(config.arm().getState(random, arm), road), Block.UPDATE_CLIENTS);
        level.setBlock(arm.below(), lantern.hasProperty(LanternBlock.HANGING) ? lantern.setValue(LanternBlock.HANGING, true) : lantern, Block.UPDATE_CLIENTS);
        return true;
    }

    private static BlockState connect(BlockState state, Direction road) {
        return state.getBlock() instanceof PillarBlock ? state.setValue(PillarBlock.connection(road), true) : state;
    }

    private static BlockState orient(BlockState state, Direction road) {
        if (!(state.getBlock() instanceof SupportBlock)) {
            return state;
        }
        return state.setValue(SupportBlock.FACING, road.getOpposite()).setValue(SupportBlock.CONNECTED, true).setValue(SupportBlock.CHAIN, true);
    }

    private static boolean lanternNearby(WorldGenLevel level, BlockPos ground, Block lantern, int spacing) {
        int chunkX = ground.getX() & ~15;
        int chunkZ = ground.getZ() & ~15;
        BlockPos from = new BlockPos(Math.max(ground.getX() - spacing, chunkX - 16), ground.getY() - 4, Math.max(ground.getZ() - spacing, chunkZ - 16));
        BlockPos to = new BlockPos(Math.min(ground.getX() + spacing, chunkX + 31), ground.getY() + 12, Math.min(ground.getZ() + spacing, chunkZ + 31));
        for (BlockPos near : BlockPos.betweenClosed(from, to)) {
            if (level.getBlockState(near).is(lantern)) {
                return true;
            }
        }
        return false;
    }

    @Nullable
    private static Direction roadSide(WorldGenLevel level, BlockPos ground) {
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            for (int offsetY = -1; offsetY <= 1; offsetY++) {
                if (level.getBlockState(ground.relative(direction).above(offsetY)).is(ObjectRegistry.COARSE_PARCHED_DIRT.get())) {
                    return direction;
                }
            }
        }
        return null;
    }
}
