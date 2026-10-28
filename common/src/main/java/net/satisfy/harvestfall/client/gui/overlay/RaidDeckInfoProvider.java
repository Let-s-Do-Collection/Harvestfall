package net.satisfy.harvestfall.client.gui.overlay;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.satisfy.foundation.overlay.BlockInfoProvider;
import net.satisfy.foundation.overlay.InfoSection;
import net.satisfy.harvestfall.core.block.entity.RaidDeckBlockEntity;
import net.satisfy.harvestfall.core.registry.ObjectRegistry;
import net.satisfy.harvestfall.platform.PlatformHelper;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class RaidDeckInfoProvider implements BlockInfoProvider {
    @Override
    public List<InfoSection> describe(Level level, BlockPos pos, BlockState state, @Nullable BlockHitResult hit) {
        if (!PlatformHelper.showRaidDeckInfo() || !(level.getBlockEntity(pos) instanceof RaidDeckBlockEntity deck)) {
            return List.of();
        }
        List<InfoSection> sections = new ArrayList<>();
        if (!deck.isBound()) {
            if (!deck.hasDisc()) {
                sections.add(InfoSection.title(Component.translatable("hud.harvestfall.raid_deck.hint_play").withStyle(ChatFormatting.GRAY)));
                return sections;
            }
            if (deck.isPlaying()) {
                sections.add(InfoSection.title(Component.translatable("hud.harvestfall.raid_deck.playing").withStyle(ChatFormatting.GREEN)));
            }
            sections.add(InfoSection.icons(Component.translatable("hud.harvestfall.raid_deck.in_raid_deck"), List.of(deck.getDisc()), InfoSection.ROW_COLUMNS).withDecorations());
            sections.add(InfoSection.title(Component.translatable("hud.harvestfall.raid_deck.hint_take").withStyle(ChatFormatting.GRAY)));
            return sections;
        }
        if (!deck.hasDisc()) {
            sections.add(InfoSection.icons(Component.translatable("hud.harvestfall.raid_deck.start_with"), List.of(new ItemStack(ObjectRegistry.MUSIC_DISC_BASSAGEDDON.get())), InfoSection.GRID_COLUMNS));
            sections.add(InfoSection.title(Component.translatable("hud.harvestfall.raid_deck.hint_insert").withStyle(ChatFormatting.GRAY)));
            return sections;
        }
        if (deck.isCountingDown()) {
            int seconds = (deck.getCountdown() + 19) / 20;
            sections.add(InfoSection.title(Component.translatable("hud.harvestfall.raid_deck.countdown", seconds).withStyle(ChatFormatting.YELLOW)));
        } else if (deck.isBossAround()) {
            sections.add(InfoSection.title(Component.translatable("hud.harvestfall.raid_deck.party_on").withStyle(ChatFormatting.GOLD)));
        }
        sections.add(InfoSection.icons(Component.translatable("hud.harvestfall.raid_deck.in_raid_deck"), List.of(deck.getDisc()), InfoSection.ROW_COLUMNS).withDecorations());
        if (!deck.isPartyRunning()) {
            sections.add(InfoSection.title(Component.translatable("hud.harvestfall.raid_deck.hint").withStyle(ChatFormatting.GRAY)));
        }
        return sections;
    }
}
