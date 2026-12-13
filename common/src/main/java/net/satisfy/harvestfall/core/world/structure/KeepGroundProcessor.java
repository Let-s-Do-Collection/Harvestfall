package net.satisfy.harvestfall.core.world.structure;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.satisfy.harvestfall.core.registry.FeatureTypeRegistry;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class KeepGroundProcessor extends StructureProcessor {
    public static final KeepGroundProcessor INSTANCE = new KeepGroundProcessor();
    public static final MapCodec<KeepGroundProcessor> CODEC = MapCodec.unit(() -> INSTANCE);

    private KeepGroundProcessor() {
    }

    @Override
    public @Nullable StructureTemplate.StructureBlockInfo processBlock(@NotNull LevelReader level, @NotNull BlockPos offset, @NotNull BlockPos pivot, @NotNull StructureTemplate.StructureBlockInfo original, @Nullable StructureTemplate.StructureBlockInfo current, @NotNull StructurePlaceSettings settings) {
        if (current == null || !current.state().is(Blocks.GRASS_BLOCK)) {
            return current;
        }
        BlockState ground = level.getBlockState(current.pos());
        if (!ground.isSolid() || !ground.getFluidState().isEmpty() || ground.hasBlockEntity()) {
            return current;
        }
        return new StructureTemplate.StructureBlockInfo(current.pos(), ground, null);
    }

    @Override
    protected @NotNull StructureProcessorType<?> getType() {
        return FeatureTypeRegistry.KEEP_GROUND.get();
    }
}
