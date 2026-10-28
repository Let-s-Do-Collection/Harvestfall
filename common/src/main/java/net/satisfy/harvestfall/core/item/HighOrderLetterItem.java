package net.satisfy.harvestfall.core.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.satisfy.harvestfall.client.JournalPageScreens;
import net.satisfy.harvestfall.core.registry.ObjectRegistry;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public class HighOrderLetterItem extends Item {
    public static final int PAGES = 3;
    private final boolean sealed;

    public HighOrderLetterItem(boolean sealed, Properties properties) {
        super(properties);
        this.sealed = sealed;
    }

    public static List<Component> getPages() {
        List<Component> pages = new ArrayList<>();
        for (int i = 1; i <= PAGES; i++) {
            pages.add(Component.translatable("letter.harvestfall.high_order.page_" + i));
        }
        return pages;
    }

    @Override
    public @NotNull InteractionResultHolder<ItemStack> use(@NotNull Level level, @NotNull Player player, @NotNull InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (this.sealed) {
            player.playSound(SoundEvents.CANDLE_EXTINGUISH, 1.0F, 0.6F);
            ItemStack opened = ItemUtils.createFilledResult(stack, player, new ItemStack(ObjectRegistry.HIGH_ORDER_LETTER.get()), false);
            if (level.isClientSide()) {
                JournalPageScreens.open(getPages());
            }
            return InteractionResultHolder.sidedSuccess(opened, level.isClientSide());
        }
        if (level.isClientSide()) {
            JournalPageScreens.open(getPages());
        }
        player.playSound(SoundEvents.BOOK_PAGE_TURN, 1.0F, 1.0F);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack, @NotNull TooltipContext context, @NotNull List<Component> tooltip, @NotNull TooltipFlag flag) {
        tooltip.add(Component.translatable(this.sealed ? "tooltip.harvestfall.sealed_high_order_letter" : "tooltip.harvestfall.high_order_letter").withStyle(ChatFormatting.GRAY));
    }
}
