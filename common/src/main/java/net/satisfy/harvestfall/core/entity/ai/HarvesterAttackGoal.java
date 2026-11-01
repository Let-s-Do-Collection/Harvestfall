package net.satisfy.harvestfall.core.entity.ai;

import net.satisfy.harvestfall.platform.PlatformHelper;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.satisfy.harvestfall.Harvestfall;
import net.satisfy.harvestfall.core.entity.Harvester;
import net.satisfy.harvestfall.core.registry.MobEffectRegistry;
import net.satisfy.harvestfall.core.registry.SoundEventRegistry;

import java.util.EnumSet;

public class HarvesterAttackGoal extends Goal {
    public static final ResourceKey<DamageType> KICK_DAMAGE = ResourceKey.create(Registries.DAMAGE_TYPE, Harvestfall.identifier("harvester_kick"));
    private static final double CRITICAL_PUSH = 0.25D;
    private static final double KICK_PUSH = 0.75D;
    private static final int KICK_SLOW = 20 * 4;
    private static final int COOLDOWN = 25;
    private static final int FRENZY_COOLDOWN = 18;
    private static final int LOST_TIMEOUT = 100;
    private static final double REACH = 3.2D;
    private static final double SPEED = 1.0D;
    private static final double WINDUP_SPEED = 0.6D;
    private static final double REACH_GRACE = 1.5D;
    private static final double LUNGE = 0.4D;
    private final Harvester harvester;
    private byte action;
    private int ticks;
    private int cooldown;
    private int repath;
    private int lost;

    public HarvesterAttackGoal(Harvester harvester) {
        this.harvester = harvester;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        LivingEntity target = harvester.getTarget();
        return target != null && target.isAlive() && !harvester.isRemains();
    }

