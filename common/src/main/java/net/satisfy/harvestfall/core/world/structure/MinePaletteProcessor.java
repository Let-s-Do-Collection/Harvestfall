package net.satisfy.harvestfall.core.world.structure;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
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

public class MinePaletteProcessor extends StructureProcessor {
    public static final MapCodec<MinePaletteProcessor> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            RegistryCodecs.homogeneousList(Registries.BLOCK).fieldOf("replace").forGetter(p -> p.replace),
            BlockStateProvider.CODEC.fieldOf("wall").forGetter(p -> p.wall),
            BlockStateProvider.CODEC.fieldOf("floor").forGetter(p -> p.floor),
            RegistryCodecs.homogeneousList(Registries.BLOCK).optionalFieldOf("floor_replace", HolderSet.direct()).forGetter(p -> p.floorReplace)
    ).apply(instance, MinePaletteProcessor::new));

    private final HolderSet<Block> replace;
    private final BlockStateProvider wall;
    private final BlockStateProvider floor;
    private final HolderSet<Block> floorReplace;

    public MinePaletteProcessor(HolderSet<Block> replace, BlockStateProvider wall, BlockStateProvider floor, HolderSet<Block> floorReplace) {
        this.replace = replace;
        this.wall = wall;
        this.floor = floor;
        this.floorReplace = floorReplace;
    }

    @Override
    public @NotNull List<StructureTemplate.StructureBlockInfo> finalizeProcessing(@NotNull ServerLevelAccessor level, @NotNull BlockPos offset, @NotNull BlockPos pos, @NotNull List<StructureTemplate.StructureBlockInfo> originalBlockInfos, @NotNull List<StructureTemplate.StructureBlockInfo> processedBlockInfos, @NotNull StructurePlaceSettings settings) {
        Map<BlockPos, BlockState> states = new HashMap<>();
        for (StructureTemplate.StructureBlockInfo info : processedBlockInfos) {
            states.put(info.pos(), info.state());
        }
        List<StructureTemplate.StructureBlockInfo> result = new ArrayList<>(processedBlockInfos.size());
        for (StructureTemplate.StructureBlockInfo info : processedBlockInfos) {
            boolean walls = info.state().is(replace);
            if (!walls && !info.state().is(floorReplace)) {
                result.add(info);
                continue;
            }
            BlockState above = states.get(info.pos().above());
            boolean isFloor = above != null && !above.isSolid();
            if (!walls && !isFloor) {
                result.add(info);
                continue;
            }
            RandomSource random = settings.getRandom(info.pos());
            BlockState state = (isFloor ? floor : wall).getState(random, info.pos());
            result.add(new StructureTemplate.StructureBlockInfo(info.pos(), state, null));
        }
        return result;
    }

    @Override
    protected @NotNull StructureProcessorType<?> getType() {
        return FeatureTypeRegistry.MINE_PALETTE.get();
    }
}
