package net.satisfy.harvestfall.core.entity.ai;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.satisfy.harvestfall.core.entity.Harvester;
import net.satisfy.harvestfall.core.entity.Raider;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

public class RaiderAmbushGoal extends Goal {
    private static final double CLOSE_RANGE = 4.0D;
    private static final double SIGHT_RANGE = 12.0D;
    private static final double SIGHT_PRECISION = 0.97D;
    private static final double SNEAK_SPEED = 0.45D;
    private static final int SNEAK_RANGE = 6;
    private static final int SNEAK_CHANCE = 60;
    private static final int PROWL_RANGE = 12;
    private static final int PROWL_CHANCE = 30;
    private static final int PROWL_ATTEMPTS = 6;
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
        sneak();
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

    private void sneak() {
        boolean prowler = raider.isProwler();
        if (!raider.getNavigation().isDone() || raider.getRandom().nextInt(prowler ? PROWL_CHANCE : SNEAK_CHANCE) != 0) {
            return;
        }
        Vec3 destination = prowler ? prowlDestination() : DefaultRandomPos.getPos(raider, SNEAK_RANGE, 2);
        if (destination != null) {
            raider.getNavigation().moveTo(destination.x, destination.y, destination.z, SNEAK_SPEED);
        }
    }

    private @Nullable Vec3 prowlDestination() {
        for (int attempt = 0; attempt < PROWL_ATTEMPTS; attempt++) {
            Vec3 destination = DefaultRandomPos.getPos(raider, PROWL_RANGE, 2);
            if (destination != null && Harvester.isField(Mth.floor(destination.x), Mth.floor(destination.z))) {
                return destination;
            }
        }
        return null;
    }

    @Override
    public void stop() {
        raider.getNavigation().stop();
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
