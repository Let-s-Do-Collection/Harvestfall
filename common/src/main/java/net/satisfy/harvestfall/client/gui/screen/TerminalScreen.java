package net.satisfy.harvestfall.client.gui.screen;

import dev.architectury.networking.NetworkManager;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.satisfy.harvestfall.Harvestfall;
import net.satisfy.harvestfall.core.network.TerminalCodePayload;
import net.satisfy.harvestfall.core.ward.WardCode;
import org.jetbrains.annotations.NotNull;
import org.lwjgl.glfw.GLFW;

public class TerminalScreen extends Screen {
    private static final ResourceLocation TEXTURE = Harvestfall.identifier("textures/gui/terminal.png");
    private static final int U = 7;
    private static final int V = 4;
    private static final int WIDTH = 216;
    private static final int HEIGHT = 165;
    private static final int BORDER = 3;
    private static final int GREEN = 0xFF4CFF7A;
    private static final int DIM = 0xFF1F8A3C;
    private static final int RED = 0xFFFF5A4C;
    private static final int SCANLINE = 0x22000000;
    private static final int BOOT_TICKS = 20;
    private final BlockPos pos;
    private final StringBuilder code = new StringBuilder();
    private State state = State.INPUT;
    private int ticks;
    private int stateTicks;

    public TerminalScreen(BlockPos pos) {
        super(Component.translatable("screen.harvestfall.terminal"));
        this.pos = pos;
    }

    public void showResult(boolean granted) {
        this.state = granted ? State.GRANTED : State.DENIED;
        this.stateTicks = 0;
        if (!granted) {
            this.code.setLength(0);
        }
        click(granted ? 1.6F : 0.6F);
    }

    @Override
    public void tick() {
        this.ticks++;
        this.stateTicks++;
        if (this.state == State.DENIED && this.stateTicks > 40) {
            this.state = State.INPUT;
        }
    }

    @Override
    public boolean charTyped(char character, int modifiers) {
        if (this.ticks >= BOOT_TICKS && this.state == State.INPUT && Character.isDigit(character) && this.code.length() < WardCode.LENGTH) {
            this.code.append(character);
            click(1.2F);
            return true;
        }
        return super.charTyped(character, modifiers);
    }

    @Override
    public boolean keyPressed(int key, int scanCode, int modifiers) {
        if (this.state == State.INPUT && this.ticks >= BOOT_TICKS) {
            if (key == GLFW.GLFW_KEY_BACKSPACE && !this.code.isEmpty()) {
                this.code.setLength(this.code.length() - 1);
                click(0.9F);
                return true;
            }
            if ((key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) && this.code.length() == WardCode.LENGTH) {
                this.state = State.VERIFYING;
                this.stateTicks = 0;
                NetworkManager.sendToServer(new TerminalCodePayload(this.pos, this.code.toString()));
                return true;
            }
        }
        return super.keyPressed(key, scanCode, modifiers);
    }

    private void click(float pitch) {
        if (this.minecraft != null) {
            this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.NOTE_BLOCK_HAT.value(), pitch, 0.4F));
        }
    }

    @Override
    public void renderBackground(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderTransparentBackground(graphics);
    }

    @Override
    public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        int left = (this.width - WIDTH) / 2;
        int top = (this.height - HEIGHT) / 2;
        graphics.blit(TEXTURE, left, top, U, V, WIDTH, HEIGHT);
        int x0 = left + BORDER;
        int y0 = top + BORDER;
        int x1 = left + WIDTH - BORDER;
        int y1 = top + HEIGHT - BORDER;
        int tx = x0 + 8;
        int ty = y0 + 8;
        if (this.ticks < BOOT_TICKS) {
            line(graphics, "screen.harvestfall.terminal.booting", tx, ty, DIM);
            graphics.fill(tx, ty + 14, tx + (x1 - x0 - 16) * this.ticks / BOOT_TICKS, ty + 18, DIM);
        } else {
            line(graphics, "screen.harvestfall.terminal.title", tx, ty, GREEN);
            line(graphics, "screen.harvestfall.terminal.subtitle", tx, ty + 11, DIM);
            graphics.fill(tx, ty + 23, x1 - 8, ty + 24, DIM);
            line(graphics, "screen.harvestfall.terminal.prompt", tx, ty + 32, GREEN);
            graphics.drawString(this.font, codeLine(), tx, ty + 48, GREEN, false);
            graphics.drawString(this.font, status(), tx, ty + 66, this.state == State.DENIED ? RED : GREEN, false);
            line(graphics, "screen.harvestfall.terminal.keys", tx, y1 - 14, DIM);
        }
        for (int y = y0; y < y1; y += 2) {
            graphics.fill(x0, y, x1, y + 1, SCANLINE);
        }
    }

    private void line(GuiGraphics graphics, String key, int x, int y, int color) {
        graphics.drawString(this.font, Component.translatable(key), x, y, color, false);
    }

    private String codeLine() {
        boolean cursor = this.state == State.INPUT && (this.ticks / 8) % 2 == 0;
        StringBuilder line = new StringBuilder("> [ ");
        for (int i = 0; i < WardCode.LENGTH; i++) {
            if (i < this.code.length()) {
                line.append(this.code.charAt(i));
            } else {
                line.append(i == this.code.length() && cursor ? '█' : '_');
            }
            line.append(' ');
        }
        return line.append(']').toString();
    }

    private Component status() {
        return switch (this.state) {
            case INPUT -> Component.translatable("screen.harvestfall.terminal.awaiting");
            case VERIFYING -> Component.translatable("screen.harvestfall.terminal.verifying", ".".repeat(1 + (this.stateTicks / 5) % 3));
            case GRANTED -> Component.translatable("screen.harvestfall.terminal.granted");
            case DENIED -> Component.translatable("screen.harvestfall.terminal.denied");
        };
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private enum State {
        INPUT, VERIFYING, GRANTED, DENIED
    }
}