    @Override
    public boolean canContinueToUse() {
        LivingEntity target = harvester.getTarget();
        if (action != Harvester.ACTION_NONE) {
            return true;
        }
        return target != null && target.isAlive() && !(target instanceof Player player && (player.isCreative() || player.isSpectator()));
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void start() {
        action = Harvester.ACTION_NONE;
        cooldown = 10;
        repath = 0;
        lost = 0;
    }

    @Override
    public void stop() {
        if (harvester.getAction() != Harvester.ACTION_HARVEST) {
            harvester.setAction(Harvester.ACTION_NONE);
        }
        action = Harvester.ACTION_NONE;
        harvester.getNavigation().stop();
    }

    @Override
    public void tick() {
        LivingEntity target = harvester.getTarget();
        if (action != Harvester.ACTION_NONE) {
            tickAction(target);
            return;
        }
        if (target == null) {
            return;
        }
        harvester.getLookControl().setLookAt(target, 30.0F, 30.0F);
        if (cooldown > 0) {
            cooldown--;
        }
        boolean inReach = inReach(target);
        if (inReach && cooldown == 0 && harvester.getSensing().hasLineOfSight(target)) {
            begin();
            return;
        }
        if (!inReach && --repath <= 0) {
            repath = 10;
            harvester.getNavigation().moveTo(target, SPEED);
        }
        if (!inReach && harvester.isFieldBound() && !Harvester.isField(target.blockPosition())) {
            if (++lost > LOST_TIMEOUT) {
                harvester.setTarget(null);
            }
        } else {
            lost = 0;
        }
    }

    private boolean inReach(LivingEntity target) {
        return inReach(target, 0.0D);
    }

    private boolean inReach(LivingEntity target, double grace) {
        double reach = REACH + grace + target.getBbWidth() * 0.5D;
        return harvester.distanceToSqr(target) <= reach * reach;
    }

    private void begin() {
        float roll = harvester.getRandom().nextFloat();
        action = roll < 0.2F ? Harvester.ACTION_KICK : roll < 0.45F ? Harvester.ACTION_CRITICAL : Harvester.ACTION_ATTACK;
        ticks = 0;
        harvester.getNavigation().stop();
        harvester.setAction(action);
        if (action == Harvester.ACTION_CRITICAL) {
            harvester.playSound(SoundEventRegistry.HARVESTER_CRITICAL.get(), 1.2F, 1.0F);
        } else {
            harvester.playSound(SoundEventRegistry.HARVESTER_ATTACK.get(), 1.2F, action == Harvester.ACTION_KICK ? 1.15F : 1.0F);
        }
    }

    private void tickAction(LivingEntity target) {
        ticks++;
        if (target != null) {
            harvester.getLookControl().setLookAt(target, 30.0F, 30.0F);
            if (ticks < hitTick(action) && !inReach(target, 0.0D)) {
                harvester.getNavigation().moveTo(target, WINDUP_SPEED);
            } else {
                harvester.getNavigation().stop();
            }
            if (ticks == hitTick(action) && target.isAlive() && inReach(target, REACH_GRACE)) {
                lunge(target);
                hit(target);
            }
        } else {
            harvester.getNavigation().stop();
        }
        if (ticks >= length(action)) {
            action = Harvester.ACTION_NONE;
            harvester.setAction(Harvester.ACTION_NONE);
            cooldown = harvester.isFrenzied() ? FRENZY_COOLDOWN : COOLDOWN;
        }
    }

    private void hit(LivingEntity target) {
        switch (action) {
            case Harvester.ACTION_CRITICAL -> {
                if (target.hurt(harvester.damageSources().mobAttack(harvester), PlatformHelper.getHarvesterCriticalDamage())) {
                    push(target, CRITICAL_PUSH, 0.3D);
                }
            }
            case Harvester.ACTION_KICK -> {
                DamageSource source = new DamageSource(harvester.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(KICK_DAMAGE), harvester);
                if (target.hurt(source, PlatformHelper.getHarvesterKickDamage())) {
                    push(target, KICK_PUSH, 0.45D);
                    target.addEffect(new MobEffectInstance(MobEffectRegistry.holder(MobEffectRegistry.STAGGERED), MobEffectRegistry.duration(MobEffectRegistry.STAGGERED, KICK_SLOW), 0, false, false, true), harvester);
                }
            }
            default -> harvester.doHurtTarget(target);
        }
    }

    private void lunge(LivingEntity target) {
        if (!harvester.onGround()) {
            return;
        }
        Vec3 direction = new Vec3(target.getX() - harvester.getX(), 0.0D, target.getZ() - harvester.getZ());
        if (direction.lengthSqr() < 1.0E-4D) {
            return;
        }
        direction = direction.normalize();
        harvester.setDeltaMovement(harvester.getDeltaMovement().add(direction.x * LUNGE, 0.05D, direction.z * LUNGE));
    }

    private void push(LivingEntity target, double strength, double lift) {
        Vec3 direction = new Vec3(target.getX() - harvester.getX(), 0.0D, target.getZ() - harvester.getZ());
        direction = direction.lengthSqr() < 1.0E-4D ? harvester.getLookAngle().multiply(1.0D, 0.0D, 1.0D).normalize() : direction.normalize();
        double resistance = 1.0D - target.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE);
        target.setDeltaMovement(direction.x * strength * resistance, lift, direction.z * strength * resistance);
        target.hasImpulse = true;
        target.hurtMarked = true;
    }

    public static int length(byte action) {
        return switch (action) {
            case Harvester.ACTION_ATTACK -> 30;
            case Harvester.ACTION_CRITICAL -> 20;
            case Harvester.ACTION_KICK -> 25;
            default -> 0;
        };
    }

    public static int hitTick(byte action) {
        return switch (action) {
            case Harvester.ACTION_ATTACK -> 20;
            case Harvester.ACTION_CRITICAL -> 15;
            case Harvester.ACTION_KICK -> 15;
            default -> -1;
        };
    }
}
