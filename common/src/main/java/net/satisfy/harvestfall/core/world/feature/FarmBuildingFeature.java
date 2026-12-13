package net.satisfy.harvestfall.core.world.feature;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockIgnoreProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.storage.loot.LootTable;
import net.satisfy.harvestfall.Harvestfall;
import net.satisfy.harvestfall.core.block.CandlelitLanternBlock;
import net.satisfy.harvestfall.core.block.MailBoxBlock;
import net.satisfy.harvestfall.core.block.PillarBlock;
import net.satisfy.harvestfall.core.block.SupportBlock;
import net.satisfy.harvestfall.core.block.entity.WindmillBearingBlockEntity;
import net.satisfy.harvestfall.core.registry.ObjectRegistry;
import net.satisfy.harvestfall.core.world.biome.HarvestfallRegions;
import net.satisfy.harvestfall.core.world.biome.RegionSlots;
import net.satisfy.harvestfall.core.world.biome.surface.HarvestfallRoadLayer;
import net.satisfy.harvestfall.core.world.structure.MineFootprints;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class FarmBuildingFeature extends Feature<NoneFeatureConfiguration> {
    private static final ResourceLocation WINDMILL = Harvestfall.identifier("windmill");
    private static final BlockPos WINDMILL_PIVOT = new BlockPos(8, 0, 7);
    private static final Rotation WINDMILL_ROTATION = Rotation.CLOCKWISE_90;
    private static final Map<HarvestfallRoadLayer.BranchType, ResourceLocation> TOWN_BUILDINGS = Map.of(
            HarvestfallRoadLayer.BranchType.TOWNHOUSE, Harvestfall.identifier("town/townhouse"),
            HarvestfallRoadLayer.BranchType.ARMORER, Harvestfall.identifier("town/armorer"),
            HarvestfallRoadLayer.BranchType.MASON, Harvestfall.identifier("town/mason"),
            HarvestfallRoadLayer.BranchType.BLACKSMITH, Harvestfall.identifier("town/blacksmith"),
            HarvestfallRoadLayer.BranchType.BUTCHER, Harvestfall.identifier("town/butcher"),
            HarvestfallRoadLayer.BranchType.HOUSE_1, Harvestfall.identifier("town/house1"),
            HarvestfallRoadLayer.BranchType.HOUSE_2, Harvestfall.identifier("town/house2"),
            HarvestfallRoadLayer.BranchType.HOUSE_3, Harvestfall.identifier("town/house3"));
    private static final Map<HarvestfallRoadLayer.BranchType, List<ResourceLocation>> TOWN_CELLARS = Map.of(
            HarvestfallRoadLayer.BranchType.TOWNHOUSE, List.of(
                    Harvestfall.identifier("town/cellar/townhouse_library"),
                    Harvestfall.identifier("town/cellar/townhouse_pantry"),
                    Harvestfall.identifier("town/cellar/townhouse_vault"),
                    Harvestfall.identifier("town/cellar/townhouse_hideout"),
                    Harvestfall.identifier("town/cellar/townhouse_great_cellar")),
            HarvestfallRoadLayer.BranchType.ARMORER, List.of(
                    Harvestfall.identifier("town/cellar/armorer_bunker"),
                    Harvestfall.identifier("town/cellar/armorer_forge"),
                    Harvestfall.identifier("town/cellar/armorer_armory"),
                    Harvestfall.identifier("town/cellar/armorer_collapsed")));
    private static final List<ResourceLocation> FARMHOUSES = List.of(
            Harvestfall.identifier("farm/farmhouse_1"),
            Harvestfall.identifier("farm/farmhouse_2"),
            Harvestfall.identifier("farm/farmhouse_3"),
            Harvestfall.identifier("farm/farmhouse_4"),
            Harvestfall.identifier("farm/farmhouse_5"));
    private static final List<ResourceLocation> BARNS = List.of(
            Harvestfall.identifier("farm/barn_1"),
            Harvestfall.identifier("farm/barn_2"),
            Harvestfall.identifier("farm/barn_3"));
    private static final double BARN_CHANCE = 0.35D;
    private static final int BARN_GAP = 7;
    private static final int BARN_STAGGER_MIN = 0;
    private static final int BARN_STAGGER_MAX = 2;
    private static final int BARN_FIELD_MARGIN = 3;
    private static final double BARN_YARD_CHANCE = 0.3D;
    private static final ResourceLocation ROADSIDE_CHESTS = Harvestfall.identifier("roadside_chests");
    private static final ResourceKey<LootTable> ROADSIDE_LOOT = ResourceKey.create(Registries.LOOT_TABLE, Harvestfall.identifier("chests/house"));
    private static final double ROADSIDE_CHEST_CHANCE = 0.03D;
    private static final ResourceLocation WATCHTOWER = Harvestfall.identifier("watchtower");
    private static final double WATCHTOWER_CHANCE = 0.012D;
    private static final double WATCHTOWER_MIN_EDGE = 12.0D;
    private static final double WATCHTOWER_MAX_EDGE = 48.0D;
    private static final int WATCHTOWER_SPACING = 12;
    private static final List<HiddenCellar> HIDDEN_CELLARS = List.of(
            new HiddenCellar(List.of(Harvestfall.identifier("hidden_cellar/hidden_cellar_entrance_1")), HarvestfallRoadLayer.BranchType.TOWNHOUSE, 3, 5, true, 0x2545F4914F6CDD1DL),
            new HiddenCellar(List.of(Harvestfall.identifier("hidden_cellar/hidden_cellar_entrance_2")), HarvestfallRoadLayer.BranchType.ARMORER, 2, 3, false, 0x5851F42D4C957F2DL));
    private static final int HIDDEN_CELLAR_SPACING = 48;
    private static final double HIDDEN_CELLAR_MIN_EDGE = 16.0D;
    private static final double HIDDEN_CELLAR_TOWN_MARGIN = 24.0D;
    private static final double HIDDEN_CELLAR_CLEARANCE = 4.0D;
    private static final double HIDDEN_CELLAR_OPEN_CLEARANCE = 10.0D;
    private static final int HIDDEN_CELLAR_REACH = 4;
    private static final int BLEND_REACH = 2;
    private static final int BLEND_SPIKE = 3;
    private static final float BLEND_COARSE_CHANCE = 0.6F;
    private static final int TOWN_LAMP_HEIGHT = 4;
    private static final double TOWN_FENCE_GAP_CHANCE = 0.08D;
    private static final int MAX_FOOTING = 8;
    private static final int MINE_CLEARANCE = 2;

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
            } else if (marker.type() == HarvestfallRoadLayer.BranchType.HOUSE) {
                placed |= placeFarmhouse(level, marker, chunkX, chunkZ);
            }
        }
        for (int offsetX = -16; offsetX <= 16; offsetX += 16) {
            for (int offsetZ = -16; offsetZ <= 16; offsetZ += 16) {
                for (HarvestfallRoadLayer.FarmMarker marker : HarvestfallRoadLayer.farmMarkers(chunkX + offsetX, chunkZ + offsetZ)) {
                    if (marker.type() == HarvestfallRoadLayer.BranchType.HOUSE) {
                        placed |= placeBarn(level, marker, chunkX, chunkZ);
                    }
                }
            }
        }
        for (HarvestfallRoadLayer.FarmMarker marker : HarvestfallRoadLayer.townMarkers(chunkX, chunkZ)) {
            ResourceLocation building = TOWN_BUILDINGS.get(marker.type());
            if (building != null) {
                placed |= placeTownBuilding(level, marker, building, chunkX, chunkZ);
            }
        }
        for (HarvestfallRoadLayer.TownLamp lamp : HarvestfallRoadLayer.townLamps(chunkX, chunkZ)) {
            placed |= placeTownLamp(level, lamp);
        }
        placed |= paintTownGround(level, chunkX, chunkZ);
        List<BlockPos> fences = new ArrayList<>();
        for (HarvestfallRoadLayer.TownFence fence : HarvestfallRoadLayer.townFences(chunkX, chunkZ)) {
            BlockPos pos = placeTownFence(level, fence);
            if (pos != null) {
                fences.add(pos);
            }
        }
        for (BlockPos fence : fences) {
            level.setBlock(fence, Block.updateFromNeighbourShapes(level.getBlockState(fence), level, fence), Block.UPDATE_CLIENTS);
        }
        placed |= !fences.isEmpty();
        if (RoadWallFeature.unit(chunkX, chunkZ, 0x3C79AC492BA7B653L) < ROADSIDE_CHEST_CHANCE) {
            placed |= placeRoadsideChests(level, chunkX, chunkZ);
        }
        if (watchtowerChunk(chunkX, chunkZ)) {
            placed |= placeWatchtower(level, chunkX, chunkZ);
        }
        for (HiddenCellar hidden : HIDDEN_CELLARS) {
            for (BlockPos slot : RegionSlots.slots(chunkX + 8, chunkZ + 8, hidden.salt(), hidden.minCount(), hidden.maxCount(), HIDDEN_CELLAR_SPACING, (x, z) -> hiddenCellarSite(hidden, x, z))) {
                if (RegionSlots.inChunk(slot, chunkX, chunkZ)) {
                    placed |= placeHiddenCellar(level, hidden, slot, chunkX, chunkZ);
                }
            }
        }
        return placed;
    }

    private static boolean placeTownBuilding(WorldGenLevel level, HarvestfallRoadLayer.FarmMarker marker, ResourceLocation id, int chunkX, int chunkZ) {
        Optional<StructureTemplate> template = level.getLevel().getServer().getStructureManager().get(id);
        if (template.isEmpty()) {
            return false;
        }
        List<ResourceLocation> cellars = TOWN_CELLARS.get(marker.type());
        Optional<StructureTemplate> cellar = cellars == null ? Optional.empty() : farmTemplate(level, cellars, marker.seed() ^ 0x9E3779B97F4A7C15L);
        clearMarker(level, marker.x(), marker.z());
        return placeBuilding(level, template.get(), cellar, streetRotation(template.get(), marker), marker.x(), marker.z(), chunkX, chunkZ, RandomSource.create(marker.seed() ^ 0x51ED2701C3A4B6F9L), true);
    }

    private static boolean placeFarmhouse(WorldGenLevel level, HarvestfallRoadLayer.FarmMarker marker, int chunkX, int chunkZ) {
        Optional<StructureTemplate> template = barnYard(marker) ? farmTemplate(level, BARNS, marker.seed() ^ 0x3F84D5B5B5470917L) : farmTemplate(level, FARMHOUSES, marker.seed() ^ 0x3F84D5B5B5470917L);
        if (template.isEmpty()) {
            return false;
        }
        clearMarker(level, marker.x(), marker.z());
        return placeBuilding(level, template.get(), Optional.empty(), streetRotation(template.get(), marker), marker.x(), marker.z(), chunkX, chunkZ, RandomSource.create(marker.seed() ^ 0x6A09E667F3BCC909L), false);
    }

    private static boolean placeBarn(WorldGenLevel level, HarvestfallRoadLayer.FarmMarker marker, int chunkX, int chunkZ) {
        RandomSource random = RandomSource.create(marker.seed() ^ 0x243F6A8885A308D3L);
        if (barnYard(marker) || random.nextDouble() >= BARN_CHANCE) {
            return false;
        }
        Optional<StructureTemplate> house = farmTemplate(level, FARMHOUSES, marker.seed() ^ 0x3F84D5B5B5470917L);
        Optional<StructureTemplate> barn = farmTemplate(level, BARNS, random.nextLong());
        if (house.isEmpty() || barn.isEmpty()) {
            return false;
        }
        Direction street = Direction.getNearest(marker.yardX() - marker.x(), 0, marker.yardZ() - marker.z());
        if (street.getAxis() == Direction.Axis.Y) {
            return false;
        }
        Rotation barnRotation = streetRotation(barn.get(), marker);
        Vec3i houseSize = house.get().getSize(streetRotation(house.get(), marker));
        Vec3i barnSize = barn.get().getSize(barnRotation);
        Direction first = random.nextBoolean() ? street.getClockWise() : street.getCounterClockWise();
        int stagger = BARN_STAGGER_MIN + random.nextInt(BARN_STAGGER_MAX - BARN_STAGGER_MIN + 1);
        BlockPos center = null;
        for (Direction side : List.of(first, first.getOpposite())) {
            boolean alongX = side.getAxis() == Direction.Axis.X;
            int distance = ((alongX ? houseSize.getX() : houseSize.getZ()) + (alongX ? barnSize.getX() : barnSize.getZ())) / 2 + BARN_GAP;
            BlockPos candidate = new BlockPos(marker.x(), 0, marker.z()).relative(side, distance).relative(street.getOpposite(), stagger);
            if (!touchesField(candidate, barnSize)) {
                center = candidate;
                break;
            }
        }
        if (center == null || (center.getX() & ~15) != chunkX || (center.getZ() & ~15) != chunkZ) {
            return false;
        }
        return placeBuilding(level, barn.get(), Optional.empty(), barnRotation, center.getX(), center.getZ(), chunkX, chunkZ, RandomSource.create(marker.seed() ^ 0x13198A2E03707344L), false);
    }

    private static boolean barnYard(HarvestfallRoadLayer.FarmMarker marker) {
        return RoadWallFeature.unit(marker.x(), marker.z(), marker.seed() ^ 0x0B4611A6C3D2E5F7L) < BARN_YARD_CHANCE;
    }

    private static boolean touchesField(BlockPos center, Vec3i size) {
        int halfX = size.getX() / 2 + BARN_FIELD_MARGIN;
        int halfZ = size.getZ() / 2 + BARN_FIELD_MARGIN;
        for (int x = center.getX() - halfX; x <= center.getX() + halfX; x += 2) {
            for (int z = center.getZ() - halfZ; z <= center.getZ() + halfZ; z += 2) {
                if (HarvestfallRoadLayer.sample(x, z).ground().isField()) {
                    return true;
                }
            }
        }
        return false;
    }

    private static Optional<StructureTemplate> farmTemplate(WorldGenLevel level, List<ResourceLocation> pool, long seed) {
        return level.getLevel().getServer().getStructureManager().get(pool.get(Math.floorMod(seed, pool.size())));
    }

    private static boolean placeBuilding(WorldGenLevel level, StructureTemplate template, Optional<StructureTemplate> cellar, Rotation rotation, int x, int z, int chunkX, int chunkZ, RandomSource random, boolean town) {
        BlockPos pivot = new BlockPos(template.getSize().getX() / 2, 0, template.getSize().getZ() / 2);
        int ground = averageGround(level, x, z, Math.max(pivot.getX(), pivot.getZ()));
        StructurePlaceSettings settings = new StructurePlaceSettings()
                .setRotation(rotation)
                .setRotationPivot(pivot)
                .setBoundingBox(new BoundingBox(chunkX - 16, level.getMinBuildHeight(), chunkZ - 16, chunkX + 31, level.getMaxBuildHeight(), chunkZ + 31))
                .addProcessor(BlockIgnoreProcessor.STRUCTURE_BLOCK);
        BlockPos origin = new BlockPos(x - pivot.getX(), ground - 1, z - pivot.getZ());
        BoundingBox footprint = template.getBoundingBox(settings, origin);
        if (cellar.isPresent()) {
            footprint.encapsulate(cellar.get().getBoundingBox(settings, origin.below(cellar.get().getSize().getY())));
        }
        if (overlapsMine(footprint)) {
            return false;
        }
        Map<BlockPos, BlockState> original = new HashMap<>();
        if (!town) {
            for (StructureTemplate.StructureBlockInfo info : template.filterBlocks(origin, settings, Blocks.GRASS_BLOCK)) {
                if (info.pos().getY() == origin.getY()) {
                    original.put(info.pos(), level.getBlockState(info.pos()));
                }
            }
        }
        if (!template.placeInWorld(level, origin, origin, settings, random, Block.UPDATE_CLIENTS)) {
            return false;
        }
        if (cellar.isPresent()) {
            BlockPos cellarOrigin = origin.below(cellar.get().getSize().getY());
            cellar.get().placeInWorld(level, cellarOrigin, cellarOrigin, settings, random, Block.UPDATE_CLIENTS);
        }
        int groundY = origin.getY();
        if (town) {
            for (Block soil : List.of(Blocks.DIRT, Blocks.COARSE_DIRT, Blocks.DIRT_PATH, ObjectRegistry.PARCHED_DIRT.get(), ObjectRegistry.COARSE_PARCHED_DIRT.get(), ObjectRegistry.PARCHED_DIRT_PATH.get())) {
                for (StructureTemplate.StructureBlockInfo info : template.filterBlocks(origin, settings, soil)) {
                    if (info.pos().getY() == groundY) {
                        level.setBlock(info.pos(), Blocks.GRASS_BLOCK.defaultBlockState(), Block.UPDATE_CLIENTS);
                    }
                }
            }
        }
        for (StructureTemplate.StructureBlockInfo info : template.filterBlocks(origin, settings, Blocks.GRASS_BLOCK)) {
            if (town) {
                continue;
            }
            int reach = wallDistance(level, info.pos(), groundY);
            if (reach <= 1 || reach == 2 && random.nextFloat() < BLEND_COARSE_CHANCE) {
                level.setBlock(info.pos(), ObjectRegistry.COARSE_PARCHED_DIRT.get().defaultBlockState(), Block.UPDATE_CLIENTS);
            } else if (original.containsKey(info.pos()) && isSoil(original.get(info.pos()))) {
                level.setBlock(info.pos(), original.get(info.pos()), Block.UPDATE_CLIENTS);
            }
        }
        blendSurroundings(level, template.getBoundingBox(settings, origin), groundY, chunkX, chunkZ, random);
        return true;
    }

    private static boolean overlapsMine(BoundingBox box) {
        return MineFootprints.overlaps(box.inflatedBy(MINE_CLEARANCE));
    }

    private static void fillHole(WorldGenLevel level, int x, int z, int groundY) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(x, groundY, z);
        if (!level.getBlockState(pos).isAir()) {
            return;
        }
        int bottom = groundY;
        while (bottom > groundY - MAX_FOOTING && level.getBlockState(pos.set(x, bottom - 1, z)).isAir()) {
            bottom--;
        }
        if (bottom == groundY - MAX_FOOTING) {
            return;
        }
        for (int y = bottom; y < groundY; y++) {
            level.setBlock(pos.set(x, y, z), ObjectRegistry.PARCHED_DIRT.get().defaultBlockState(), Block.UPDATE_CLIENTS);
        }
        level.setBlock(pos.set(x, groundY, z), Blocks.GRASS_BLOCK.defaultBlockState(), Block.UPDATE_CLIENTS);
    }

    private static int wallDistance(WorldGenLevel level, BlockPos pos, int groundY) {
        int nearest = 3;
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                int distance = Math.max(Math.abs(dx), Math.abs(dz));
                if (distance < nearest && !level.getBlockState(new BlockPos(pos.getX() + dx, groundY + 1, pos.getZ() + dz)).canBeReplaced()) {
                    nearest = distance;
                }
            }
        }
        return nearest;
    }

    private static void blendSurroundings(WorldGenLevel level, BoundingBox box, int groundY, int chunkX, int chunkZ, RandomSource random) {
        int reach = BLEND_REACH + BLEND_SPIKE;
        int minX = Math.max(box.minX() - reach, chunkX - 16);
        int maxX = Math.min(box.maxX() + reach, chunkX + 31);
        int minZ = Math.max(box.minZ() - reach, chunkZ - 16);
        int maxZ = Math.min(box.maxZ() + reach, chunkZ + 31);
        for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
                int distance = Math.max(Math.max(box.minX() - x, x - box.maxX()), Math.max(box.minZ() - z, z - box.maxZ()));
                if (distance <= 0) {
                    if (distance == 0) {
                        fillHole(level, x, z, groundY);
                    }
                    continue;
                }
                int spike = (int) (RoadWallFeature.unit(x, z, 0x4B1D9E3A7C25F861L) * (BLEND_SPIKE + 1));
                int columnReach = BLEND_REACH + spike;
                if (distance > columnReach) {
                    continue;
                }
                blendColumn(level, x, z, groundY, distance, columnReach, random);
            }
        }
    }

    private static void blendColumn(WorldGenLevel level, int x, int z, int groundY, int distance, int reach, RandomSource random) {
        int surface = level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, x, z) - 1;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(x, surface, z);
        BlockState top = level.getBlockState(pos);
        if (!isBlendable(top) || Math.abs(surface - groundY) > MAX_FOOTING) {
            return;
        }
        double fade = (double) distance / (reach + 1);
        int target = (int) Math.round(groundY + (surface - groundY) * fade * fade * (3.0D - 2.0D * fade));
        if (target == surface) {
            return;
        }
        BlockState cover = distance <= 1 && random.nextFloat() < BLEND_COARSE_CHANCE ? ObjectRegistry.COARSE_PARCHED_DIRT.get().defaultBlockState() : top;
        if (target > surface) {
            if (!level.getBlockState(pos.set(x, surface + 1, z)).canBeReplaced()) {
                return;
            }
            for (int y = surface; y < target; y++) {
                level.setBlock(pos.set(x, y, z), ObjectRegistry.PARCHED_DIRT.get().defaultBlockState(), Block.UPDATE_CLIENTS);
            }
            level.setBlock(pos.set(x, target, z), cover, Block.UPDATE_CLIENTS);
            clearPlant(level, pos.set(x, target + 1, z));
            return;
        }
        for (int y = surface + 1; y > target; y--) {
            BlockState current = level.getBlockState(pos.set(x, y, z));
            if (y > surface ? !current.canBeReplaced() : !isBlendable(current)) {
                return;
            }
        }
        clearPlant(level, pos.set(x, surface + 1, z));
        for (int y = surface; y > target; y--) {
            level.setBlock(pos.set(x, y, z), Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
        }
        level.setBlock(pos.set(x, target, z), cover, Block.UPDATE_CLIENTS);
    }

    private static void clearPlant(WorldGenLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (state.isAir() || !state.canBeReplaced() || !state.getFluidState().isEmpty()) {
            return;
        }
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
        if (state.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF) && state.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF) == DoubleBlockHalf.LOWER && level.getBlockState(pos.above()).is(state.getBlock())) {
            level.setBlock(pos.above(), Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    private static boolean isBlendable(BlockState state) {
        return state.is(Blocks.GRASS_BLOCK) || state.is(Blocks.DIRT) || state.is(Blocks.COARSE_DIRT) || state.is(ObjectRegistry.PARCHED_DIRT.get())
                || state.is(ObjectRegistry.COARSE_PARCHED_DIRT.get()) || state.is(ObjectRegistry.PARCHED_DIRT_PATH.get());
    }

    private static Rotation streetRotation(StructureTemplate template, HarvestfallRoadLayer.FarmMarker marker) {
        Direction street = Direction.getNearest(marker.yardX() - marker.x(), 0, marker.yardZ() - marker.z());
        Direction front = templateFront(template);
        if (street.getAxis() == Direction.Axis.Y || front == null) {
            return facing(marker);
        }
        for (Rotation rotation : Rotation.values()) {
            if (rotation.rotate(front) == street) {
                return rotation;
            }
        }
        return Rotation.NONE;
    }

    private static Direction templateFront(StructureTemplate template) {
        StructurePlaceSettings plain = new StructurePlaceSettings();
        for (StructureTemplate.StructureBlockInfo info : template.filterBlocks(BlockPos.ZERO, plain, ObjectRegistry.MAILBOX.get())) {
            if (info.state().getValue(MailBoxBlock.HALF) == Half.BOTTOM) {
                return info.state().getValue(MailBoxBlock.FACING);
            }
        }
        StructureTemplate.StructureBlockInfo entrance = null;
        for (Holder<Block> door : BuiltInRegistries.BLOCK.getTagOrEmpty(BlockTags.DOORS)) {
            for (StructureTemplate.StructureBlockInfo info : template.filterBlocks(BlockPos.ZERO, plain, door.value())) {
                if (info.pos().getY() > 0 && info.state().getValue(DoorBlock.HALF) == DoubleBlockHalf.LOWER && (entrance == null || info.pos().getY() < entrance.pos().getY())) {
                    entrance = info;
                }
            }
        }
        if (entrance == null) {
            return null;
        }
        Direction facing = entrance.state().getValue(DoorBlock.FACING);
        return edgeDistance(template.getSize(), entrance.pos(), facing) <= edgeDistance(template.getSize(), entrance.pos(), facing.getOpposite()) ? facing : facing.getOpposite();
    }

    private static int edgeDistance(Vec3i size, BlockPos pos, Direction direction) {
        return switch (direction) {
            case NORTH -> pos.getZ();
            case SOUTH -> size.getZ() - 1 - pos.getZ();
            case WEST -> pos.getX();
            case EAST -> size.getX() - 1 - pos.getX();
            default -> Integer.MAX_VALUE;
        };
    }

    private static boolean paintTownGround(WorldGenLevel level, int chunkX, int chunkZ) {
        boolean painted = false;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int x = chunkX; x < chunkX + 16; x++) {
            for (int z = chunkZ; z < chunkZ + 16; z++) {
                BlockState ground = townGroundState(HarvestfallRoadLayer.townGround(x, z));
                if (ground == null) {
                    continue;
                }
                int surface = level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, x, z) - 1;
                if (!isBlendable(level.getBlockState(pos.set(x, surface, z)))) {
                    continue;
                }
                BlockState above = level.getBlockState(pos.set(x, surface + 1, z));
                if (!above.isAir() && !above.canBeReplaced()) {
                    continue;
                }
                clearPlant(level, pos.set(x, surface + 1, z));
                level.setBlock(pos.set(x, surface, z), ground, Block.UPDATE_CLIENTS);
                painted = true;
            }
        }
        return painted;
    }

    private static BlockState townGroundState(HarvestfallRoadLayer.Ground ground) {
        return switch (ground) {
            case PATH -> ObjectRegistry.PARCHED_DIRT_PATH.get().defaultBlockState();
            case PATH_DIRT -> ObjectRegistry.PARCHED_DIRT.get().defaultBlockState();
            case PATH_COARSE -> ObjectRegistry.COARSE_PARCHED_DIRT.get().defaultBlockState();
            default -> null;
        };
    }

    private static boolean placeTownLamp(WorldGenLevel level, HarvestfallRoadLayer.TownLamp lamp) {
        BlockPos ground = new BlockPos(lamp.x(), level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, lamp.x(), lamp.z()), lamp.z());
        Direction road = Direction.getNearest(lamp.streetX() - lamp.x(), 0, lamp.streetZ() - lamp.z());
        if (road.getAxis() == Direction.Axis.Y) {
            return false;
        }
        BlockPos top = ground.above(TOWN_LAMP_HEIGHT - 1);
        BlockPos arm = top.relative(road);
        for (int step = 0; step < TOWN_LAMP_HEIGHT; step++) {
            if (!RoadWallFeature.canReplace(level, ground.above(step))) {
                return false;
            }
        }
        if (!RoadWallFeature.canReplace(level, arm) || !RoadWallFeature.canReplace(level, arm.below()) || !level.getFluidState(ground.below()).isEmpty()) {
            return false;
        }
        level.setBlock(ground, ObjectRegistry.DUSTCLAY_BRICK_WALL.get().defaultBlockState().setValue(WallBlock.UP, true), Block.UPDATE_CLIENTS);
        for (int step = 1; step < TOWN_LAMP_HEIGHT - 1; step++) {
            level.setBlock(ground.above(step), ObjectRegistry.MESQUITE_PILLAR.get().defaultBlockState(), Block.UPDATE_CLIENTS);
        }
        level.setBlock(top, ObjectRegistry.MESQUITE_PILLAR.get().defaultBlockState().setValue(PillarBlock.EXTENDED_TOP, true).setValue(PillarBlock.connection(road), true), Block.UPDATE_CLIENTS);
        level.setBlock(arm, ObjectRegistry.MESQUITE_SUPPORT.get().defaultBlockState().setValue(SupportBlock.FACING, road.getOpposite()).setValue(SupportBlock.CONNECTED, true).setValue(SupportBlock.CHAIN, true), Block.UPDATE_CLIENTS);
        level.setBlock(arm.below(), ObjectRegistry.CANDLELIT_LANTERN.get().defaultBlockState().setValue(LanternBlock.HANGING, true).setValue(CandlelitLanternBlock.LIT, true), Block.UPDATE_CLIENTS);
        return true;
    }

    private static BlockPos placeTownFence(WorldGenLevel level, HarvestfallRoadLayer.TownFence fence) {
        BlockPos pos = new BlockPos(fence.x(), level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, fence.x(), fence.z()), fence.z());
        if (RoadWallFeature.unit(fence.x(), fence.z(), fence.seed()) < TOWN_FENCE_GAP_CHANCE || !RoadWallFeature.canReplace(level, pos)
                || !level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP) || HarvestfallRoadLayer.townGround(fence.x(), fence.z()) != HarvestfallRoadLayer.Ground.NONE) {
            return null;
        }
        level.setBlock(pos, ObjectRegistry.MESQUITE_FENCE.get().defaultBlockState(), Block.UPDATE_CLIENTS);
        return pos;
    }

    private static boolean placeRoadsideChests(WorldGenLevel level, int chunkX, int chunkZ) {
        Optional<StructureTemplate> template = level.getLevel().getServer().getStructureManager().get(ROADSIDE_CHESTS);
        if (template.isEmpty()) {
            return false;
        }
        int start = (int) (RoadWallFeature.unit(chunkX, chunkZ, 0x5851F42D4C957F2DL) * 256);
        for (int index = 0; index < 256; index++) {
            int cell = (start + index * 37) & 255;
            int x = chunkX + (cell & 15);
            int z = chunkZ + (cell >> 4);
            BlockPos ground = new BlockPos(x, level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, x, z) - 1, z);
            if (!level.getBlockState(ground).is(Blocks.GRASS_BLOCK) || !RoadWallFeature.besideRoadEdge(level, ground)) {
                continue;
            }
            Direction road = coarseSide(level, ground);
            if (road == null) {
                continue;
            }
            BlockPos pivot = new BlockPos(template.get().getSize().getX() / 2, 0, template.get().getSize().getZ() - 1);
            StructurePlaceSettings settings = new StructurePlaceSettings()
                    .setRotation(towards(road))
                    .setRotationPivot(pivot)
                    .setBoundingBox(new BoundingBox(chunkX - 16, level.getMinBuildHeight(), chunkZ - 16, chunkX + 31, level.getMaxBuildHeight(), chunkZ + 31))
                    .addProcessor(BlockIgnoreProcessor.STRUCTURE_AND_AIR);
            BlockPos origin = ground.subtract(pivot);
            RandomSource random = RandomSource.create(HarvestfallRoadLayer.hash2D(x, z) ^ 0x2F1A7C9E4B3D6058L);
            if (!template.get().placeInWorld(level, origin, origin, settings, random, Block.UPDATE_CLIENTS)) {
                return false;
            }
            for (StructureTemplate.StructureBlockInfo info : template.get().filterBlocks(origin, settings, Blocks.CHEST)) {
                fillLoot(level, info.pos(), random);
            }
            for (StructureTemplate.StructureBlockInfo info : template.get().filterBlocks(origin, settings, Blocks.BARREL)) {
                fillLoot(level, info.pos(), random);
            }
            return true;
        }
        return false;
    }

    private static void fillLoot(WorldGenLevel level, BlockPos pos, RandomSource random) {
        if (level.getBlockEntity(pos) instanceof RandomizableContainerBlockEntity container) {
            container.setLootTable(ROADSIDE_LOOT, random.nextLong());
        }
    }

    private static double watchtowerRoll(int chunkX, int chunkZ) {
        return RoadWallFeature.unit(chunkX, chunkZ, 0x1C69B3F74AC4AE35L);
    }

    private static boolean watchtowerSite(int chunkX, int chunkZ) {
        if (watchtowerRoll(chunkX, chunkZ) >= WATCHTOWER_CHANCE) {
            return false;
        }
        double edge = HarvestfallRegions.edgeDistance(chunkX + 8, chunkZ + 8);
        return edge >= WATCHTOWER_MIN_EDGE && edge <= WATCHTOWER_MAX_EDGE && HarvestfallRoadLayer.clearance(chunkX + 8, chunkZ + 8) >= 6.0D;
    }

    private static boolean watchtowerChunk(int chunkX, int chunkZ) {
        if (!watchtowerSite(chunkX, chunkZ)) {
            return false;
        }
        double roll = watchtowerRoll(chunkX, chunkZ);
        for (int offsetX = -WATCHTOWER_SPACING; offsetX <= WATCHTOWER_SPACING; offsetX++) {
            for (int offsetZ = -WATCHTOWER_SPACING; offsetZ <= WATCHTOWER_SPACING; offsetZ++) {
                if (offsetX == 0 && offsetZ == 0 || offsetX * offsetX + offsetZ * offsetZ > WATCHTOWER_SPACING * WATCHTOWER_SPACING) {
                    continue;
                }
                int otherX = chunkX + (offsetX << 4);
                int otherZ = chunkZ + (offsetZ << 4);
                double otherRoll = watchtowerRoll(otherX, otherZ);
                if ((otherRoll < roll || otherRoll == roll && (otherX < chunkX || otherX == chunkX && otherZ < chunkZ)) && watchtowerSite(otherX, otherZ)) {
                    return false;
                }
            }
        }
        return true;
    }

    private static boolean placeWatchtower(WorldGenLevel level, int chunkX, int chunkZ) {
        Optional<StructureTemplate> template = level.getLevel().getServer().getStructureManager().get(WATCHTOWER);
        if (template.isEmpty()) {
            return false;
        }
        int x = chunkX + 8;
        int z = chunkZ + 8;
        BlockPos pivot = new BlockPos(template.get().getSize().getX() / 2, 0, template.get().getSize().getZ() / 2);
        int ground = averageGround(level, x, z, Math.max(pivot.getX(), pivot.getZ()));
        if (!level.getFluidState(new BlockPos(x, ground - 1, z)).isEmpty()) {
            return false;
        }
        RandomSource random = RandomSource.create(HarvestfallRoadLayer.hash2D(chunkX, chunkZ) ^ 0x6B43A9B5C1D2E3F4L);
        StructurePlaceSettings settings = new StructurePlaceSettings()
                .setRotation(Rotation.getRandom(random))
                .setRotationPivot(pivot)
                .setBoundingBox(new BoundingBox(chunkX - 16, level.getMinBuildHeight(), chunkZ - 16, chunkX + 31, level.getMaxBuildHeight(), chunkZ + 31))
                .addProcessor(BlockIgnoreProcessor.STRUCTURE_BLOCK);
        BlockPos origin = new BlockPos(x - pivot.getX(), ground - 1, z - pivot.getZ());
        if (overlapsMine(template.get().getBoundingBox(settings, origin))) {
            return false;
        }
        return template.get().placeInWorld(level, origin, origin, settings, random, Block.UPDATE_CLIENTS);
    }

    private static boolean hiddenCellarSite(HiddenCellar hidden, int x, int z) {
        if (HarvestfallRegions.edgeDistance(x, z) < HIDDEN_CELLAR_MIN_EDGE || HarvestfallRoadLayer.inTown(x, z, HIDDEN_CELLAR_TOWN_MARGIN)) {
            return false;
        }
        for (int offsetX = -HIDDEN_CELLAR_REACH; offsetX <= HIDDEN_CELLAR_REACH; offsetX += HIDDEN_CELLAR_REACH) {
            for (int offsetZ = -HIDDEN_CELLAR_REACH; offsetZ <= HIDDEN_CELLAR_REACH; offsetZ += HIDDEN_CELLAR_REACH) {
                HarvestfallRoadLayer.Ground ground = HarvestfallRoadLayer.sample(x + offsetX, z + offsetZ).ground();
                if (ground.isRoad() || !hidden.onFields() && ground.isField()) {
                    return false;
                }
            }
        }
        if (hidden.onFields() && HarvestfallRoadLayer.sample(x, z).ground().isField()) {
            return true;
        }
        return HarvestfallRoadLayer.clearance(x, z) >= (hidden.onFields() ? HIDDEN_CELLAR_CLEARANCE : HIDDEN_CELLAR_OPEN_CLEARANCE);
    }

    private static boolean placeHiddenCellar(WorldGenLevel level, HiddenCellar hidden, BlockPos slot, int chunkX, int chunkZ) {
        RandomSource random = RandomSource.create(HarvestfallRoadLayer.hash2D(slot.getX(), slot.getZ()) ^ hidden.salt());
        Optional<StructureTemplate> entrance = farmTemplate(level, hidden.entrances(), random.nextLong());
        Optional<StructureTemplate> cellar = farmTemplate(level, TOWN_CELLARS.get(hidden.house()), random.nextLong());
        if (entrance.isEmpty() || cellar.isEmpty()) {
            return false;
        }
        Optional<BlockPos> entranceDoor = door(entrance.get());
        Optional<BlockPos> entranceAnchor = entranceDoor.isPresent() ? entranceDoor : ladder(entrance.get(), true);
        Optional<BlockPos> cellarAnchor = entranceDoor.isPresent() ? door(cellar.get()) : ladder(cellar.get(), false);
        if (entranceAnchor.isEmpty() || cellarAnchor.isEmpty()) {
            return false;
        }
        int groundLayer = 0;
        for (StructureTemplate.StructureBlockInfo info : entrance.get().filterBlocks(BlockPos.ZERO, new StructurePlaceSettings(), Blocks.GRASS_BLOCK)) {
            groundLayer = Math.max(groundLayer, info.pos().getY());
        }
        BlockPos pivot = new BlockPos(entrance.get().getSize().getX() / 2, 0, entrance.get().getSize().getZ() / 2);
        int ground = averageGround(level, slot.getX(), slot.getZ(), Math.max(pivot.getX(), pivot.getZ()));
        if (!level.getFluidState(new BlockPos(slot.getX(), ground - 1, slot.getZ())).isEmpty()) {
            return false;
        }
        Rotation rotation = Rotation.getRandom(random);
        BoundingBox bounds = new BoundingBox(chunkX - 16, level.getMinBuildHeight(), chunkZ - 16, chunkX + 31, level.getMaxBuildHeight(), chunkZ + 31);
        StructurePlaceSettings settings = new StructurePlaceSettings()
                .setRotation(rotation)
                .setRotationPivot(pivot)
                .setBoundingBox(bounds)
                .addProcessor(BlockIgnoreProcessor.STRUCTURE_BLOCK);
        BlockPos origin = new BlockPos(slot.getX() - pivot.getX(), ground - 1 - groundLayer, slot.getZ() - pivot.getZ());
        BlockPos anchor = origin.offset(StructureTemplate.calculateRelativePosition(settings, entranceAnchor.get()));
        BlockPos cellarPivot = new BlockPos(cellarAnchor.get().getX(), 0, cellarAnchor.get().getZ());
        int cellarAnchorY = entranceDoor.isPresent() ? anchor.getY() : origin.getY() + groundLayer - 1;
        BlockPos cellarOrigin = new BlockPos(anchor.getX() - cellarPivot.getX(), cellarAnchorY - cellarAnchor.get().getY(), anchor.getZ() - cellarPivot.getZ());
        StructurePlaceSettings cellarSettings = new StructurePlaceSettings()
                .setRotation(rotation)
                .setRotationPivot(cellarPivot)
                .setBoundingBox(bounds)
                .addProcessor(BlockIgnoreProcessor.STRUCTURE_BLOCK);
        if (overlapsMine(entrance.get().getBoundingBox(settings, origin).encapsulate(cellar.get().getBoundingBox(cellarSettings, cellarOrigin)))) {
            return false;
        }
        Map<BlockPos, BlockState> soil = new HashMap<>();
        for (StructureTemplate.StructureBlockInfo info : entrance.get().filterBlocks(origin, settings, Blocks.GRASS_BLOCK)) {
            soil.put(info.pos(), level.getBlockState(info.pos()));
        }
        if (entranceDoor.isPresent()) {
            cellar.get().placeInWorld(level, cellarOrigin, cellarOrigin, cellarSettings, random, Block.UPDATE_CLIENTS);
        }
        if (!entrance.get().placeInWorld(level, origin, origin, settings, random, Block.UPDATE_CLIENTS)) {
            return false;
        }
        restoreSoil(level, soil);
        if (entranceDoor.isEmpty()) {
            cellar.get().placeInWorld(level, cellarOrigin, cellarOrigin, cellarSettings, random, Block.UPDATE_CLIENTS);
        }
        return true;
    }

    private static Optional<BlockPos> door(StructureTemplate template) {
        for (StructureTemplate.StructureBlockInfo info : template.filterBlocks(BlockPos.ZERO, new StructurePlaceSettings(), ObjectRegistry.LOCKED_RUST_BANDED_DOOR.get())) {
            if (info.state().getValue(DoorBlock.HALF) == DoubleBlockHalf.LOWER && info.state().getValue(DoorBlock.HINGE) == DoorHingeSide.LEFT) {
                return Optional.of(info.pos());
            }
        }
        return Optional.empty();
    }

    private static Optional<BlockPos> ladder(StructureTemplate template, boolean lowest) {
        BlockPos found = null;
        for (StructureTemplate.StructureBlockInfo info : template.filterBlocks(BlockPos.ZERO, new StructurePlaceSettings(), ObjectRegistry.RUSTY_LADDER.get())) {
            if (found == null || (lowest ? info.pos().getY() < found.getY() : info.pos().getY() > found.getY())) {
                found = info.pos();
            }
        }
        return Optional.ofNullable(found);
    }

    private static void restoreSoil(WorldGenLevel level, Map<BlockPos, BlockState> soil) {
        Map<Integer, Map<BlockState, Integer>> counts = new HashMap<>();
        for (Map.Entry<BlockPos, BlockState> entry : soil.entrySet()) {
            if (isSoil(entry.getValue())) {
                counts.computeIfAbsent(entry.getKey().getY(), y -> new HashMap<>()).merge(entry.getValue(), 1, Integer::sum);
            }
        }
        for (Map.Entry<BlockPos, BlockState> entry : soil.entrySet()) {
            BlockState state = entry.getValue();
            if (!isSoil(state)) {
                Map<BlockState, Integer> layer = counts.get(entry.getKey().getY());
                if (layer == null) {
                    continue;
                }
                state = layer.entrySet().stream().max(Map.Entry.comparingByValue()).orElseThrow().getKey();
            }
            level.setBlock(entry.getKey(), state, Block.UPDATE_CLIENTS);
        }
    }

    private static boolean isSoil(BlockState state) {
        return state.isSolid() && state.getFluidState().isEmpty() && !state.hasBlockEntity();
    }

    private record HiddenCellar(List<ResourceLocation> entrances, HarvestfallRoadLayer.BranchType house, int minCount, int maxCount, boolean onFields, long salt) {
    }

    private static Direction coarseSide(WorldGenLevel level, BlockPos ground) {
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            for (int offsetY = -1; offsetY <= 1; offsetY++) {
                if (level.getBlockState(ground.relative(direction).above(offsetY)).is(ObjectRegistry.COARSE_PARCHED_DIRT.get())) {
                    return direction;
                }
            }
        }
        return null;
    }

    private static Rotation towards(Direction direction) {
        return switch (direction) {
            case WEST -> Rotation.CLOCKWISE_90;
            case NORTH -> Rotation.CLOCKWISE_180;
            case EAST -> Rotation.COUNTERCLOCKWISE_90;
            default -> Rotation.NONE;
        };
    }

    private static int averageGround(WorldGenLevel level, int centerX, int centerZ, int reach) {
        List<Integer> heights = new ArrayList<>();
        for (int x = centerX - reach; x <= centerX + reach; x += 2) {
            for (int z = centerZ - reach; z <= centerZ + reach; z += 2) {
                heights.add(level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, x, z));
            }
        }
        heights.sort(null);
        return heights.get(heights.size() * 2 / 3);
    }

    private static boolean placeWindmill(WorldGenLevel level, HarvestfallRoadLayer.FarmMarker marker, int chunkX, int chunkZ) {
        Optional<StructureTemplate> template = level.getLevel().getServer().getStructureManager().get(WINDMILL);
        if (template.isEmpty()) {
            return false;
        }
        int ground = clearMarker(level, marker.x(), marker.z());
        Rotation rotation = WINDMILL_ROTATION;
        StructurePlaceSettings settings = new StructurePlaceSettings()
                .setRotation(rotation)
                .setRotationPivot(WINDMILL_PIVOT)
                .setBoundingBox(new BoundingBox(chunkX - 16, level.getMinBuildHeight(), chunkZ - 16, chunkX + 31, level.getMaxBuildHeight(), chunkZ + 31))
                .addProcessor(BlockIgnoreProcessor.STRUCTURE_AND_AIR);
        BlockPos origin = new BlockPos(marker.x() - WINDMILL_PIVOT.getX(), ground, marker.z() - WINDMILL_PIVOT.getZ());
        RandomSource random = RandomSource.create(marker.seed() ^ 0x7C3A9F2E51B4D6A3L);
        if (overlapsMine(template.get().getBoundingBox(settings, origin)) || !template.get().placeInWorld(level, origin, origin, settings, random, Block.UPDATE_CLIENTS)) {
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
