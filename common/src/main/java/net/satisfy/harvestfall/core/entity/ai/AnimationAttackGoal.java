package net.satisfy.harvestfall.core.entity.ai;

import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.satisfy.foundation.entity.ai.AttackAnimationMob;
import org.jetbrains.annotations.Nullable;

public class AnimationAttackGoal extends MeleeAttackGoal {
    public static final byte FEINT_EVENT = 71;
    public static final int FEINT_TICKS = 10;
    private static final int TIMEOUT = 20 * 3;
    private static final double BASE_REACH = 0.83D;
    private static final double REACH_GRACE = 1.5D;
    private static final double FRONT_DOT = 0.2D;
    private static final double LUNGE = 0.45D;
    private static final double CONTACT = 0.3D;
    private static final double ORBIT = 2.4D;
    private static final double LEAVE_ORBIT = 6.5D;
    private static final int MIN_CIRCLE = 6;
    private static final int MAX_CIRCLE = 20;
    private static final int BLOCK_BONUS = 15;
    private static final int RETREAT_TICKS = 8;
    private static final int MAX_WAIT = 30;
    private static final int DASH_TIMEOUT = 40;
    private static final float FEINT_CHANCE = 0.15F;
    private static final float SIDESTEP_CHANCE = 0.2F;
    private static final double DASH_SPEED = 1.35D;
    private static final double ZIGZAG = 0.1D;
    private static final double ALLY_RANGE = 6.0D;
    private static final double CRAMPED_GAP = 1.0D;

    private enum Phase {
        APPROACH, CIRCLE, DASH, ATTACK, RETREAT
    }

    private final PathfinderMob attacker;
    private final AttackAnimationMob animated;
    private final double speed;
    private final int attackDelay;
    private final int attackTick;
    private Phase phase = Phase.APPROACH;
    private int phaseTicks;
    private int circleTime;
    private boolean blockWait;
    private float strafe = 1.0F;
    private boolean feinting;
    private int counter;
    private int timeout;

    public <T extends PathfinderMob & AttackAnimationMob> AnimationAttackGoal(T mob, double speedModifier, boolean followingTargetEvenIfNotSeen, int attackDelay, int attackTick) {
        super(mob, speedModifier, followingTargetEvenIfNotSeen);
        this.attacker = mob;
        this.animated = mob;
        this.speed = speedModifier;
        this.attackDelay = attackDelay;
        this.attackTick = attackTick;
    }

    @Override
    public void start() {
        super.start();
        this.timeout = 0;
        this.counter = 0;
        this.setPhase(Phase.APPROACH);
    }

