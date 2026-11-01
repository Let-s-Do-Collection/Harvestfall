package net.satisfy.harvestfall.client.gui.overlay;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.satisfy.foundation.overlay.BlockInfoProvider;
import net.satisfy.foundation.overlay.InfoSection;
import net.satisfy.harvestfall.core.block.LockedRustBandedDoorBlock;
import net.satisfy.harvestfall.core.util.CellarLock;
import net.satisfy.harvestfall.platform.PlatformHelper;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class CellarInfoProvider implements BlockInfoProvider {
    @Override
    public List<InfoSection> describe(Level level, BlockPos pos, BlockState state, @Nullable BlockHitResult hit) {
        if (!PlatformHelper.showCellarInfo() || !CellarLock.isLocked(state)) {
            return List.of();
        }
        List<InfoSection> sections = new ArrayList<>();
        if (state.getBlock() instanceof LockedRustBandedDoorBlock) {
            sections.add(InfoSection.title(Component.translatable("hud.harvestfall.cellar.needs_key").withStyle(ChatFormatting.GOLD)));
            sections.add(InfoSection.title(Component.translatable("hud.harvestfall.cellar.hint").withStyle(ChatFormatting.GRAY)));
            return sections;
        }
        sections.add(InfoSection.title(Component.translatable("hud.harvestfall.cellar.locked").withStyle(ChatFormatting.RED)));
        sections.add(InfoSection.title(Component.translatable("hud.harvestfall.cellar.unlock_door").withStyle(ChatFormatting.GOLD)));
        return sections;
    }
}
