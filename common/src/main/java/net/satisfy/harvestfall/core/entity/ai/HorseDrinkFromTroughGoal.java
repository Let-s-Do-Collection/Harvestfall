package net.satisfy.harvestfall.core.entity.ai;

import net.minecraft.core.BlockPos;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.ai.goal.MoveToBlockGoal;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.satisfy.harvestfall.core.block.WaterTroughBlock;
import net.satisfy.harvestfall.core.block.entity.WaterTroughBlockEntity;

public class HorseDrinkFromTroughGoal extends MoveToBlockGoal {
    public static final int COOLDOWN = 6000;
    public static final int RETRY = 400;
    private final AbstractHorse horse;
    private int cooldown;

    public HorseDrinkFromTroughGoal(AbstractHorse horse) {
        super(horse, 1.1D, 12);
        this.horse = horse;
        this.cooldown = horse.getRandom().nextInt(RETRY);
    }

    @Override
    public boolean canUse() {
        if (cooldown > 0) {
            cooldown--;
            return false;
        }
        if (horse.isVehicle() || horse.isLeashed()) {
            return false;
        }
        if (super.canUse()) {
            return true;
        }
        cooldown = RETRY;
        return false;
    }

    @Override
    public boolean canContinueToUse() {
        return cooldown <= 0 && !horse.isVehicle() && super.canContinueToUse();
    }

    @Override
    public double acceptedDistance() {
        return 2.0D;
    }

    @Override
    public void tick() {
        super.tick();
        Level level = horse.level();
        horse.getLookControl().setLookAt(blockPos.getX() + 0.5D, blockPos.getY() + 0.5D, blockPos.getZ() + 0.5D, 10.0F, horse.getMaxHeadXRot());
        if (level.isClientSide || !isReachedTarget()) {
            return;
        }
        WaterTroughBlockEntity.Group group = WaterTroughBlockEntity.group(level, blockPos);
        if (group.amount() < 1) {
            cooldown = RETRY;
            return;
        }
        group.add(-1);
        horse.heal(4.0F);
        horse.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 2400, 0));
        if (horse.isBaby()) {
            horse.ageUp(60);
        }
        WaterTroughBlock.splash(level, blockPos);
        cooldown = COOLDOWN + horse.getRandom().nextInt(1200);
    }

    @Override
    protected boolean isValidTarget(LevelReader level, BlockPos pos) {
        return level.getBlockState(pos).getBlock() instanceof WaterTroughBlock && level.getBlockEntity(pos) instanceof WaterTroughBlockEntity trough && trough.getWater() > 0;
    }
}
