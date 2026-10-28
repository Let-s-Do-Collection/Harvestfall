package net.satisfy.harvestfall.client;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.satisfy.harvestfall.client.gui.screen.TerminalScreen;
import net.satisfy.harvestfall.core.network.TerminalResultPayload;

public final class TerminalScreens {
    private TerminalScreens() {
    }

    public static void open(BlockPos pos) {
        Minecraft.getInstance().setScreen(new TerminalScreen(pos));
    }

    public static void handle(TerminalResultPayload payload) {
        if (Minecraft.getInstance().screen instanceof TerminalScreen screen) {
            screen.showResult(payload.granted());
        }
    }
}
