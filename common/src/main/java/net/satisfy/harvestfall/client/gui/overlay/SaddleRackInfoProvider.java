package net.satisfy.harvestfall.client.gui.overlay;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.satisfy.foundation.overlay.BlockInfoProvider;
import net.satisfy.foundation.overlay.InfoSection;
import net.satisfy.harvestfall.core.block.SaddleRackBlock;
import net.satisfy.harvestfall.platform.PlatformHelper;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class SaddleRackInfoProvider implements BlockInfoProvider {
    @Override
    public List<InfoSection> describe(Level level, BlockPos pos, BlockState state, @Nullable BlockHitResult hit) {
        if (!PlatformHelper.showSaddleRackInfo() || !(state.getBlock() instanceof SaddleRackBlock)) {
            return List.of();
        }
        List<InfoSection> sections = new ArrayList<>();
        if (!state.getValue(SaddleRackBlock.SADDLED)) {
            sections.add(InfoSection.title(Component.translatable("hud.harvestfall.saddle_rack.hint_put").withStyle(ChatFormatting.GRAY)));
            return sections;
        }
        sections.add(InfoSection.icons(Component.translatable("hud.harvestfall.saddle_rack.on_saddle_rack"), List.of(new ItemStack(Items.SADDLE)), InfoSection.ROW_COLUMNS).withDecorations());
        sections.add(InfoSection.title(Component.translatable("hud.harvestfall.saddle_rack.hint_take").withStyle(ChatFormatting.GRAY)));
        return sections;
    }
}
