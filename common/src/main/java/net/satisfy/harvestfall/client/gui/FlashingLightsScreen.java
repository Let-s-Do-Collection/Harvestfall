package net.satisfy.harvestfall.client.gui;

import dev.architectury.event.CompoundEventResult;
import dev.architectury.event.events.client.ClientGuiEvent;
import dev.architectury.platform.Platform;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.MultiLineLabel;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import net.satisfy.harvestfall.platform.PlatformHelper;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@Environment(EnvType.CLIENT)
public class FlashingLightsScreen extends Screen {
    private static final Path SEEN = Platform.getConfigFolder().resolve("harvestfall_flashing_lights_seen");
    private static final int TEXT_WIDTH = 300;
    private static final int BUTTON_WIDTH = 150;

    private final Screen next;
    private MultiLineLabel message = MultiLineLabel.EMPTY;

    public FlashingLightsScreen(Screen next) {
        super(Component.translatable("screen.harvestfall.flashing_lights.title"));
        this.next = next;
    }

    public static void register() {
        ClientGuiEvent.SET_SCREEN.register(screen -> {
            if (screen instanceof TitleScreen && !Files.exists(SEEN)) {
                return CompoundEventResult.interruptTrue(new FlashingLightsScreen(screen));
            }
            return CompoundEventResult.pass();
        });
    }

    @Override
    protected void init() {
        this.message = MultiLineLabel.create(this.font, Component.translatable("screen.harvestfall.flashing_lights.message"), TEXT_WIDTH);
        int y = this.height / 2 + 30;
        this.addRenderableWidget(Button.builder(Component.translatable("screen.harvestfall.flashing_lights.proceed"), button -> close(false)).bounds(this.width / 2 - BUTTON_WIDTH - 4, y, BUTTON_WIDTH, 20).build());
        this.addRenderableWidget(Button.builder(Component.translatable("screen.harvestfall.flashing_lights.reduce"), button -> close(true)).bounds(this.width / 2 + 4, y, BUTTON_WIDTH, 20).build());
    }

    private void close(boolean reduce) {
        if (reduce) {
            PlatformHelper.setReduceFlashingLights(true);
        }
        try {
            Files.createDirectories(SEEN.getParent());
            Files.createFile(SEEN);
        } catch (IOException ignored) {
        }
        this.minecraft.setScreen(this.next);
    }

    @Override
    public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        int y = this.height / 2 - 60;
        graphics.drawCenteredString(this.font, this.title.copy().withStyle(ChatFormatting.RED, ChatFormatting.BOLD), this.width / 2, y, 0xFFFFFF);
        graphics.drawCenteredString(this.font, Component.translatable("screen.harvestfall.flashing_lights.heading").withStyle(ChatFormatting.GOLD), this.width / 2, y + 16, 0xFFFFFF);
        this.message.renderCentered(graphics, this.width / 2, y + 36);
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }
}
