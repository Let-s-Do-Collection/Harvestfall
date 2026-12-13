package net.satisfy.harvestfall.client.gui.overlay;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.satisfy.foundation.block.WardrobeBlockEntity;
import net.satisfy.foundation.overlay.BlockInfoProvider;
import net.satisfy.foundation.overlay.InfoSection;
import net.satisfy.harvestfall.core.block.MesquiteWardrobeBlock;
import net.satisfy.harvestfall.platform.PlatformHelper;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class WardrobeInfoProvider implements BlockInfoProvider {
    @Override
    public List<InfoSection> describe(Level level, BlockPos pos, BlockState state, @Nullable BlockHitResult hit) {
        if (!PlatformHelper.showWardrobeInfo() || !(state.getBlock() instanceof MesquiteWardrobeBlock) || !(level.getBlockEntity(MesquiteWardrobeBlock.base(state, pos)) instanceof WardrobeBlockEntity wardrobe)) {
            return List.of();
        }
        List<InfoSection.Row> rows = new ArrayList<>();
        for (ItemStack stored : wardrobe.getInventory()) {
            if (!stored.isEmpty()) {
                rows.add(InfoSection.Row.item(stored, stored.getHoverName()));
            }
        }
        List<InfoSection> sections = new ArrayList<>();
        if (!rows.isEmpty()) {
            sections.add(InfoSection.rows(Component.translatable("hud.harvestfall.wardrobe.in_wardrobe"), rows));
        }
        sections.add(InfoSection.title(Component.translatable("hud.harvestfall.wardrobe.hint_store").withStyle(ChatFormatting.GRAY)));
        if (!rows.isEmpty()) {
            sections.add(InfoSection.title(Component.translatable("hud.harvestfall.wardrobe.hint_take").withStyle(ChatFormatting.GRAY)));
        }
        return sections;
    }
}
