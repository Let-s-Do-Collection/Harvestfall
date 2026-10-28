package net.satisfy.harvestfall.client.gui.overlay;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.satisfy.foundation.overlay.BlockInfoProvider;
import net.satisfy.foundation.overlay.InfoSection;
import net.satisfy.harvestfall.core.block.BigBlueButtonBlock;
import net.satisfy.harvestfall.core.block.BigRedButtonBlock;
import net.satisfy.harvestfall.platform.PlatformHelper;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

@Environment(EnvType.CLIENT)
public class BigButtonInfoProvider implements BlockInfoProvider {
    @Override
    public List<InfoSection> describe(Level level, BlockPos pos, BlockState state, @Nullable BlockHitResult hit) {
        if (!PlatformHelper.showBigButtonInfo()) {
            return List.of();
        }
        if (state.getBlock() instanceof BigBlueButtonBlock) {
            return describeBlue(state);
        }
        if (!(state.getBlock() instanceof BigRedButtonBlock)) {
            return List.of();
        }
        List<InfoSection> sections = new ArrayList<>();
        if (state.getValue(BigRedButtonBlock.POWERED)) {
            sections.add(InfoSection.title(Component.translatable("hud.harvestfall.big_red_button.pressed").withStyle(ChatFormatting.GOLD)));
            if (Minecraft.getInstance().player != null && Minecraft.getInstance().player.isCreative()) {
                sections.add(InfoSection.title(Component.translatable("hud.harvestfall.big_red_button.hint_reset").withStyle(ChatFormatting.GRAY)));
            }
        } else {
            sections.add(InfoSection.title(Component.translatable("hud.harvestfall.big_red_button.do_not_press").withStyle(ChatFormatting.RED)));
            sections.add(InfoSection.title(Component.translatable("hud.harvestfall.big_red_button.hint").withStyle(ChatFormatting.GRAY)));
        }
        return sections;
    }

    private static List<InfoSection> describeBlue(BlockState state) {
        if (state.getValue(BigBlueButtonBlock.POWERED)) {
            return List.of(InfoSection.title(Component.translatable("hud.harvestfall.big_blue_button.all_clear").withStyle(ChatFormatting.GREEN)));
        }
        return List.of(InfoSection.title(Component.translatable("hud.harvestfall.big_blue_button.hint").withStyle(ChatFormatting.GRAY)));
    }
}