    @Override
    public boolean canContinueToUse() {
        return this.counter != 0 || super.canContinueToUse() && this.timeout < TIMEOUT;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        LivingEntity target = this.attacker.getTarget();
        if (target == null) {
            this.counter = 0;
            this.animated.setAttacking(false);
            return;
        }
        this.attacker.getLookControl().setLookAt(target, 30.0F, 30.0F);
        double distance = horizontalDistance(target);
        float skill = skill();
        boolean sees = this.attacker.getSensing().hasLineOfSight(target);
        this.timeout = sees || this.phase == Phase.ATTACK ? 0 : this.timeout + 1;
        this.phaseTicks++;
        this.dodgeHit(skill);

        switch (this.phase) {
            case APPROACH -> {
                if (distance <= ORBIT + 0.5D && sees) {
                    if (this.cramped()) {
                        this.feinting = false;
                        this.setPhase(Phase.DASH);
                    } else {
                        this.enterCircle(target, skill, MIN_CIRCLE, MAX_CIRCLE);
                    }
                } else {
                    this.chase(target, this.speed);
                    this.zigzag(target, skill);
                }
            }
            case CIRCLE -> {
                if (distance > LEAVE_ORBIT || !sees) {
                    this.setPhase(Phase.APPROACH);
                    break;
                }
                if (this.cramped()) {
                    this.setPhase(Phase.DASH);
                    break;
                }
                this.attacker.getNavigation().stop();
                this.attacker.lookAt(target, 30.0F, 30.0F);
                float forward = (float) Mth.clamp((distance - ORBIT) * 0.5D, -0.5D, 0.5D);
                this.attacker.getMoveControl().strafe(forward, this.strafe * 0.3F);
                if (this.phaseTicks % 20 == 0) {
                    this.strafe = this.flankDirection(target);
                }
                if (--this.circleTime <= 0) {
                    if (target.isBlocking() && !this.blockWait && this.attacker.getRandom().nextFloat() < 0.6F) {
                        this.blockWait = true;
                        this.circleTime = BLOCK_BONUS;
                        this.strafe = -this.strafe;
                    } else {
                        this.feinting = this.attacker.getRandom().nextFloat() < FEINT_CHANCE * skill;
                        this.setPhase(Phase.DASH);
                    }
                }
            }
            case DASH -> {
                if (this.attacker.isWithinMeleeAttackRange(target)) {
                    if (this.feinting) {
                        this.attacker.level().broadcastEntityEvent(this.attacker, FEINT_EVENT);
                        this.setPhase(Phase.RETREAT);
                    } else {
                        this.counter = 1;
                        this.attacker.getNavigation().stop();
                        this.attacker.setDeltaMovement(this.attacker.getDeltaMovement().multiply(0.3D, 1.0D, 0.3D));
                        this.setPhase(Phase.ATTACK);
                    }
                } else if (this.phaseTicks > DASH_TIMEOUT) {
                    this.setPhase(Phase.APPROACH);
                } else {
                    this.chase(target, this.speed * DASH_SPEED);
                    this.zigzag(target, skill);
                }
            }
            case ATTACK -> {
                if (!this.attacker.isWithinMeleeAttackRange(target)) {
                    this.chase(target, this.speed * 0.6D);
                } else {
                    this.attacker.getNavigation().stop();
                }
                this.counter++;
                if (this.counter == this.attackTick) {
                    this.strike(target);
                }
                if (this.counter >= this.attackDelay) {
                    this.counter = 0;
                    this.setPhase(Phase.RETREAT);
                }
            }
            case RETREAT -> {
                this.attacker.getNavigation().stop();
                this.attacker.lookAt(target, 30.0F, 30.0F);
                boolean cramped = this.cramped();
                this.attacker.getMoveControl().strafe(cramped ? -0.4F : -0.7F, cramped ? 0.0F : this.strafe * 0.3F);
                if (this.phaseTicks >= RETREAT_TICKS) {
                    if (cramped) {
                        this.setPhase(Phase.APPROACH);
                    } else {
                        this.enterCircle(target, skill, MIN_CIRCLE / 2, MAX_CIRCLE / 2);
                    }
                }
            }
        }
        this.animated.setAttacking(this.counter != 0);
    }

    @Override
    public void stop() {
        this.animated.setAttacking(false);
        this.counter = 0;
        this.attacker.getMoveControl().strafe(0.0F, 0.0F);
        super.stop();
    }

    private void setPhase(Phase phase) {
        this.attacker.setXxa(0.0F);
        this.phase = phase;
        this.phaseTicks = 0;
    }

    private void enterCircle(LivingEntity target, float skill, int min, int max) {
        this.setPhase(Phase.CIRCLE);
        this.blockWait = false;
        RandomSource random = this.attacker.getRandom();
        this.circleTime = Mth.clamp(Math.round((min + random.nextInt(max - min + 1)) / Math.max(0.5F, skill)), 3, MAX_WAIT);
        this.strafe = this.flankDirection(target);
    }

    private void chase(LivingEntity target, double speed) {
        if (this.phaseTicks % 5 == 0 || this.attacker.getNavigation().isDone()) {
            this.attacker.getNavigation().moveTo(target, speed);
        }
    }

    private void dodgeHit(float skill) {
        if (this.phase == Phase.ATTACK || this.attacker.hurtTime != this.attacker.hurtDuration || this.attacker.hurtTime <= 0 || !this.attacker.onGround()) {
            return;
        }
        RandomSource random = this.attacker.getRandom();
        if (random.nextFloat() >= SIDESTEP_CHANCE * skill || this.cramped()) {
            return;
        }
        Vec3 left = left(this.attacker);
        float side = random.nextBoolean() ? 1.0F : -1.0F;
        Vec3 back = Vec3.directionFromRotation(0.0F, this.attacker.getYRot()).scale(-0.1D);
        this.attacker.setDeltaMovement(this.attacker.getDeltaMovement().add(left.x * 0.15D * side + back.x, 0.08D, left.z * 0.15D * side + back.z));
        this.strafe = side;
        if (this.phase == Phase.APPROACH || this.phase == Phase.DASH) {
            this.setPhase(Phase.CIRCLE);
            this.circleTime = MIN_CIRCLE;
        }
    }

    private void zigzag(LivingEntity target, float skill) {
        if (!isAimingAt(target, this.attacker) || !this.attacker.onGround() || this.phaseTicks % 6 != 0 || this.cramped()) {
            return;
        }
        float side = (this.phaseTicks / 6) % 2 == 0 ? 1.0F : -1.0F;
        Vec3 left = left(this.attacker);
        double push = ZIGZAG * Math.min(1.5F, skill);
        this.attacker.setDeltaMovement(this.attacker.getDeltaMovement().add(left.x * push * side, 0.0D, left.z * push * side));
    }

