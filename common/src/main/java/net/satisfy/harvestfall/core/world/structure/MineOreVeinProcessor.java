package net.satisfy.harvestfall.core.world.structure;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.satisfy.harvestfall.core.registry.FeatureTypeRegistry;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MineOreVeinProcessor extends StructureProcessor {
    public static final MapCodec<MineOreVeinProcessor> CODEC = Vein.CODEC.listOf().fieldOf("veins").xmap(MineOreVeinProcessor::new, p -> p.veins);

    private final List<Vein> veins;

    public MineOreVeinProcessor(List<Vein> veins) {
        this.veins = veins;
    }

    @Override
    public @NotNull List<StructureTemplate.StructureBlockInfo> finalizeProcessing(@NotNull ServerLevelAccessor level, @NotNull BlockPos offset, @NotNull BlockPos pos, @NotNull List<StructureTemplate.StructureBlockInfo> originalBlockInfos, @NotNull List<StructureTemplate.StructureBlockInfo> processedBlockInfos, @NotNull StructurePlaceSettings settings) {
        Map<BlockPos, StructureTemplate.StructureBlockInfo> infos = new HashMap<>();
        for (StructureTemplate.StructureBlockInfo info : processedBlockInfos) {
            infos.put(info.pos(), info);
        }
        Map<BlockPos, BlockState> ores = new HashMap<>();
        for (StructureTemplate.StructureBlockInfo info : processedBlockInfos) {
            if (ores.containsKey(info.pos())) {
                continue;
            }
            RandomSource random = settings.getRandom(info.pos());
            for (Vein vein : veins) {
                if (info.state().is(vein.target()) && exposed(info.pos(), infos) && random.nextFloat() < vein.chance()) {
                    grow(info.pos(), vein, infos, ores, random);
                    break;
                }
            }
        }
        if (ores.isEmpty()) {
            return processedBlockInfos;
        }
        List<StructureTemplate.StructureBlockInfo> result = new ArrayList<>(processedBlockInfos.size());
        for (StructureTemplate.StructureBlockInfo info : processedBlockInfos) {
            BlockState ore = ores.get(info.pos());
            result.add(ore != null ? new StructureTemplate.StructureBlockInfo(info.pos(), ore, null) : info);
        }
        return result;
    }

    private static boolean exposed(BlockPos at, Map<BlockPos, StructureTemplate.StructureBlockInfo> infos) {
        for (Direction direction : Direction.values()) {
            StructureTemplate.StructureBlockInfo side = infos.get(at.relative(direction));
            if (side != null && side.state().isAir()) {
                return true;
            }
        }
        return false;
    }

    private static void grow(BlockPos start, Vein vein, Map<BlockPos, StructureTemplate.StructureBlockInfo> infos, Map<BlockPos, BlockState> ores, RandomSource random) {
        int size = vein.size().sample(random);
        BlockPos current = start;
        ores.put(current, vein.ore());
        for (int i = 1; i < size; i++) {
            BlockPos next = current.relative(Direction.getRandom(random));
            StructureTemplate.StructureBlockInfo info = infos.get(next);
            if (info != null && info.state().is(vein.target()) && !ores.containsKey(next)) {
                ores.put(next, vein.ore());
                current = next;
            }
        }
    }

    @Override
    protected @NotNull StructureProcessorType<?> getType() {
        return FeatureTypeRegistry.MINE_ORE_VEIN.get();
    }

    public record Vein(Block target, BlockState ore, float chance, IntProvider size) {
        public static final Codec<Vein> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                BuiltInRegistries.BLOCK.byNameCodec().fieldOf("target").forGetter(Vein::target),
                BlockState.CODEC.fieldOf("ore").forGetter(Vein::ore),
                Codec.floatRange(0.0F, 1.0F).fieldOf("chance").forGetter(Vein::chance),
                IntProvider.codec(1, 16).fieldOf("size").forGetter(Vein::size)
        ).apply(instance, Vein::new));
    }
}
