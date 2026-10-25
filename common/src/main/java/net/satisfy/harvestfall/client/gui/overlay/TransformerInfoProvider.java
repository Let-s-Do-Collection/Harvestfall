package net.satisfy.harvestfall.client.gui.overlay;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.satisfy.foundation.overlay.BlockInfoProvider;
import net.satisfy.foundation.overlay.InfoSection;
import net.satisfy.foundation.tooltip.TooltipBorder;
import net.satisfy.harvestfall.core.block.entity.TransformerBlockEntity;
import net.satisfy.harvestfall.platform.PlatformHelper;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

@Environment(EnvType.CLIENT)
public class TransformerInfoProvider implements BlockInfoProvider {
    @Override
    public List<InfoSection> describe(Level level, BlockPos pos, BlockState state, @Nullable BlockHitResult hit) {
        if (!PlatformHelper.showTransformerInfo() || !(level.getBlockEntity(pos) instanceof TransformerBlockEntity transformer)) {
            return List.of();
        }
        List<InfoSection> sections = new ArrayList<>();
        if (transformer.isBroken()) {
            TransformerBlockEntity.RepairStep step = transformer.getRepairStep();
            sections.add(InfoSection.title(Component.translatable("hud.harvestfall.transformer.broken").withStyle(ChatFormatting.RED)));
            sections.add(InfoSection.title(Component.translatable("hud.harvestfall.transformer.repaired", transformer.getRepair(), TransformerBlockEntity.getRepairTotal()).withStyle(ChatFormatting.GRAY)));
            if (step != null) {
                ItemStack next = new ItemStack(step.item().get(), transformer.getRepairStepRemaining());
                sections.add(InfoSection.icons(Component.translatable("hud.harvestfall.transformer.next"), List.of(next), InfoSection.GRID_COLUMNS).withDecorations());
                sections.add(InfoSection.title(Component.translatable("hud.harvestfall.transformer.hint", next.getHoverName()).withStyle(ChatFormatting.GRAY)));
            }
            return sections;
        }
        if (!transformer.isActive()) {
            sections.add(InfoSection.title(Component.translatable("hud.harvestfall.transformer.needs_redstone").withStyle(ChatFormatting.GOLD)));
            return sections;
        }
        if (transformer.isOvercharged()) {
            sections.add(InfoSection.title(Component.translatable("hud.harvestfall.transformer.overcharged").withStyle(ChatFormatting.GOLD)));
        } else if (transformer.isOverloaded()) {
            sections.add(InfoSection.title(Component.translatable("hud.harvestfall.transformer.overloaded").withStyle(ChatFormatting.RED)));
        } else {
            sections.add(InfoSection.title(Component.translatable("hud.harvestfall.transformer.running")));
        }
        ChatFormatting loadColor = transformer.getLoad() > transformer.getMaxLoad() ? ChatFormatting.RED : ChatFormatting.GRAY;
        sections.add(InfoSection.title(Component.translatable("hud.harvestfall.transformer.load", transformer.getLoad(), transformer.getMaxLoad()).withStyle(loadColor)));
        sections.add(InfoSection.title(Component.translatable("hud.harvestfall.transformer.range", transformer.getFieldRangeClient()).withStyle(ChatFormatting.GRAY)));
        return sections;
    }

    @Override
    public void beforeBackground(Level level, BlockPos pos, BlockState state) {
        if (!PlatformHelper.showTransformerInfo() || !(level.getBlockEntity(pos) instanceof TransformerBlockEntity transformer)) {
            return;
        }
        if (transformer.isBroken() || transformer.isOverloaded()) {
            TooltipBorder.mark(0xF08C2414, 0xF0401008);
        } else if (transformer.isOvercharged()) {
            TooltipBorder.mark(0xF0FFD700, 0xF0B8860B);
        }
    }
}
