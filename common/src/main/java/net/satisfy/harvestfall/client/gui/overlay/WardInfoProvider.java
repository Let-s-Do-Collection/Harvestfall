package net.satisfy.harvestfall.client.gui.overlay;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.satisfy.foundation.overlay.BlockInfoProvider;
import net.satisfy.foundation.overlay.InfoSection;
import net.satisfy.harvestfall.core.block.entity.WardBeaconBlockEntity;
import net.satisfy.harvestfall.core.registry.ObjectRegistry;
import net.satisfy.harvestfall.platform.PlatformHelper;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class WardInfoProvider implements BlockInfoProvider {
    @Override
    public List<InfoSection> describe(Level level, BlockPos pos, BlockState state, @Nullable BlockHitResult hit) {
        if (!PlatformHelper.showCellarInfo() || state.is(ObjectRegistry.TERMINAL.get()) || state.is(ObjectRegistry.WATER_TANK.get()) || state.is(ObjectRegistry.WATER_PUMP.get()) || !WardBeaconBlockEntity.sealedAt(level, pos)) {
            return List.of();
        }
        List<InfoSection> sections = new ArrayList<>();
        sections.add(InfoSection.title(Component.translatable("hud.harvestfall.ward.sealed").withStyle(ChatFormatting.RED)));
        sections.add(InfoSection.title(Component.translatable("hud.harvestfall.ward.solve").withStyle(ChatFormatting.GOLD)));
        return sections;
    }
}
