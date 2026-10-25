package net.satisfy.harvestfall.client.gui.overlay;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.satisfy.foundation.overlay.BlockInfoProvider;
import net.satisfy.foundation.overlay.InfoSection;
import net.satisfy.harvestfall.core.block.WarningLightBlock;
import net.satisfy.harvestfall.platform.PlatformHelper;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

@Environment(EnvType.CLIENT)
public class WarningLightInfoProvider implements BlockInfoProvider {
    @Override
    public List<InfoSection> describe(Level level, BlockPos pos, BlockState state, @Nullable BlockHitResult hit) {
        if (!PlatformHelper.showWarningLightInfo() || !(state.getBlock() instanceof WarningLightBlock)) {
            return List.of();
        }
        List<InfoSection> sections = new ArrayList<>();
        if (state.getValue(WarningLightBlock.LIT)) {
            sections.add(InfoSection.title(Component.translatable("hud.harvestfall.warning_light.alarm").withStyle(ChatFormatting.GOLD)));
        } else if (state.getValue(WarningLightBlock.POWERED)) {
            sections.add(InfoSection.title(Component.translatable("hud.harvestfall.warning_light.watching")));
        } else {
            sections.add(InfoSection.title(Component.translatable("hud.harvestfall.warning_light.needs_redstone").withStyle(ChatFormatting.GOLD)));
        }
        Component mode = Component.translatable("hud.harvestfall.warning_light.mode." + state.getValue(WarningLightBlock.MODE).getSerializedName());
        sections.add(InfoSection.title(Component.translatable("hud.harvestfall.warning_light.mode", mode).withStyle(ChatFormatting.GRAY)));
        sections.add(InfoSection.title(Component.translatable("hud.harvestfall.warning_light.hint").withStyle(ChatFormatting.GRAY)));
        return sections;
    }
}
