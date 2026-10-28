package net.satisfy.harvestfall.client.gui.overlay;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.satisfy.foundation.overlay.BlockInfoProvider;
import net.satisfy.foundation.overlay.InfoSection;
import net.satisfy.harvestfall.core.block.WindVaneBlock;
import net.satisfy.harvestfall.core.block.entity.WindVaneBlockEntity;
import net.satisfy.harvestfall.platform.PlatformHelper;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class WindVaneInfoProvider implements BlockInfoProvider {
    @Override
    public List<InfoSection> describe(Level level, BlockPos pos, BlockState state, @Nullable BlockHitResult hit) {
        if (!PlatformHelper.showWindVaneInfo() || !(level.getBlockEntity(pos) instanceof WindVaneBlockEntity vane)) {
            return List.of();
        }
        List<InfoSection> sections = new ArrayList<>();
        if (vane.isSheltered()) {
            sections.add(InfoSection.title(Component.translatable("hud.harvestfall.wind_vane.needs_open_sky").withStyle(ChatFormatting.GOLD)));
            return sections;
        }
        Component direction = Component.translatable("hud.harvestfall.wind_vane." + WindVaneBlockEntity.windDirection(level));
        sections.add(InfoSection.title(Component.translatable("hud.harvestfall.wind_vane.from", direction)));
        sections.add(wind(WindVaneBlockEntity.strength(level, 1.0F)));
        int power = state.hasProperty(WindVaneBlock.POWER) ? state.getValue(WindVaneBlock.POWER) : 0;
        if (power > 0) {
            sections.add(InfoSection.title(Component.translatable("hud.harvestfall.wind_vane.signal", power).withStyle(ChatFormatting.GRAY)));
        }
        return sections;
    }

    private static InfoSection wind(float strength) {
        if (strength < 0.4F) {
            return InfoSection.title(Component.translatable("hud.harvestfall.wind_vane.wind_light").withStyle(ChatFormatting.GRAY));
        }
        if (strength < 0.85F) {
            return InfoSection.title(Component.translatable("hud.harvestfall.wind_vane.wind_fresh"));
        }
        return InfoSection.title(Component.translatable("hud.harvestfall.wind_vane.wind_strong").withStyle(ChatFormatting.GOLD));
    }
}
