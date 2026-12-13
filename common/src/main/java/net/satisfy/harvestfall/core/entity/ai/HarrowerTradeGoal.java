package net.satisfy.harvestfall.core.entity.ai;

import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.satisfy.harvestfall.core.entity.Harrower;

import java.util.EnumSet;

public class HarrowerTradeGoal extends Goal {
    private static final double MAX_DISTANCE = 16.0D;

    private final Harrower mob;

    public HarrowerTradeGoal(Harrower mob) {
        this.mob = mob;
        this.setFlags(EnumSet.of(Flag.JUMP, Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (!this.mob.isAlive() || this.mob.isInWater() || !this.mob.onGround() || this.mob.hurtMarked) {
            return false;
        }
        Player player = this.mob.getTradingPlayer();
        return player != null && this.mob.distanceToSqr(player) <= MAX_DISTANCE && player.containerMenu != null;
    }

    @Override
    public void start() {
        this.mob.getNavigation().stop();
    }

    @Override
    public void stop() {
        this.mob.setTradingPlayer(null);
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        Player player = this.mob.getTradingPlayer();
        if (player != null) {
            this.mob.getLookControl().setLookAt(player, 30.0F, 30.0F);
        }
    }
}
