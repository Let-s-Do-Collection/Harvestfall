package net.satisfy.harvestfall.client.gui.overlay;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.architectury.event.events.client.ClientGuiEvent;
import dev.architectury.event.events.client.ClientTickEvent;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.TooltipRenderUtil;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.satisfy.harvestfall.core.entity.BigCheese;
import net.minecraft.world.level.block.state.BlockState;
import net.satisfy.harvestfall.core.block.HoedownFloorBlock;
import net.satisfy.harvestfall.core.registry.MobEffectRegistry;
import net.satisfy.harvestfall.core.registry.ObjectRegistry;

import org.jetbrains.annotations.Nullable;

import java.util.Comparator;
import java.util.List;

@Environment(EnvType.CLIENT)
public final class BigCheeseHud {
    private static final double RANGE = 32.0D;
    private static final float SHAKE = 3.0F;
    private static final int OFFSET = 48;
    private static final long HOLD = 150L;
    private static final long FADE = 400L;
    private static @Nullable Component current;
    private static List<Component> currentLines = List.of();
    private static long seen;
    private static final int GOLD = 0xFFAA00;
    private static final int RED = 0xFF5555;

    private BigCheeseHud() {
    }

    public static void init() {
        ClientTickEvent.CLIENT_POST.register(BigCheeseHud::tick);
        ClientGuiEvent.RENDER_HUD.register(BigCheeseHud::render);
        ClientTickEvent.CLIENT_POST.register(BigCheeseHud::shake);
    }

    private static void tick(Minecraft minecraft) {
        Player player = minecraft.player;
        if (minecraft.level == null || player == null) {
            return;
        }
        BigCheese cheese = minecraft.level.getEntitiesOfClass(BigCheese.class, player.getBoundingBox().inflate(RANGE), entity -> entity.isAfterhour() || entity.isSpotted())
                .stream().min(Comparator.comparingDouble(entity -> entity.distanceToSqr(player))).orElse(null);
        if (cheese == null) {
            return;
        }
        if (cheese.isSpotted()) {
            show(action("hud.harvestfall.big_cheese.spotted"), List.of());
        } else if (player.hasEffect(MobEffectRegistry.holder(MobEffectRegistry.SHOCKED))) {
            show(Component.translatable("hud.harvestfall.big_cheese.shocked").withStyle(ChatFormatting.RED), List.of());
        } else if (cheese.getWave() == 1) {
            show(action("hud.harvestfall.big_cheese.jump"), List.of());
        } else if (cheese.getWave() == 2) {
            show(action("hud.harvestfall.big_cheese.duck"), List.of());
        } else if (cheese.getWave() == 3) {
            show(action("hud.harvestfall.big_cheese.safe_spot"), List.of());
        } else if (onSparks(player)) {
            show(action("hud.harvestfall.big_cheese.sparks"), List.of());
        }
    }

    private static void show(Component title, List<Component> lines) {
        current = title;
        currentLines = lines;
        seen = System.currentTimeMillis();
    }

    private static void render(GuiGraphics graphics, DeltaTracker delta) {
        Minecraft minecraft = Minecraft.getInstance();
        if (current == null || minecraft.options.hideGui) {
            return;
        }
        long elapsed = System.currentTimeMillis() - seen;
        if (elapsed > HOLD + FADE) {
            current = null;
            return;
        }
        float alpha = elapsed <= HOLD ? 1.0F : 1.0F - (elapsed - HOLD) / (float) FADE;
        Font font = minecraft.font;
        int width = font.width(current);
        for (Component line : currentLines) {
            width = Math.max(width, font.width(line));
        }
        int height = font.lineHeight * (1 + currentLines.size()) + (currentLines.isEmpty() ? 0 : 2) - 1;
        int x = graphics.guiWidth() / 2 + OFFSET;
        int y = graphics.guiHeight() / 2 - height / 2;
        int textColor = (Mth.clamp((int) (alpha * 255.0F), 4, 255) << 24) | 0xFFFFFF;
        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, 400.0F);
        RenderSystem.enableBlend();
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, alpha);
        TooltipRenderUtil.renderTooltipBackground(graphics, x, y, width, height, 0);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        graphics.drawString(font, current, x, y, textColor);
        int lineY = y + font.lineHeight + 2;
        for (Component line : currentLines) {
            graphics.drawString(font, line, x, lineY, textColor);
            lineY += font.lineHeight;
        }
        graphics.pose().popPose();
    }

    private static Component action(String key) {
        String text = Component.translatable(key).getString();
        MutableComponent result = Component.empty();
        int length = Math.max(1, text.length() - 1);
        for (int i = 0; i < text.length(); i++) {
            int color = lerpColor(i / (float) length);
            result.append(Component.literal(String.valueOf(text.charAt(i))).withStyle(Style.EMPTY.withColor(TextColor.fromRgb(color)).withBold(true)));
        }
        return result;
    }

    private static int lerpColor(float t) {
        int r = (int) Mth.lerp(t, (GOLD >> 16) & 0xFF, (RED >> 16) & 0xFF);
        int g = (int) Mth.lerp(t, (GOLD >> 8) & 0xFF, (RED >> 8) & 0xFF);
        int b = (int) Mth.lerp(t, GOLD & 0xFF, RED & 0xFF);
        return r << 16 | g << 8 | b;
    }

    private static boolean onSparks(Player player) {
        BlockState below = player.level().getBlockState(player.blockPosition().below());
        return below.is(ObjectRegistry.HOEDOWN_FLOOR.get()) && below.getValue(HoedownFloorBlock.TILE) == HoedownFloorBlock.Tile.BLUE;
    }

    private static void shake(Minecraft minecraft) {
        Player player = minecraft.player;
        if (player != null && player.hasEffect(MobEffectRegistry.holder(MobEffectRegistry.SHOCKED))) {
            player.setYRot(player.getYRot() + (player.getRandom().nextFloat() - 0.5F) * SHAKE);
            player.setXRot(Mth.clamp(player.getXRot() + (player.getRandom().nextFloat() - 0.5F) * SHAKE, -90.0F, 90.0F));
        }
    }
}
