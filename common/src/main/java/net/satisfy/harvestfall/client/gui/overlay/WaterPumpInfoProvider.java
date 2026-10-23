package net.satisfy.harvestfall.client.gui.overlay;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.satisfy.foundation.overlay.BlockInfoProvider;
import net.satisfy.foundation.overlay.InfoSection;
import net.satisfy.harvestfall.core.block.entity.WaterPumpBlockEntity;
import net.satisfy.harvestfall.platform.PlatformHelper;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class WaterPumpInfoProvider implements BlockInfoProvider {
    @Override
    public List<InfoSection> describe(Level level, BlockPos pos, BlockState state, @Nullable BlockHitResult hit) {
        if (!PlatformHelper.showWaterPumpInfo() || !(level.getBlockEntity(pos) instanceof WaterPumpBlockEntity pump)) {
            return List.of();
        }
        List<InfoSection> sections = new ArrayList<>();
        if (pump.isCranking()) {
            sections.add(InfoSection.title(Component.translatable("hud.harvestfall.water_pump.pumping").withStyle(ChatFormatting.YELLOW)));
            return sections;
        }
        WaterPumpBlockEntity.Network network = WaterPumpBlockEntity.scan(level, pos, state);
        if (network.pipes().isEmpty()) {
            sections.add(InfoSection.title(Component.translatable("hud.harvestfall.water_pump.needs_pipes").withStyle(ChatFormatting.GOLD)));
            return sections;
        }
        if (network.inlets().isEmpty()) {
            sections.add(InfoSection.title(Component.translatable("hud.harvestfall.water_pump.needs_water").withStyle(ChatFormatting.GOLD)));
        }
        if (network.outlets().isEmpty()) {
            sections.add(InfoSection.title(Component.translatable("hud.harvestfall.water_pump.needs_outlet").withStyle(ChatFormatting.GOLD)));
        }
        if (!sections.isEmpty()) {
            return sections;
        }
        sections.add(InfoSection.title(Component.translatable("hud.harvestfall.water_pump.ready").withStyle(ChatFormatting.GREEN)));
        sections.add(InfoSection.title(Component.translatable("hud.harvestfall.water_pump.hint").withStyle(ChatFormatting.GRAY)));
        return sections;
    }
}
