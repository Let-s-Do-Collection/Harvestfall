package net.satisfy.harvestfall.client.gui.overlay;

import dev.architectury.event.events.client.ClientTickEvent;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.satisfy.foundation.overlay.BlockInfoOverlay;
import net.satisfy.harvestfall.core.network.ScreenNoticePayload;
import org.jetbrains.annotations.Nullable;

import java.util.List;

@Environment(EnvType.CLIENT)
public final class ScreenNotices {
    private static final long REFRESH = 1000L;
    private static final long VISIBLE = 2000L;
    private static @Nullable Component message;
    private static long until;
    private static long lastShown;
    private static boolean registered;

    private ScreenNotices() {
    }

    public static void handle(ScreenNoticePayload payload) {
        show(payload.message(), payload.duration());
    }

    public static void show(Component text, int durationTicks) {
        if (!registered) {
            registered = true;
            ClientTickEvent.CLIENT_POST.register(ScreenNotices::tick);
        }
        long now = System.currentTimeMillis();
        message = text;
        until = now + Math.max(0L, durationTicks * 50L - VISIBLE);
        lastShown = now;
        BlockInfoOverlay.showScreenNotice(text, List.of());
    }

    private static void tick(Minecraft minecraft) {
        if (message == null) {
            return;
        }
        long now = System.currentTimeMillis();
        if (now >= until) {
            message = null;
            return;
        }
        if (now - lastShown >= REFRESH) {
            lastShown = now;
            BlockInfoOverlay.showScreenNotice(message, List.of());
        }
    }
}
