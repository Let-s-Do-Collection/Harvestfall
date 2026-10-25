package net.satisfy.harvestfall.core.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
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
import net.minecraft.world.phys.HitResult;
import net.satisfy.harvestfall.core.registry.EntityTypeRegistry;
import net.satisfy.harvestfall.core.registry.ObjectRegistry;
import org.jetbrains.annotations.NotNull;

public class ThrownTorch extends ThrowableItemProjectile {
    private static final int BURN_SECONDS = 4;
    private static final float DAMAGE = 1.0F;
    private static final int FIRE_RADIUS = 2;
    private static final int FIRE_ATTEMPTS = 10;
    private static final int FALL_SEARCH = 6;

    public ThrownTorch(EntityType<? extends ThrownTorch> type, Level level) {
        super(type, level);
    }

    public ThrownTorch(Level level, LivingEntity owner) {
        super(EntityTypeRegistry.THROWN_TORCH.get(), owner, level);
    }

    @Override
    protected @NotNull Item getDefaultItem() {
        return ObjectRegistry.TORCH.get();
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            this.level().addParticle(ParticleTypes.FLAME, this.getX(), this.getY() + 0.1D, this.getZ(), 0.0D, 0.0D, 0.0D);
            if (this.random.nextInt(2) == 0) {
                this.level().addParticle(ParticleTypes.SMOKE, this.getX(), this.getY() + 0.1D, this.getZ(), 0.0D, 0.01D, 0.0D);
            }
        } else if (this.isInWater()) {
            this.level().playSound(null, this.blockPosition(), SoundEvents.FIRE_EXTINGUISH, SoundSource.NEUTRAL, 0.6F, 1.4F);
            this.spawnAtLocation(this.getItem());
            this.discard();
        }
    }

    @Override
    protected void onHitEntity(@NotNull EntityHitResult result) {
        super.onHitEntity(result);
        Entity target = result.getEntity();
        if (!target.fireImmune()) {
            target.igniteForSeconds(BURN_SECONDS);
        }
        target.hurt(this.damageSources().thrown(this, this.getOwner()), DAMAGE);
    }

    @Override
    protected void onHit(@NotNull HitResult result) {
        super.onHit(result);
        if (!(this.level() instanceof ServerLevel level) || this.isRemoved()) {
            return;
        }
        BlockPos start = result instanceof BlockHitResult blockHit ? blockHit.getBlockPos().relative(blockHit.getDirection()) : this.blockPosition();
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
