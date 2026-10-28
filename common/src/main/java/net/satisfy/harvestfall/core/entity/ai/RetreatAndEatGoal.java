package net.satisfy.harvestfall.core.entity.ai;

import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;
import java.util.function.BooleanSupplier;

public class RetreatAndEatGoal extends Goal {
    private static final float HEALTH_THRESHOLD = 0.5F;
    private static final float HEAL_FRACTION = 0.4F;
    private static final double SAFE_DISTANCE = 14.0D;
    private static final double SPRINT_SPEED = 1.45D;
    private static final int MAX_RETREAT_TICKS = 80;
    private static final int EAT_TICKS = 40;
    private static final int COOLDOWN = 500;
    private static final float POTION_CHANCE = 0.15F;
    private static final float POTION_HEAL = 0.7F;
    private final PathfinderMob mob;
    private final BooleanSupplier allowed;
    private ItemStack weapon = ItemStack.EMPTY;
    private ItemStack food = ItemStack.EMPTY;
    private boolean potion;
    private int ticks;
    private int eatTicks;
    private long nextUse;

    public RetreatAndEatGoal(PathfinderMob mob, BooleanSupplier allowed) {
        this.mob = mob;
        this.allowed = allowed;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
    }

    @Override
    public boolean canUse() {
        return mob.level().getGameTime() >= nextUse && allowed.getAsBoolean()
                && mob.getTarget() != null && mob.getHealth() < mob.getMaxHealth() * HEALTH_THRESHOLD;
    }

    @Override
    public boolean canContinueToUse() {
        return mob.isAlive() && (eatTicks < 0 || eatTicks < EAT_TICKS);
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void start() {
        ticks = 0;
        eatTicks = -1;
        nextUse = mob.level().getGameTime() + COOLDOWN;
        potion = mob.getRandom().nextFloat() < POTION_CHANCE;
        food = potion ? PotionContents.createItemStack(Items.POTION, Potions.HEALING) : new ItemStack(mob.getRandom().nextBoolean() ? Items.BREAD : Items.COOKED_MUTTON);
        mob.setSprinting(true);
        runAway();
    }

    @Override
    public void tick() {
        if (eatTicks >= 0) {
            eat();
            return;
        }
        ticks++;
        LivingEntity threat = mob.getTarget();
        boolean safe = threat == null || mob.distanceToSqr(threat) > SAFE_DISTANCE * SAFE_DISTANCE;
        if (safe || ticks >= MAX_RETREAT_TICKS) {
            startEating();
        } else if (mob.getNavigation().isDone()) {
            runAway();
        }
    }

    private void runAway() {
        LivingEntity threat = mob.getTarget();
        Vec3 away = threat != null ? DefaultRandomPos.getPosAway(mob, 16, 7, threat.position()) : null;
        if (away != null) {
            mob.getNavigation().moveTo(away.x, away.y, away.z, SPRINT_SPEED);
        }
    }

    private void startEating() {
        eatTicks = 0;
        mob.setSprinting(false);
        mob.getNavigation().stop();
        weapon = mob.getMainHandItem().copy();
        mob.setItemSlot(EquipmentSlot.MAINHAND, food.copy());
        mob.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
    }

    private void eat() {
        eatTicks++;
        LivingEntity threat = mob.getTarget();
        if (threat != null) {
            mob.getLookControl().setLookAt(threat, 30.0F, 30.0F);
        }
        if (eatTicks % 4 == 0 && mob.level() instanceof ServerLevel level) {
            mob.playSound(potion ? SoundEvents.GENERIC_DRINK : SoundEvents.GENERIC_EAT, 0.6F, 0.9F + mob.getRandom().nextFloat() * 0.2F);
            if (!potion) {
                Vec3 mouth = mob.getEyePosition().add(mob.getLookAngle().scale(0.3D)).subtract(0.0D, 0.15D, 0.0D);
                level.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, food), mouth.x, mouth.y, mouth.z, 4, 0.08D, 0.05D, 0.08D, 0.05D);
            }
        }
        if (eatTicks == EAT_TICKS) {
            mob.playSound(potion ? SoundEvents.BREWING_STAND_BREW : SoundEvents.PLAYER_BURP, 0.6F, potion ? 1.6F : 0.9F);
            mob.heal(mob.getMaxHealth() * (potion ? POTION_HEAL : HEAL_FRACTION));
        }
    }

    @Override
    public void stop() {
        mob.setSprinting(false);
        if (eatTicks >= 0 && mob.isAlive()) {
            mob.setItemSlot(EquipmentSlot.MAINHAND, weapon);
        }
        weapon = ItemStack.EMPTY;
        eatTicks = -1;
    }
}
