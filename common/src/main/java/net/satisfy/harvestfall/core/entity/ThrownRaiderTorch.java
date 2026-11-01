package net.satisfy.harvestfall.core.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.satisfy.harvestfall.core.registry.EntityTypeRegistry;
import net.satisfy.harvestfall.core.registry.ObjectRegistry;
import org.jetbrains.annotations.NotNull;

public class ThrownRaiderTorch extends ThrowableItemProjectile {
    private static final int BURN_SECONDS = 4;
    private static final float DAMAGE = 1.0F;
    private static final int FIRE_RADIUS = 2;
    private static final int FIRE_ATTEMPTS = 10;
    private static final int FALL_SEARCH = 6;
    private static final int MAX_BOUNCES = 8;
    private static final int MAX_AGE = 200;
    private static final double SETTLE_SPEED = 0.08D;
    private static final double WALL_BOUNCE = 0.4D;
    private static final double WALL_FRICTION = 0.6D;
    private static final double GROUND_BOUNCE = 0.35D;
    private static final double GROUND_FRICTION = 0.7D;
    private static final double ENTITY_BOUNCE = 0.25D;
    private static final double TRAIL_START = 1.5D;

    private int bounces;
    private int lastHitEntity = -1;
    private Vec3 origin;
    private boolean trailing;

    public ThrownRaiderTorch(EntityType<? extends ThrownRaiderTorch> type, Level level) {
        super(type, level);
    }

    public ThrownRaiderTorch(Level level, LivingEntity owner) {
        super(EntityTypeRegistry.THROWN_RAIDER_TORCH.get(), owner, level);
    }

    @Override
    protected @NotNull Item getDefaultItem() {
        return ObjectRegistry.RAIDER_TORCH.get();
    }

    @Override
    public void tick() {
        super.tick();
        if (this.isRemoved()) {
            return;
        }
        if (this.level().isClientSide()) {
            this.trail();
            return;
        }
        if (this.isInWater()) {
            this.douse();
            return;
        }
        if (this.tickCount > MAX_AGE) {
            this.settle();
        }
    }

    private void trail() {
        if (this.origin == null) {
            this.origin = new Vec3(this.xo, this.yo, this.zo);
        }
        if (!this.trailing) {
            if (this.position().distanceToSqr(this.origin) < TRAIL_START * TRAIL_START) {
                return;
            }
            this.trailing = true;
        }
        Level level = this.level();
        boolean raining = level.isRainingAt(this.blockPosition());
        Vec3 motion = this.getDeltaMovement();
        double speed = motion.length();
        int flames = raining ? (this.random.nextInt(3) == 0 ? 1 : 0) : 1 + Mth.floor(speed * 6.0D);
        for (int i = 0; i < flames; i++) {
            double t = this.random.nextDouble();
            double x = Mth.lerp(t, this.xo, this.getX());
            double y = Mth.lerp(t, this.yo, this.getY()) + 0.1D;
            double z = Mth.lerp(t, this.zo, this.getZ());
            level.addParticle(ParticleTypes.FLAME, x, y, z, -motion.x * 0.05D, 0.01D, -motion.z * 0.05D);
        }
        int smoke = raining ? 2 : this.random.nextInt(2);
        for (int i = 0; i < smoke; i++) {
            level.addParticle(raining ? ParticleTypes.LARGE_SMOKE : ParticleTypes.SMOKE, this.getX(), this.getY() + 0.1D, this.getZ(), 0.0D, raining ? 0.03D : 0.01D, 0.0D);
        }
        if (!raining && this.random.nextFloat() < 0.12F + speed * 0.2F) {
            level.addParticle(ParticleTypes.LAVA, this.getX(), this.getY() + 0.1D, this.getZ(), 0.0D, 0.0D, 0.0D);
        }
        if (raining && this.random.nextInt(12) == 0) {
            level.playLocalSound(this.getX(), this.getY(), this.getZ(), SoundEvents.FIRE_EXTINGUISH, SoundSource.NEUTRAL, 0.15F, 1.8F + this.random.nextFloat() * 0.4F, false);
        }
    }

    @Override
    protected boolean canHitEntity(@NotNull Entity target) {
        return target.getId() != this.lastHitEntity && target != this.getOwner() && super.canHitEntity(target);
    }

    @Override
    protected void onHitEntity(@NotNull EntityHitResult result) {
        super.onHitEntity(result);
        Entity target = result.getEntity();
        this.lastHitEntity = target.getId();
        if (!this.level().isClientSide()) {
            if (!target.fireImmune()) {
                target.igniteForSeconds(BURN_SECONDS);
            }
            target.hurt(this.damageSources().thrown(this, this.getOwner()), DAMAGE);
        }
        Vec3 motion = this.getDeltaMovement();
        this.setDeltaMovement(-motion.x * ENTITY_BOUNCE, Math.max(0.1D, Math.abs(motion.y) * ENTITY_BOUNCE), -motion.z * ENTITY_BOUNCE);
        this.impact(motion.length());
    }

