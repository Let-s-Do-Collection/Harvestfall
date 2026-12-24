package net.satisfy.harvestfall.client.gui.overlay;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.satisfy.foundation.overlay.BlockInfoProvider;
import net.satisfy.foundation.overlay.InfoSection;
import net.satisfy.harvestfall.core.block.ShutterBlock;
import net.satisfy.harvestfall.core.block.entity.WindVaneBlockEntity;
import net.satisfy.harvestfall.platform.PlatformHelper;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class ShutterInfoProvider implements BlockInfoProvider {
    @Override
    public List<InfoSection> describe(Level level, BlockPos pos, BlockState state, @Nullable BlockHitResult hit) {
        if (!PlatformHelper.showShutterInfo() || !(state.getBlock() instanceof ShutterBlock)) {
            return List.of();
        }
        List<InfoSection> sections = new ArrayList<>();
        boolean open = state.getValue(ShutterBlock.OPEN);
        if (state.getValue(ShutterBlock.LATCHED)) {
            sections.add(InfoSection.title(Component.translatable(open ? "hud.harvestfall.shutter.latched" : "hud.harvestfall.shutter.barred").withStyle(ChatFormatting.GOLD)));
            sections.add(hint(open ? "hud.harvestfall.shutter.hint_unlatch" : "hud.harvestfall.shutter.hint_unbar"));
            return sections;
        }
        if (open && PlatformHelper.isShutterSwingingEnabled() && level.canSeeSky(pos) && WindVaneBlockEntity.strength(level, 1.0F) >= 0.4F) {
            sections.add(InfoSection.title(Component.translatable("hud.harvestfall.shutter.swinging").withStyle(ChatFormatting.YELLOW)));
        }
        sections.add(hint(open ? "hud.harvestfall.shutter.hint_close" : "hud.harvestfall.shutter.hint_open"));
        sections.add(hint(open ? "hud.harvestfall.shutter.hint_latch" : "hud.harvestfall.shutter.hint_bar"));
        return sections;
    }

    private static InfoSection hint(String key) {
        return InfoSection.title(Component.translatable(key).withStyle(ChatFormatting.GRAY));
    }
}