    private boolean cramped() {
        Vec3 left = left(this.attacker);
        return this.blocked(left) || this.blocked(left.scale(-1.0D));
    }

    private boolean blocked(Vec3 side) {
        AABB box = this.attacker.getBoundingBox().move(side.x * CRAMPED_GAP, 0.0D, side.z * CRAMPED_GAP).deflate(0.05D, 0.0D, 0.05D).move(0.0D, 0.6D, 0.0D);
        return !this.attacker.level().noCollision(this.attacker, box);
    }

    private float flankDirection(LivingEntity target) {
        Vec3 left = left(this.attacker);
        Vec3 here = this.attacker.position();
        Vec3 goLeft = here.add(left);
        Vec3 goRight = here.subtract(left);
        Mob ally = this.allyNear(target);
        if (ally != null && behindness(target, ally.position()) > 0.5D) {
            return goLeft.distanceToSqr(ally.position()) > goRight.distanceToSqr(ally.position()) ? 1.0F : -1.0F;
        }
        return behindness(target, goLeft) >= behindness(target, goRight) ? 1.0F : -1.0F;
    }

    @Nullable
    private Mob allyNear(LivingEntity target) {
        for (Mob other : this.attacker.level().getEntitiesOfClass(Mob.class, target.getBoundingBox().inflate(ALLY_RANGE), mob -> mob != this.attacker && mob.isAlive() && mob.getTarget() == target && mob instanceof AttackAnimationMob)) {
            return other;
        }
        return null;
    }

    private void strike(LivingEntity target) {
        if (!target.isAlive()) {
            return;
        }
        Vec3 toTarget = new Vec3(target.getX() - this.attacker.getX(), 0.0D, target.getZ() - this.attacker.getZ());
        double reach = (this.attacker.getBbWidth() + target.getBbWidth()) * 0.5D + BASE_REACH + REACH_GRACE;
        if (toTarget.lengthSqr() > reach * reach) {
            return;
        }
        Vec3 direction = toTarget.lengthSqr() < 1.0E-4D ? Vec3.ZERO : toTarget.normalize();
        Vec3 facing = Vec3.directionFromRotation(0.0F, this.attacker.getYRot());
        if (direction != Vec3.ZERO && direction.dot(facing) < FRONT_DOT) {
            return;
        }
        double gap = Math.sqrt(toTarget.lengthSqr()) - (this.attacker.getBbWidth() + target.getBbWidth()) * 0.5D - CONTACT;
        double lunge = Mth.clamp(gap * 0.4D, 0.0D, LUNGE);
        if (this.attacker.onGround() && lunge > 0.0D) {
            this.attacker.setDeltaMovement(this.attacker.getDeltaMovement().add(direction.x * lunge, 0.05D, direction.z * lunge));
        }
        this.animated.performAttack(target);
    }

    private float skill() {
        return switch (this.attacker.level().getDifficulty()) {
            case PEACEFUL -> 0.0F;
            case EASY -> 0.5F;
            case NORMAL -> 1.0F;
            case HARD -> 1.5F;
        };
    }

    private double horizontalDistance(LivingEntity target) {
        double dx = target.getX() - this.attacker.getX();
        double dz = target.getZ() - this.attacker.getZ();
        return Math.sqrt(dx * dx + dz * dz);
    }

    private static Vec3 left(LivingEntity entity) {
        Vec3 facing = Vec3.directionFromRotation(0.0F, entity.getYRot());
        return new Vec3(facing.z, 0.0D, -facing.x);
    }

    private static double behindness(LivingEntity target, Vec3 position) {
        Vec3 toPosition = new Vec3(position.x - target.getX(), 0.0D, position.z - target.getZ());
        if (toPosition.lengthSqr() < 1.0E-4D) {
            return 0.0D;
        }
        Vec3 look = Vec3.directionFromRotation(0.0F, target.getYHeadRot());
        return -look.dot(toPosition.normalize());
    }

    private static boolean isAimingAt(LivingEntity shooter, LivingEntity victim) {
        ItemStack using = shooter.getUseItem();
        boolean drawing = shooter.isUsingItem() && (using.getItem() instanceof BowItem || using.getItem() instanceof CrossbowItem);
        boolean loaded = CrossbowItem.isCharged(shooter.getMainHandItem()) || CrossbowItem.isCharged(shooter.getOffhandItem());
        if (!drawing && !loaded) {
            return false;
        }
        Vec3 toVictim = victim.position().subtract(shooter.position()).normalize();
        return shooter.getViewVector(1.0F).dot(toVictim) > 0.85D;
    }
}
