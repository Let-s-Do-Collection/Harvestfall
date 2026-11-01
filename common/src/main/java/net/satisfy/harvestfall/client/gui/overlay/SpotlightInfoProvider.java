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
import net.satisfy.harvestfall.core.block.entity.SpotlightBlockEntity;
import net.satisfy.harvestfall.platform.PlatformHelper;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

@Environment(EnvType.CLIENT)
public class SpotlightInfoProvider implements BlockInfoProvider {
    @Override
    public List<InfoSection> describe(Level level, BlockPos pos, BlockState state, @Nullable BlockHitResult hit) {
        if (!PlatformHelper.showSpotlightInfo() || !(level.getBlockEntity(pos) instanceof SpotlightBlockEntity spotlight)) {
            return List.of();
        }
        List<InfoSection> sections = new ArrayList<>();
        if (spotlight.isAiming()) {
            sections.add(InfoSection.title(Component.translatable("hud.harvestfall.spotlight.aiming").withStyle(ChatFormatting.GOLD)));
            sections.add(InfoSection.title(Component.translatable("hud.harvestfall.spotlight.hint_confirm").withStyle(ChatFormatting.GRAY)));
            sections.add(InfoSection.title(Component.translatable("hud.harvestfall.spotlight.hint_cancel").withStyle(ChatFormatting.GRAY)));
            return sections;
        }
        if (spotlight.isHelping()) {
            sections.add(InfoSection.title(Component.translatable("hud.harvestfall.spotlight.helping").withStyle(ChatFormatting.GREEN)));
        } else {
            sections.add(InfoSection.title(Component.translatable("hud.harvestfall.spotlight.mode." + spotlight.getMode().getSerializedName())));
        }
        sections.add(InfoSection.title(Component.translatable("hud.harvestfall.spotlight.hint_mode").withStyle(ChatFormatting.GRAY)));
        sections.add(InfoSection.title(Component.translatable("hud.harvestfall.spotlight.hint_aim").withStyle(ChatFormatting.GRAY)));
        sections.add(InfoSection.title(Component.translatable("hud.harvestfall.spotlight.hint_dye").withStyle(ChatFormatting.GRAY)));
        return sections;
    }
}
