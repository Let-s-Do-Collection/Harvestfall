package net.satisfy.harvestfall.core.entity;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;

public final class DifficultyScale {
    private DifficultyScale() {
    }

    public static <T> T pick(Level level, T easy, T normal, T hard) {
        return switch (level.getDifficulty()) {
            case PEACEFUL, EASY -> easy;
            case NORMAL -> normal;
            case HARD -> hard;
        };
    }

    public static float chance(Level level, float chance) {
        return Math.min(1.0F, chance * pick(level, 0.5F, 1.0F, 1.5F));
    }

    public static int duration(Level level, int ticks, double easy, double hard) {
        return Math.max(1, (int) (ticks * pick(level, easy, 1.0D, hard)));
    }

    public static void toughen(Mob mob) {
        AttributeInstance health = mob.getAttribute(Attributes.MAX_HEALTH);
        if (health == null) {
            return;
        }
        health.setBaseValue(health.getBaseValue() * pick(mob.level(), 1.0D, 1.0D, 1.25D));
        mob.setHealth(mob.getMaxHealth());
    }
}
