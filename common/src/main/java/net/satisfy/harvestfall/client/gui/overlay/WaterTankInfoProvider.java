package net.satisfy.harvestfall.client.gui.overlay;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.satisfy.foundation.overlay.BlockInfoProvider;
import net.satisfy.foundation.overlay.InfoSection;
import net.satisfy.harvestfall.core.block.WaterTankBlock;
import net.satisfy.harvestfall.core.block.entity.WaterTankBlockEntity;
import net.satisfy.harvestfall.platform.PlatformHelper;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class WaterTankInfoProvider implements BlockInfoProvider {
    @Override
    public List<InfoSection> describe(Level level, BlockPos pos, BlockState state, @Nullable BlockHitResult hit) {
        if (!PlatformHelper.showWaterTankInfo() || !(level.getBlockEntity(pos) instanceof WaterTankBlockEntity)) {
            return List.of();
        }
        WaterTankBlockEntity.Group group = WaterTankBlockEntity.group(level, pos);
        List<InfoSection> sections = new ArrayList<>();
        if (group.boiling(level)) {
            sections.add(InfoSection.title(Component.translatable("hud.harvestfall.water_tank.boiling").withStyle(ChatFormatting.GOLD)));
        } else if (group.heated(level)) {
            sections.add(InfoSection.title(Component.translatable("hud.harvestfall.water_tank.needs_water").withStyle(ChatFormatting.GOLD)));
        }
        if (group.space() == 0) {
            sections.add(InfoSection.title(Component.translatable("hud.harvestfall.water_tank.full").withStyle(ChatFormatting.GREEN)));
        } else if (group.amount() > 0) {
            sections.add(InfoSection.title(Component.translatable("hud.harvestfall.water_tank.filled", buckets(group.amount()), buckets(group.capacity())).withStyle(ChatFormatting.GRAY)));
        }
        boolean canFill = group.space() >= WaterTankBlockEntity.BUCKET;
        boolean canDrain = group.amount() >= WaterTankBlockEntity.BUCKET;
        if (canFill && canDrain) {
            sections.add(InfoSection.title(Component.translatable("hud.harvestfall.water_tank.hint").withStyle(ChatFormatting.GRAY)));
        } else if (canFill) {
            sections.add(InfoSection.title(Component.translatable("hud.harvestfall.water_tank.hint_fill").withStyle(ChatFormatting.GRAY)));
        } else if (canDrain) {
            sections.add(InfoSection.title(Component.translatable("hud.harvestfall.water_tank.hint_drain").withStyle(ChatFormatting.GRAY)));
        }
        if (hit != null && WaterTankBlock.canAddGlass(level, pos, state, hit.getDirection())) {
            sections.add(InfoSection.title(Component.translatable("hud.harvestfall.water_tank.hint_window").withStyle(ChatFormatting.GRAY)));
        } else if (hit != null && WaterTankBlock.hasGlass(state, hit.getDirection())) {
            sections.add(InfoSection.title(Component.translatable("hud.harvestfall.water_tank.hint_remove_window").withStyle(ChatFormatting.GRAY)));
        }
        return sections;
    }

    private static String buckets(int amount) {
        int whole = amount / WaterTankBlockEntity.BUCKET;
        int rest = amount % WaterTankBlockEntity.BUCKET;
        return rest == 0 ? String.valueOf(whole) : whole + (rest == 1 ? "⅓" : "⅔");
    }
}
