package net.satisfy.harvestfall.core.block;

import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.satisfy.harvestfall.core.entity.Cinderraider;
import net.satisfy.harvestfall.core.entity.Harrower;
import net.satisfy.harvestfall.core.entity.Raider;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public enum WarningLightMode implements StringRepresentable {
    ALWAYS("always"),
    PLAYERS("players"),
    MONSTERS("monsters"),
    RAIDERS("raiders"),
    STRANGERS("strangers");

    private final String name;

    WarningLightMode(String name) {
        this.name = name;
    }

    public WarningLightMode next() {
        return values()[(ordinal() + 1) % values().length];
    }

    public boolean matches(LivingEntity entity, @Nullable UUID owner) {
        if (!entity.isAlive() || entity.isSpectator() || entity instanceof ArmorStand) {
            return false;
        }
        return switch (this) {
            case ALWAYS -> true;
            case PLAYERS -> entity instanceof Player;
            case MONSTERS -> entity instanceof Enemy;
            case RAIDERS -> entity instanceof Raider || entity instanceof Cinderraider || entity instanceof Harrower || entity instanceof net.minecraft.world.entity.raid.Raider;
            case STRANGERS -> owner == null ? !(entity instanceof Player) : !owner.equals(entity.getUUID());
        };
    }

    @Override
    public @NotNull String getSerializedName() {
        return name;
    }
}
