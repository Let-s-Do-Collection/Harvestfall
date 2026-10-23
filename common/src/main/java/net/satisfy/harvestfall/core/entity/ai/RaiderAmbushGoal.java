package net.satisfy.harvestfall.core.entity.ai;

import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.satisfy.harvestfall.core.entity.Raider;

import java.util.EnumSet;

public class RaiderAmbushGoal extends Goal {
    private static final double CLOSE_RANGE = 4.0D;
    private static final double SIGHT_RANGE = 12.0D;
    private static final double SIGHT_PRECISION = 0.97D;
    private final Raider raider;

    public RaiderAmbushGoal(Raider raider) {
        this.raider = raider;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
    }

    @Override
    public boolean canUse() {
        return raider.isHidden();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void start() {
        raider.getNavigation().stop();
    }

    @Override
    public void tick() {
        raider.getNavigation().stop();
        for (Player player : raider.level().getEntitiesOfClass(Player.class, raider.getBoundingBox().inflate(SIGHT_RANGE))) {
            if (player.isCreative() || player.isSpectator()) {
                continue;
            }
            if (spotted(player)) {
                raider.reveal(player);
                return;
            }
        }
    }

    private boolean spotted(Player player) {
        double distance = player.distanceTo(raider);
        if (distance <= CLOSE_RANGE) {
            return true;
        }
        if (distance > SIGHT_RANGE || !player.hasLineOfSight(raider)) {
            return false;
        }
        Vec3 toRaider = raider.getEyePosition().subtract(player.getEyePosition()).normalize();
        return player.getViewVector(1.0F).normalize().dot(toRaider) > SIGHT_PRECISION;
    }
}
