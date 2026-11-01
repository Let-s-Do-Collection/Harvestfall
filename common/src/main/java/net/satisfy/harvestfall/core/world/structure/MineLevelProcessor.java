package net.satisfy.harvestfall.core.world.structure;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorList;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.satisfy.harvestfall.core.registry.FeatureTypeRegistry;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class MineLevelProcessor extends StructureProcessor {
    public static final MapCodec<MineLevelProcessor> CODEC = ResourceKey.codec(Registries.PROCESSOR_LIST).fieldOf("list").xmap(MineLevelProcessor::new, p -> p.list);

    private final ResourceKey<StructureProcessorList> list;

    public MineLevelProcessor(ResourceKey<StructureProcessorList> list) {
        this.list = list;
    }

    private List<StructureProcessor> processors(LevelReader level) {
        return level.registryAccess().registry(Registries.PROCESSOR_LIST).map(registry -> registry.get(list)).map(StructureProcessorList::list).orElse(List.of());
    }

    @Override
    public @Nullable StructureTemplate.StructureBlockInfo processBlock(@NotNull LevelReader level, @NotNull BlockPos offset, @NotNull BlockPos pivot, @NotNull StructureTemplate.StructureBlockInfo original, @Nullable StructureTemplate.StructureBlockInfo current, @NotNull StructurePlaceSettings settings) {
        for (StructureProcessor processor : processors(level)) {
            if (current == null) {
                return null;
            }
            current = processor.processBlock(level, offset, pivot, original, current, settings);
        }
        return current;
    }

    @Override
    public @NotNull List<StructureTemplate.StructureBlockInfo> finalizeProcessing(@NotNull ServerLevelAccessor level, @NotNull BlockPos offset, @NotNull BlockPos pos, @NotNull List<StructureTemplate.StructureBlockInfo> originalBlockInfos, @NotNull List<StructureTemplate.StructureBlockInfo> processedBlockInfos, @NotNull StructurePlaceSettings settings) {
        List<StructureTemplate.StructureBlockInfo> result = processedBlockInfos;
        for (StructureProcessor processor : processors(level)) {
            result = processor.finalizeProcessing(level, offset, pos, originalBlockInfos, result, settings);
        }
        return result;
    }

    @Override
    protected @NotNull StructureProcessorType<?> getType() {
        return FeatureTypeRegistry.MINE_LEVEL.get();
    }
}
