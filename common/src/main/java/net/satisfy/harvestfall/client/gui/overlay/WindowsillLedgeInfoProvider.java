package net.satisfy.harvestfall.client.gui.overlay;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.satisfy.harvestfall.core.block.entity.WindowsillLedgeBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.satisfy.foundation.overlay.BlockInfoProvider;
import net.satisfy.foundation.overlay.InfoSection;
import net.satisfy.harvestfall.core.block.WindowsillLedgeBlock;
import net.satisfy.harvestfall.platform.PlatformHelper;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class WindowsillLedgeInfoProvider implements BlockInfoProvider {
    @Override
    public List<InfoSection> describe(Level level, BlockPos pos, BlockState state, @Nullable BlockHitResult hit) {
        if (!PlatformHelper.showWindowsillLedgeInfo() || !(state.getBlock() instanceof WindowsillLedgeBlock)) {
            return List.of();
        }
        boolean left = state.getValue(WindowsillLedgeBlock.LEFT_POT);
        boolean right = state.getValue(WindowsillLedgeBlock.RIGHT_POT);
        List<InfoSection> sections = new ArrayList<>();
        if (!left || !right) {
            sections.add(InfoSection.title(Component.translatable("hud.harvestfall.windowsill_ledge.hint_place").withStyle(ChatFormatting.GRAY)));
        }
        BlockPos lowerPos = state.getValue(WindowsillLedgeBlock.PART) == DoubleBlockHalf.UPPER ? pos.below() : pos;
        if (level.getBlockEntity(lowerPos) instanceof WindowsillLedgeBlockEntity ledge) {
            List<ItemStack> plants = new ArrayList<>();
            boolean emptyPot = false;
            for (boolean side : new boolean[]{true, false}) {
                boolean pot = side ? left : right;
                if (pot && ledge.getPlant(side).isEmpty()) {
                    emptyPot = true;
                } else if (pot) {
                    plants.add(ledge.getPlant(side));
                }
            }
            if (!plants.isEmpty()) {
                sections.add(0, InfoSection.icons(Component.translatable("hud.harvestfall.windowsill_ledge.in_pots"), plants, InfoSection.ROW_COLUMNS).withDecorations());
            }
            if (emptyPot) {
                sections.add(InfoSection.title(Component.translatable("hud.harvestfall.windowsill_ledge.hint_plant").withStyle(ChatFormatting.GRAY)));
            }
        }
        if (left || right) {
            sections.add(InfoSection.title(Component.translatable("hud.harvestfall.windowsill_ledge.hint_take").withStyle(ChatFormatting.GRAY)));
        }
        return sections;
    }
}
