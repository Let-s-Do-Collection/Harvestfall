package net.satisfy.harvestfall.client.gui.overlay;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.satisfy.foundation.overlay.BlockInfoProvider;
import net.satisfy.foundation.overlay.InfoSection;
import net.satisfy.harvestfall.core.block.MailBoxBlock;
import net.satisfy.harvestfall.core.block.entity.MailBoxBlockEntity;
import net.satisfy.harvestfall.platform.PlatformHelper;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class MailboxInfoProvider implements BlockInfoProvider {
    @Override
    public List<InfoSection> describe(Level level, BlockPos pos, BlockState state, @Nullable BlockHitResult hit) {
        if (!PlatformHelper.showMailboxInfo() || !(state.getBlock() instanceof MailBoxBlock) || !(level.getBlockEntity(MailBoxBlock.bottom(state, pos)) instanceof MailBoxBlockEntity mailbox)) {
            return List.of();
        }
        List<InfoSection> sections = new ArrayList<>();
        if (!mailbox.isOpen()) {
            sections.add(InfoSection.title(Component.translatable("hud.harvestfall.mailbox.hint_open").withStyle(ChatFormatting.GRAY)));
            return sections;
        }
        if (mailbox.getItem().isEmpty()) {
            sections.add(InfoSection.title(Component.translatable("hud.harvestfall.mailbox.hint_put").withStyle(ChatFormatting.GRAY)));
            sections.add(InfoSection.title(Component.translatable("hud.harvestfall.mailbox.hint_close").withStyle(ChatFormatting.GRAY)));
            return sections;
        }
        sections.add(InfoSection.icons(Component.translatable("hud.harvestfall.mailbox.in_mailbox"), List.of(mailbox.getItem()), InfoSection.ROW_COLUMNS).withDecorations());
        sections.add(InfoSection.title(Component.translatable("hud.harvestfall.mailbox.hint_take").withStyle(ChatFormatting.GRAY)));
        sections.add(InfoSection.title(Component.translatable("hud.harvestfall.mailbox.hint_shift_close").withStyle(ChatFormatting.GRAY)));
        return sections;
    }
}