    @Override
    protected void onHitBlock(@NotNull BlockHitResult result) {
        super.onHitBlock(result);
        Direction face = result.getDirection();
        Vec3 motion = this.getDeltaMovement();
        this.bounces++;
        boolean ground = face == Direction.UP;
        if (ground && motion.horizontalDistance() < SETTLE_SPEED && Math.abs(motion.y) < 0.3D || this.bounces > MAX_BOUNCES) {
            if (!this.level().isClientSide()) {
                this.setPos(result.getLocation());
                this.settle();
            } else {
                this.setDeltaMovement(Vec3.ZERO);
            }
            return;
        }
        Vec3 bounced = switch (face.getAxis()) {
            case X -> new Vec3(-motion.x * WALL_BOUNCE, motion.y * WALL_FRICTION, motion.z * WALL_FRICTION);
            case Z -> new Vec3(motion.x * WALL_FRICTION, motion.y * WALL_FRICTION, -motion.z * WALL_BOUNCE);
            case Y -> ground
                    ? new Vec3(motion.x * GROUND_FRICTION, -motion.y * GROUND_BOUNCE, motion.z * GROUND_FRICTION)
                    : new Vec3(motion.x * WALL_FRICTION, -motion.y * WALL_BOUNCE, motion.z * WALL_FRICTION);
        };
        Vec3 normal = Vec3.atLowerCornerOf(face.getNormal());
        this.setPos(result.getLocation().add(normal.scale(0.05D)));
        this.setDeltaMovement(bounced);
        this.impact(motion.length());
    }

    private void impact(double strength) {
        if (!(this.level() instanceof ServerLevel level) || strength < 0.1D) {
            return;
        }
        int sparks = Mth.clamp(Mth.floor(strength * 12.0D), 2, 10);
        level.sendParticles(ParticleTypes.FLAME, this.getX(), this.getY() + 0.1D, this.getZ(), sparks, 0.1D, 0.05D, 0.1D, 0.04D);
        level.sendParticles(ParticleTypes.LAVA, this.getX(), this.getY() + 0.1D, this.getZ(), Math.max(1, sparks / 4), 0.05D, 0.05D, 0.05D, 0.0D);
        float volume = (float) Math.min(1.0D, 0.3D + strength);
        level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.CAMPFIRE_CRACKLE, SoundSource.NEUTRAL, volume, 0.9F + this.random.nextFloat() * 0.4F);
        level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.WOOD_HIT, SoundSource.NEUTRAL, volume * 0.6F, 1.2F + this.random.nextFloat() * 0.3F);
    }

    private void douse() {
        if (this.level() instanceof ServerLevel level) {
            level.playSound(null, this.blockPosition(), SoundEvents.FIRE_EXTINGUISH, SoundSource.NEUTRAL, 0.6F, 1.4F);
            level.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 0.2D, this.getZ(), 6, 0.1D, 0.05D, 0.1D, 0.03D);
            level.sendParticles(ParticleTypes.BUBBLE, this.getX(), this.getY(), this.getZ(), 8, 0.15D, 0.1D, 0.15D, 0.05D);
        }
        this.spawnAtLocation(this.getItem());
        this.discard();
    }

    private void settle() {
        if (!(this.level() instanceof ServerLevel level)) {
            return;
        }
        BlockPos start = this.blockPosition();
        BlockPos landed = land(level, start);
        if (landed == null) {
            this.spawnAtLocation(this.getItem());
        }
        level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.FIRECHARGE_USE, SoundSource.NEUTRAL, 0.8F, 1.2F);
        if (canSpreadFire(level)) {
            spreadFire(level, landed != null ? landed : start);
        }
        this.discard();
    }

    private BlockPos land(ServerLevel level, BlockPos start) {
        BlockState torch = ObjectRegistry.DROPPED_RAIDER_TORCH.get().defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, Direction.fromYRot(this.getYRot()));
        BlockPos pos = start;
        for (int i = 0; i < FALL_SEARCH && pos.getY() > level.getMinBuildHeight(); i++) {
            BlockState state = level.getBlockState(pos);
            if (!state.canBeReplaced() || !state.getFluidState().isEmpty()) {
                return null;
            }
            if (torch.canSurvive(level, pos)) {
                level.setBlockAndUpdate(pos, torch);
                return pos;
            }
            pos = pos.below();
        }
        return null;
    }

    private boolean canSpreadFire(ServerLevel level) {
        return this.getOwner() instanceof Player || level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING);
    }

    private void spreadFire(ServerLevel level, BlockPos center) {
        RandomSource random = level.getRandom();
        for (int i = 0; i < FIRE_ATTEMPTS; i++) {
            BlockPos pos = center.offset(random.nextInt(FIRE_RADIUS * 2 + 1) - FIRE_RADIUS, random.nextInt(3) - 1, random.nextInt(FIRE_RADIUS * 2 + 1) - FIRE_RADIUS);
            if (level.getBlockState(pos).isAir() && BaseFireBlock.canBePlacedAt(level, pos, Direction.UP)) {
                level.setBlockAndUpdate(pos, BaseFireBlock.getState(level, pos));
            }
        }
    }
}
