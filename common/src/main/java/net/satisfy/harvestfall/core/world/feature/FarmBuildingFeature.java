package net.satisfy.harvestfall.core.world.feature;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockIgnoreProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.satisfy.harvestfall.Harvestfall;
import net.satisfy.harvestfall.core.block.entity.WindmillBearingBlockEntity;
import net.satisfy.harvestfall.core.registry.ObjectRegistry;
import net.satisfy.harvestfall.core.world.biome.surface.HarvestfallRoadLayer;

import java.util.Optional;

public class FarmBuildingFeature extends Feature<NoneFeatureConfiguration> {
    private static final ResourceLocation WINDMILL = Harvestfall.identifier("windmill");
    private static final BlockPos WINDMILL_PIVOT = new BlockPos(8, 0, 7);
    private static final ResourceLocation WATER_TOWER = Harvestfall.identifier("water_tower");
    private static final BlockPos WATER_TOWER_PIVOT = new BlockPos(1, 0, 1);
    private static final ResourceLocation HARVEST_BELL = Harvestfall.identifier("harvest_bell");
    private static final BlockPos HARVEST_BELL_PIVOT = new BlockPos(0, 0, 1);
    private static final int MAX_FOOTING = 8;

    public FarmBuildingFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        int chunkX = context.origin().getX() & ~15;
        int chunkZ = context.origin().getZ() & ~15;
        boolean placed = false;
        for (HarvestfallRoadLayer.FarmMarker marker : HarvestfallRoadLayer.farmMarkers(chunkX, chunkZ)) {
            if (marker.type() == HarvestfallRoadLayer.BranchType.WINDMILL) {
                placed |= placeWindmill(level, marker, chunkX, chunkZ);
            }
        }
        for (HarvestfallRoadLayer.WaterTower tower : HarvestfallRoadLayer.waterTowers(chunkX, chunkZ)) {
            placed |= placeWaterTower(level, tower, chunkX, chunkZ);
        }
        for (HarvestfallRoadLayer.TownBell bell : HarvestfallRoadLayer.townBells(chunkX, chunkZ)) {
            placed |= placeHarvestBell(level, bell, chunkX, chunkZ);
        }
        return placed;
    }

    private static boolean placeHarvestBell(WorldGenLevel level, HarvestfallRoadLayer.TownBell bell, int chunkX, int chunkZ) {
        Optional<StructureTemplate> template = level.getLevel().getServer().getStructureManager().get(HARVEST_BELL);
        if (template.isEmpty()) {
            return false;
        }
        int ground = clearMarker(level, bell.x(), bell.z());
        RandomSource random = RandomSource.create(bell.seed() ^ 0x4F1BBCDCBFA53E0AL);
        StructurePlaceSettings settings = new StructurePlaceSettings()
                .setRotation(bell.alongX() ? Rotation.CLOCKWISE_90 : Rotation.NONE)
                .setRotationPivot(HARVEST_BELL_PIVOT)
                .setBoundingBox(new BoundingBox(chunkX - 16, level.getMinBuildHeight(), chunkZ - 16, chunkX + 31, level.getMaxBuildHeight(), chunkZ + 31))
                .addProcessor(BlockIgnoreProcessor.STRUCTURE_AND_AIR);
        BlockPos origin = new BlockPos(bell.x() - HARVEST_BELL_PIVOT.getX(), ground, bell.z() - HARVEST_BELL_PIVOT.getZ());
        if (!template.get().placeInWorld(level, origin, origin, settings, random, Block.UPDATE_CLIENTS)) {
            return false;
        }
        for (StructureTemplate.StructureBlockInfo info : template.get().filterBlocks(origin, settings, ObjectRegistry.MESQUITE_PILLAR.get())) {
            if (info.pos().getY() == origin.getY()) {
                extendLeg(level, info.pos().below(), info.state());
            }
        }
        return true;
    }

    private static boolean placeWaterTower(WorldGenLevel level, HarvestfallRoadLayer.WaterTower tower, int chunkX, int chunkZ) {
        Optional<StructureTemplate> template = level.getLevel().getServer().getStructureManager().get(WATER_TOWER);
        if (template.isEmpty()) {
            return false;
        }
        int ground = clearMarker(level, tower.x(), tower.z());
        RandomSource random = RandomSource.create(tower.seed() ^ 0x2D9E4B7A13C58F06L);
        StructurePlaceSettings settings = new StructurePlaceSettings()
                .setRotation(Rotation.getRandom(random))
                .setRotationPivot(WATER_TOWER_PIVOT)
                .setBoundingBox(new BoundingBox(chunkX - 16, level.getMinBuildHeight(), chunkZ - 16, chunkX + 31, level.getMaxBuildHeight(), chunkZ + 31))
                .addProcessor(BlockIgnoreProcessor.STRUCTURE_AND_AIR);
        BlockPos origin = new BlockPos(tower.x() - WATER_TOWER_PIVOT.getX(), ground, tower.z() - WATER_TOWER_PIVOT.getZ());
        if (!template.get().placeInWorld(level, origin, origin, settings, random, Block.UPDATE_CLIENTS)) {
            return false;
        }
        for (StructureTemplate.StructureBlockInfo info : template.get().filterBlocks(origin, settings, ObjectRegistry.MESQUITE_PILLAR.get())) {
            if (info.pos().getY() == origin.getY()) {
                extendLeg(level, info.pos().below(), info.state());
            }
        }
        return true;
    }

    private static void extendLeg(WorldGenLevel level, BlockPos start, BlockState leg) {
        BlockPos.MutableBlockPos pos = start.mutable();
        for (int i = 0; i < MAX_FOOTING && level.getBlockState(pos).canBeReplaced(); i++) {
            level.setBlock(pos, leg, Block.UPDATE_CLIENTS);
            pos.move(0, -1, 0);
        }
    }

    private static boolean placeWindmill(WorldGenLevel level, HarvestfallRoadLayer.FarmMarker marker, int chunkX, int chunkZ) {
        Optional<StructureTemplate> template = level.getLevel().getServer().getStructureManager().get(WINDMILL);
        if (template.isEmpty()) {
            return false;
        }
        int ground = clearMarker(level, marker.x(), marker.z());
        Rotation rotation = facing(marker);
        StructurePlaceSettings settings = new StructurePlaceSettings()
                .setRotation(rotation)
                .setRotationPivot(WINDMILL_PIVOT)
                .setBoundingBox(new BoundingBox(chunkX - 16, level.getMinBuildHeight(), chunkZ - 16, chunkX + 31, level.getMaxBuildHeight(), chunkZ + 31))
                .addProcessor(BlockIgnoreProcessor.STRUCTURE_AND_AIR);
        BlockPos origin = new BlockPos(marker.x() - WINDMILL_PIVOT.getX(), ground, marker.z() - WINDMILL_PIVOT.getZ());
        RandomSource random = RandomSource.create(marker.seed() ^ 0x7C3A9F2E51B4D6A3L);
        if (!template.get().placeInWorld(level, origin, origin, settings, random, Block.UPDATE_CLIENTS)) {
            return false;
        }
        for (StructureTemplate.StructureBlockInfo info : template.get().filterBlocks(origin, settings, ObjectRegistry.WINDMILL_BEARING.get())) {
            if (level.getBlockEntity(info.pos()) instanceof WindmillBearingBlockEntity bearing) {
                bearing.rotateSails(rotation);
            }
        }
        for (StructureTemplate.StructureBlockInfo info : template.get().filterBlocks(origin, settings, ObjectRegistry.MESQUITE_STAIRS.get())) {
            if (info.pos().getY() == origin.getY()) {
                placeFooting(level, info.pos().below());
            }
        }
        return true;
    }

    private static void placeFooting(WorldGenLevel level, BlockPos start) {
        BlockState footing = ObjectRegistry.CALICHE_BRICKS.get().defaultBlockState();
        BlockPos.MutableBlockPos pos = start.mutable();
        level.setBlock(pos, footing, Block.UPDATE_CLIENTS);
        for (int i = 0; i < MAX_FOOTING; i++) {
            pos.move(0, -1, 0);
            if (!level.getBlockState(pos).canBeReplaced()) {
                return;
            }
            level.setBlock(pos, footing, Block.UPDATE_CLIENTS);
        }
    }

    private static int clearMarker(WorldGenLevel level, int x, int z) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(x, level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z) - 1, z);
        while (pos.getY() > level.getMinBuildHeight() && isClutter(level.getBlockState(pos))) {
            if (level.getBlockState(pos).is(BlockTags.WOOL)) {
                level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
            }
            pos.move(0, -1, 0);
        }
        return pos.getY() + 1;
    }

    private static boolean isClutter(BlockState state) {
        return state.is(BlockTags.WOOL) || state.is(BlockTags.LEAVES) || state.is(BlockTags.LOGS) || state.canBeReplaced();
    }

    private static Rotation facing(HarvestfallRoadLayer.FarmMarker marker) {
        int dx = marker.yardX() - marker.x();
        int dz = marker.yardZ() - marker.z();
        if (Math.abs(dz) >= Math.abs(dx)) {
            return dz >= 0 ? Rotation.NONE : Rotation.CLOCKWISE_180;
        }
        return dx >= 0 ? Rotation.COUNTERCLOCKWISE_90 : Rotation.CLOCKWISE_90;
    }
}
