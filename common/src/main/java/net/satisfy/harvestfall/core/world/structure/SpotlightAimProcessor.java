package net.satisfy.harvestfall.core.world.structure;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.phys.Vec3;
import net.satisfy.harvestfall.core.block.SpotlightBlock;
import net.satisfy.harvestfall.core.block.entity.SpotlightBlockEntity;
import net.satisfy.harvestfall.core.registry.FeatureTypeRegistry;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class SpotlightAimProcessor extends StructureProcessor {
    public static final SpotlightAimProcessor INSTANCE = new SpotlightAimProcessor();
    public static final MapCodec<SpotlightAimProcessor> CODEC = MapCodec.unit(() -> INSTANCE);

    private SpotlightAimProcessor() {
    }

    @Override
    public @Nullable StructureTemplate.StructureBlockInfo processBlock(@NotNull LevelReader level, @NotNull BlockPos offset, @NotNull BlockPos pivot, @NotNull StructureTemplate.StructureBlockInfo original, @Nullable StructureTemplate.StructureBlockInfo current, @NotNull StructurePlaceSettings settings) {
        if (current == null || current.nbt() == null || !(current.state().getBlock() instanceof SpotlightBlock)) {
            return current;
        }
        CompoundTag nbt = current.nbt().copy();
        Vec3 aim = SpotlightBlockEntity.readAimOffset(nbt);
        SpotlightBlockEntity.clearAim(nbt);
        if (aim != null) {
            SpotlightBlockEntity.writeAimOffset(nbt, StructureTemplate.transform(aim, settings.getMirror(), settings.getRotation(), BlockPos.ZERO));
        }
        return new StructureTemplate.StructureBlockInfo(current.pos(), current.state(), nbt);
    }

    @Override
    protected @NotNull StructureProcessorType<?> getType() {
        return FeatureTypeRegistry.SPOTLIGHT_AIM.get();
    }
}
