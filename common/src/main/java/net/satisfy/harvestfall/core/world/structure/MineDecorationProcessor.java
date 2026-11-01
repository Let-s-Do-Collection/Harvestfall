package net.satisfy.harvestfall.core.world.structure;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.entity.vehicle.MinecartChest;
import net.minecraft.world.entity.vehicle.Minecart;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.storage.loot.LootTable;
import net.satisfy.harvestfall.core.registry.FeatureTypeRegistry;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class MineDecorationProcessor extends StructureProcessor {
    public static final MapCodec<MineDecorationProcessor> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.floatRange(0.0F, 1.0F).fieldOf("chance").forGetter(p -> p.chance),
            Entry.CODEC.listOf().fieldOf("entries").forGetter(p -> p.entries),
            Codec.floatRange(0.0F, 1.0F).optionalFieldOf("ceiling_chance", 0.0F).forGetter(p -> p.ceilingChance),
            Entry.CODEC.listOf().optionalFieldOf("ceiling_entries", List.of()).forGetter(p -> p.ceilingEntries),
            Codec.floatRange(0.0F, 1.0F).optionalFieldOf("minecart_chance", 0.0F).forGetter(p -> p.minecartChance),
            Codec.floatRange(0.0F, 1.0F).optionalFieldOf("chest_minecart_chance", 0.0F).forGetter(p -> p.chestMinecartChance),
            ResourceKey.codec(Registries.LOOT_TABLE).optionalFieldOf("minecart_loot_table").forGetter(p -> p.minecartLootTable)
    ).apply(instance, MineDecorationProcessor::new));

    private static final float SCATTER_CHANCE = 0.6F;

    private final float chance;
    private final List<Entry> entries;
    private final float ceilingChance;
    private final List<Entry> ceilingEntries;
    private final float minecartChance;
    private final float chestMinecartChance;
    private final Optional<ResourceKey<LootTable>> minecartLootTable;

    public MineDecorationProcessor(float chance, List<Entry> entries, float ceilingChance, List<Entry> ceilingEntries, float minecartChance, float chestMinecartChance, Optional<ResourceKey<LootTable>> minecartLootTable) {
        this.chance = chance;
        this.entries = entries;
        this.ceilingChance = ceilingChance;
        this.ceilingEntries = ceilingEntries;
        this.minecartChance = minecartChance;
        this.chestMinecartChance = chestMinecartChance;
        this.minecartLootTable = minecartLootTable;
    }

    @Override
    public @NotNull List<StructureTemplate.StructureBlockInfo> finalizeProcessing(@NotNull ServerLevelAccessor level, @NotNull BlockPos offset, @NotNull BlockPos pos, @NotNull List<StructureTemplate.StructureBlockInfo> originalBlockInfos, @NotNull List<StructureTemplate.StructureBlockInfo> processedBlockInfos, @NotNull StructurePlaceSettings settings) {
        Map<BlockPos, BlockState> states = new HashMap<>();
        for (StructureTemplate.StructureBlockInfo info : processedBlockInfos) {
            states.put(info.pos(), info.state());
        }
        Map<BlockPos, StructureTemplate.StructureBlockInfo> placed = new HashMap<>();
        for (StructureTemplate.StructureBlockInfo info : processedBlockInfos) {
            BlockPos at = info.pos();
            if (placed.containsKey(at) || !info.state().isAir()) {
                continue;
            }
            RandomSource random = settings.getRandom(at);
            if (isFloorSpot(at, states)) {
                Entry entry = pick(entries, chance, random);
                if (entry != null) {
                    placed.put(at, place(at, entry.state(), entry, random));
                    BlockPos up = at.above();
                    BlockState aboveUp = states.get(up.above());
                    if (entry.stackChance() > 0.0F && aboveUp != null && aboveUp.isAir() && random.nextFloat() < entry.stackChance()) {
                        placed.put(up, place(up, entry.stackState().orElse(entry.state()), entry, random));
                    }
                    int extra = entry.cluster().sample(random);
                    if (extra > 0) {
                        grow(at, entry, extra, states, placed, random);
                    }
                    if (entry.scatter().isPresent()) {
                        for (Direction direction : Direction.Plane.HORIZONTAL) {
                            BlockPos side = at.relative(direction);
                            BlockState sideState = states.get(side);
                            if (sideState != null && sideState.isAir() && !placed.containsKey(side) && standsOn(states.get(side.below())) && random.nextFloat() < SCATTER_CHANCE) {
                                placed.put(side, new StructureTemplate.StructureBlockInfo(side, entry.scatter().get(), null));
                            }
                        }
                    }
                }
            } else if (isCeilingSpot(at, states)) {
                Entry entry = pick(ceilingEntries, ceilingChance, random);
                if (entry != null) {
                    placed.put(at, place(at, entry.state(), entry, random));
                }
            }
        }
        if (minecartChance > 0.0F && level instanceof WorldGenRegion region) {
            placeMinecarts(region, processedBlockInfos, settings);
        }
        if (placed.isEmpty()) {
            return processedBlockInfos;
        }
        List<StructureTemplate.StructureBlockInfo> result = new ArrayList<>(processedBlockInfos.size());
        for (StructureTemplate.StructureBlockInfo info : processedBlockInfos) {
            result.add(placed.getOrDefault(info.pos(), info));
        }
        return result;
    }

    private void placeMinecarts(WorldGenRegion region, List<StructureTemplate.StructureBlockInfo> infos, StructurePlaceSettings settings) {
        for (StructureTemplate.StructureBlockInfo info : infos) {
            BlockPos at = info.pos();
            if (!(info.state().getBlock() instanceof BaseRailBlock) || !new ChunkPos(at).equals(region.getCenter())) {
                continue;
            }
            RandomSource random = settings.getRandom(at.above(64));
            if (random.nextFloat() >= minecartChance) {
                continue;
            }
            double x = at.getX() + 0.5D;
            double y = at.getY() + 0.0625D;
            double z = at.getZ() + 0.5D;
            AbstractMinecart cart;
            if (random.nextFloat() < chestMinecartChance) {
                MinecartChest chest = new MinecartChest(region.getLevel(), x, y, z);
                minecartLootTable.ifPresent(table -> chest.setLootTable(table, random.nextLong()));
                cart = chest;
            } else {
                cart = new Minecart(region.getLevel(), x, y, z);
            }
            cart.setYRot(random.nextBoolean() ? 0.0F : 90.0F);
            region.addFreshEntity(cart);
        }
    }

    private static void grow(BlockPos start, Entry entry, int extra, Map<BlockPos, BlockState> states, Map<BlockPos, StructureTemplate.StructureBlockInfo> placed, RandomSource random) {
        BlockState state = entry.clusterState().orElse(entry.state());
        List<BlockPos> frontier = new ArrayList<>(List.of(start));
        int added = 0;
        while (added < extra && !frontier.isEmpty()) {
            BlockPos from = frontier.get(random.nextInt(frontier.size()));
            BlockPos next = from.relative(Direction.Plane.HORIZONTAL.getRandomDirection(random));
            BlockState here = states.get(next);
            BlockState above = states.get(next.above());
            if (here == null || !here.isAir() || placed.containsKey(next) || !standsOn(states.get(next.below())) || above == null || !above.isAir()) {
                if (random.nextInt(4) == 0) {
                    frontier.remove(from);
                }
                continue;
            }
            placed.put(next, new StructureTemplate.StructureBlockInfo(next, state, null));
            frontier.add(next);
            added++;
            if (entry.stackChance() > 0.0F && random.nextFloat() < entry.stackChance() * 0.5F && !placed.containsKey(next.above())) {
                BlockState aboveUp = states.get(next.above(2));
                if (aboveUp != null && aboveUp.isAir()) {
                    placed.put(next.above(), new StructureTemplate.StructureBlockInfo(next.above(), entry.stackState().orElse(state), null));
                }
            }
        }
    }

    private static boolean isFloorSpot(BlockPos at, Map<BlockPos, BlockState> states) {
        BlockState below = states.get(at.below());
        BlockState above = states.get(at.above());
        return standsOn(below) && above != null && above.isAir() && touchesWall(at, states);
    }

    private static boolean standsOn(BlockState below) {
        if (below == null || !below.isSolid() || below.getBlock() instanceof StairBlock) {
            return false;
        }
        return !(below.getBlock() instanceof SlabBlock) || below.getValue(SlabBlock.TYPE) == SlabType.DOUBLE;
    }

    private static boolean isCeilingSpot(BlockPos at, Map<BlockPos, BlockState> states) {
        BlockState above = states.get(at.above());
        BlockState below = states.get(at.below());
        return above != null && above.isSolid() && below != null && below.isAir() && touchesWall(at, states);
    }

    private static boolean touchesWall(BlockPos at, Map<BlockPos, BlockState> states) {
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BlockState side = states.get(at.relative(direction));
            if (side != null && side.isSolid()) {
                return true;
            }
        }
        return false;
    }

    private static Entry pick(List<Entry> list, float chance, RandomSource random) {
        if (list.isEmpty() || random.nextFloat() >= chance) {
            return null;
        }
        int total = list.stream().mapToInt(Entry::weight).sum();
        int roll = random.nextInt(total);
        for (Entry entry : list) {
            roll -= entry.weight();
            if (roll < 0) {
                return entry;
            }
        }
        return null;
    }

    private static StructureTemplate.StructureBlockInfo place(BlockPos at, BlockState state, Entry entry, RandomSource random) {
        if (state.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) {
            state = state.setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.Plane.HORIZONTAL.getRandomDirection(random));
        }
        CompoundTag nbt = null;
        if (entry.lootTable().isPresent()) {
            nbt = new CompoundTag();
            nbt.putString("LootTable", entry.lootTable().get().location().toString());
            nbt.putLong("LootTableSeed", random.nextLong());
        }
        return new StructureTemplate.StructureBlockInfo(at, state, nbt);
    }

    @Override
    protected @NotNull StructureProcessorType<?> getType() {
        return FeatureTypeRegistry.MINE_DECORATION.get();
    }

    public record Entry(BlockState state, int weight, Optional<ResourceKey<LootTable>> lootTable, float stackChance, Optional<BlockState> stackState, Optional<BlockState> scatter, IntProvider cluster, Optional<BlockState> clusterState) {
        public static final Codec<Entry> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                BlockState.CODEC.fieldOf("state").forGetter(Entry::state),
                Codec.intRange(1, 1000).fieldOf("weight").forGetter(Entry::weight),
                ResourceKey.codec(Registries.LOOT_TABLE).optionalFieldOf("loot_table").forGetter(Entry::lootTable),
                Codec.floatRange(0.0F, 1.0F).optionalFieldOf("stack_chance", 0.0F).forGetter(Entry::stackChance),
                BlockState.CODEC.optionalFieldOf("stack_state").forGetter(Entry::stackState),
                BlockState.CODEC.optionalFieldOf("scatter").forGetter(Entry::scatter),
                IntProvider.codec(0, 16).optionalFieldOf("cluster", ConstantInt.of(0)).forGetter(Entry::cluster),
                BlockState.CODEC.optionalFieldOf("cluster_state").forGetter(Entry::clusterState)
        ).apply(instance, Entry::new));
    }
}
