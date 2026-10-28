package net.satisfy.harvestfall.client.gui.overlay;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.satisfy.foundation.overlay.EntityInfoProvider;
import net.satisfy.foundation.overlay.InfoSection;
import net.satisfy.harvestfall.core.entity.Harvester;
import net.satisfy.harvestfall.platform.PlatformHelper;

import java.util.ArrayList;
import java.util.List;

public class HarvesterInfoProvider implements EntityInfoProvider {
    @Override
    public List<InfoSection> describe(Level level, Entity entity, EntityHitResult hit) {
        if (!PlatformHelper.showHarvesterInfo() || !(entity instanceof Harvester harvester)) {
            return List.of();
        }
        List<InfoSection> sections = new ArrayList<>();
        if (harvester.isCompanion()) {
            sections.add(InfoSection.title(Component.translatable("hud.harvestfall.harvester.fighting").withStyle(ChatFormatting.GREEN)));
            sections.add(InfoSection.title(Component.translatable("hud.harvestfall.harvester.time_left", (harvester.getCompanionTicks() + 19) / 20).withStyle(ChatFormatting.YELLOW)));
            if (!harvester.isWaking() && harvester.getCompanionTicks() > PlatformHelper.getHarvesterArrowChargeCost()) {
                sections.add(InfoSection.title(Component.translatable("hud.harvestfall.harvester.charge_hint").withStyle(ChatFormatting.GRAY)));
            }
            return sections;
        }
        Harvester.RepairStep step = harvester.getRepairStep();
        if (!harvester.isRemains() || step == null) {
            return List.of();
        }
        ItemStack next = new ItemStack(step.item().get(), harvester.getRepairStepRemaining());
        sections.add(InfoSection.title(Component.translatable("hud.harvestfall.harvester.needs_repair").withStyle(ChatFormatting.GOLD)));
        sections.add(InfoSection.title(Component.translatable("hud.harvestfall.harvester.repaired", harvester.getRepair(), Harvester.getRepairTotal()).withStyle(ChatFormatting.GRAY)));
        sections.add(InfoSection.icons(Component.translatable("hud.harvestfall.harvester.next"), List.of(next), InfoSection.GRID_COLUMNS).withDecorations());
        sections.add(InfoSection.title(Component.translatable("hud.harvestfall.harvester.hint", next.getHoverName()).withStyle(ChatFormatting.GRAY)));
        return sections;
    }
}
