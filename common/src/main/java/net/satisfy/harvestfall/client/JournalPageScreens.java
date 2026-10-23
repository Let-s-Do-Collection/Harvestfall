package net.satisfy.harvestfall.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.BookViewScreen;
import net.minecraft.world.item.ItemStack;
import net.satisfy.harvestfall.core.item.TornJournalPageItem;

import java.util.List;

public final class JournalPageScreens {
    private JournalPageScreens() {
    }

    public static void open(ItemStack stack) {
        Minecraft.getInstance().setScreen(new BookViewScreen(new BookViewScreen.BookAccess(List.of(TornJournalPageItem.getText(stack)))));
    }
}
