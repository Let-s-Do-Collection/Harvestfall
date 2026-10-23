package net.satisfy.harvestfall.client.gui.overlay;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.satisfy.foundation.overlay.BlockInfoProvider;
import net.satisfy.foundation.overlay.InfoSection;
import net.satisfy.harvestfall.core.block.entity.WindmillBearingBlockEntity;
import net.satisfy.harvestfall.platform.PlatformHelper;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class WindmillInfoProvider implements BlockInfoProvider {
    @Override
    public List<InfoSection> describe(Level level, BlockPos pos, BlockState state, @Nullable BlockHitResult hit) {
        if (!PlatformHelper.showWindmillInfo() || !(level.getBlockEntity(pos) instanceof WindmillBearingBlockEntity bearing)) {
            return List.of();
        }
        List<InfoSection> sections = new ArrayList<>();
        if (bearing.isRunning()) {
            if (bearing.isStopping()) {
                sections.add(InfoSection.title(Component.translatable("hud.harvestfall.windmill.stopping").withStyle(ChatFormatting.YELLOW)));
                return sections;
            }
            sections.add(InfoSection.title(Component.translatable("hud.harvestfall.windmill.turning")));
            sections.add(InfoSection.title(Component.translatable("hud.harvestfall.windmill.sails", bearing.getSails().size()).withStyle(ChatFormatting.GRAY)));
            sections.add(wind(bearing.getWind()));
            sections.add(InfoSection.title(Component.translatable("hud.harvestfall.windmill.hint_stop").withStyle(ChatFormatting.GRAY)));
            return sections;
        }
        List<BlockPos> sails = WindmillBearingBlockEntity.findSails(level, pos, bearing.getFacing());
        if (sails.size() < WindmillBearingBlockEntity.MIN_SAILS) {
            sections.add(InfoSection.title(Component.translatable("hud.harvestfall.windmill.needs_sails").withStyle(ChatFormatting.GOLD)));
            sections.add(InfoSection.title(Component.translatable("hud.harvestfall.windmill.sails_progress", sails.size(), WindmillBearingBlockEntity.MIN_SAILS).withStyle(ChatFormatting.GRAY)));
            sections.add(InfoSection.title(Component.translatable("hud.harvestfall.windmill.hint_place").withStyle(ChatFormatting.GRAY)));
            return sections;
        }
        sections.add(InfoSection.title(Component.translatable("hud.harvestfall.windmill.ready").withStyle(ChatFormatting.GREEN)));
        sections.add(InfoSection.title(Component.translatable("hud.harvestfall.windmill.sails", sails.size()).withStyle(ChatFormatting.GRAY)));
        sections.add(wind(WindmillBearingBlockEntity.windFactor(level, pos, bearing.getFacing(), relative(sails, pos))));
        sections.add(InfoSection.title(Component.translatable("hud.harvestfall.windmill.hint_start").withStyle(ChatFormatting.GRAY)));
        return sections;
    }

    private static InfoSection wind(float wind) {
        if (wind < 0.6F) {
            return InfoSection.title(Component.translatable("hud.harvestfall.windmill.wind_calm").withStyle(ChatFormatting.GRAY));
        }
        if (wind < 1.1F) {
            return InfoSection.title(Component.translatable("hud.harvestfall.windmill.wind_light").withStyle(ChatFormatting.GRAY));
        }
        if (wind < 1.7F) {
            return InfoSection.title(Component.translatable("hud.harvestfall.windmill.wind_fresh"));
        }
        return InfoSection.title(Component.translatable("hud.harvestfall.windmill.wind_strong").withStyle(ChatFormatting.GOLD));
    }

    private static List<BlockPos> relative(List<BlockPos> sails, BlockPos pos) {
        List<BlockPos> offsets = new ArrayList<>();
        for (BlockPos sail : sails) {
            offsets.add(sail.subtract(pos));
        }
        return offsets;
    }
}
