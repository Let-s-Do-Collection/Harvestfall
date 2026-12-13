package net.satisfy.harvestfall.client.gui.overlay;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.architectury.event.events.client.ClientGuiEvent;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.satisfy.harvestfall.core.network.PlaceSyncPayload;
import net.satisfy.harvestfall.platform.PlatformHelper;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

@Environment(EnvType.CLIENT)
public final class PlaceTitles {
    private static final long AWAY = 600L;
    private static final long TICK = 50L;
    private static final long FADE_IN = 10L * TICK;
    private static final long FADE_OUT = 20L * TICK;
    private static final float BASE_SCALE = 2.0F;
    private static final Map<String, Long> LEFT = new HashMap<>();
    private static @Nullable Level level;
    private static String place = "";
    private static @Nullable Component current;
    private static long shownAt;

    private PlaceTitles() {
    }

    public static void init() {
        ClientGuiEvent.RENDER_HUD.register(PlaceTitles::render);
    }

    public static void handle(PlaceSyncPayload payload) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) {
            return;
        }
        if (minecraft.level != level) {
            level = minecraft.level;
            LEFT.clear();
            place = "";
        }
        long time = minecraft.level.getGameTime();
        String next = payload.place();
        if (next.equals(place)) {
            return;
        }
        if (!place.isEmpty()) {
            LEFT.put(place, time);
        }
        Long left = LEFT.get(next);
        if (PlatformHelper.isPlaceNamesEnabled() && !next.isEmpty() && (left == null || time - left > AWAY || time < left)) {
            current = Component.translatable(next);
            shownAt = System.currentTimeMillis();
        }
        place = next;
    }

    private static void render(GuiGraphics graphics, DeltaTracker delta) {
        Minecraft minecraft = Minecraft.getInstance();
        if (current == null) {
            return;
        }
        if (!PlatformHelper.isPlaceNamesEnabled()) {
            current = null;
            return;
        }
        long duration = Math.max(FADE_IN + FADE_OUT, PlatformHelper.getPlaceNameDuration() * TICK);
        long elapsed = System.currentTimeMillis() - shownAt;
        if (elapsed >= duration) {
            current = null;
            return;
        }
        if (minecraft.options.hideGui) {
            return;
        }
        float alpha = Math.min(Math.min(1.0F, elapsed / (float) FADE_IN), (duration - elapsed) / (float) FADE_OUT);
        int alphaByte = Mth.clamp((int) (alpha * 255.0F), 0, 255);
        if (alphaByte < 5) {
            return;
        }
        Font font = minecraft.font;
        float scale = BASE_SCALE * (float) PlatformHelper.getPlaceNameSizeMultiplier();
        graphics.pose().pushPose();
        graphics.pose().translate(graphics.guiWidth() / 2.0F + PlatformHelper.getPlaceNameOffsetX(), graphics.guiHeight() / 4.0F - PlatformHelper.getPlaceNameOffsetY(), 0.0F);
        graphics.pose().scale(scale, scale, 1.0F);
        RenderSystem.enableBlend();
        graphics.drawString(font, current, -font.width(current) / 2, 0, (alphaByte << 24) | 0xFFFFFF);
        RenderSystem.disableBlend();
        graphics.pose().popPose();
    }
}
