package net.satisfy.harvestfall.core.block;

import net.satisfy.harvestfall.core.world.brawl.HarvestBrawlStars;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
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
            case RAIDERS -> HarvestBrawlStars.isRaidingParty(entity);
            case STRANGERS -> owner == null ? !(entity instanceof Player) : !owner.equals(entity.getUUID());
        };
    }

    @Override
    public @NotNull String getSerializedName() {
        return name;
    }
}
