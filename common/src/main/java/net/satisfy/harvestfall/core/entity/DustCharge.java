package net.satisfy.harvestfall.core.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.windcharge.AbstractWindCharge;
import net.minecraft.world.entity.projectile.windcharge.BreezeWindCharge;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.SimpleExplosionDamageCalculator;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.satisfy.harvestfall.core.registry.EntityTypeRegistry;
import net.satisfy.harvestfall.core.registry.MobEffectRegistry;
import net.satisfy.harvestfall.core.registry.ObjectRegistry;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;
import java.util.function.Function;

public class DustCharge extends BreezeWindCharge {
    private static final int BLIND_DURATION = 20 * 5;
    private static final int CONCUSSED_DURATION = 30;
    private static final double KNOCKBACK = 0.6D;
    private static final double KNOCKBACK_LIFT = 0.25D;
    private static final double DEVIL_KNOCKBACK = 0.25D;
    private static final double DEVIL_KNOCKBACK_LIFT = 0.1D;
    private static final float DEVIL_BURST_RADIUS = 2.0F;
    private static final int GROUND_SEARCH = 3;
    private static final int BREAK_PARTICLES = 90;
    private static final ExplosionDamageCalculator DEVIL_BURST = new SimpleExplosionDamageCalculator(true, false, Optional.of(0.5F), BuiltInRegistries.BLOCK.getTag(BlockTags.BLOCKS_WIND_CHARGE_EXPLOSIONS).map(Function.identity()));

    public DustCharge(EntityType<? extends AbstractWindCharge> type, Level level) {
        super(type, level);
    }

    public DustCharge(Player owner, Level level) {
        this(EntityTypeRegistry.DUST_CHARGE.get(), level);
        this.setOwner(owner);
        this.setPos(owner.getX(), owner.getEyeY(), owner.getZ());
    }

    public DustCharge(DustDevil owner, Level level) {
        this(EntityTypeRegistry.DUST_CHARGE.get(), level);
        this.setOwner(owner);
        this.setPos(owner.getX(), owner.getSnoutY(), owner.getZ());
    }

    @Override
    protected void onHitEntity(@NotNull EntityHitResult result) {
        super.onHitEntity(result);
        if (this.level().isClientSide || !(result.getEntity() instanceof LivingEntity living) || living == this.getOwner()) {
            return;
        }
        Vec3 direction = new Vec3(this.getDeltaMovement().x, 0.0D, this.getDeltaMovement().z);
        if (direction.lengthSqr() < 1.0E-4D) {
            direction = living.position().subtract(this.position()).multiply(1.0D, 0.0D, 1.0D);
        }
        if (direction.lengthSqr() > 1.0E-4D) {
            boolean devil = this.getOwner() instanceof DustDevil;
            direction = direction.normalize().scale(devil ? DEVIL_KNOCKBACK : KNOCKBACK);
            living.setDeltaMovement(living.getDeltaMovement().add(direction.x, devil ? DEVIL_KNOCKBACK_LIFT : KNOCKBACK_LIFT, direction.z));
            living.hurtMarked = true;
        }
        living.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, DifficultyScale.duration(this.level(), BLIND_DURATION, 0.6D, 1.4D)), this.getOwner());
        living.addEffect(new MobEffectInstance(MobEffectRegistry.holder(MobEffectRegistry.CONCUSSED), MobEffectRegistry.duration(MobEffectRegistry.CONCUSSED, DifficultyScale.duration(this.level(), CONCUSSED_DURATION, 0.6D, 1.4D)), 0, false, false, true), this.getOwner());
    }

    @Override
    protected void explode(@NotNull Vec3 pos) {
        if (this.getOwner() instanceof DustDevil) {
            BlockPos ground = this.ground(pos);
            BlockParticleOption dust = new BlockParticleOption(ParticleTypes.BLOCK, ground == null ? Blocks.SAND.defaultBlockState() : this.level().getBlockState(ground));
            this.level().explode(this, null, DEVIL_BURST, pos.x(), pos.y(), pos.z(), DEVIL_BURST_RADIUS, false, Level.ExplosionInteraction.TRIGGER, dust, dust, SoundEvents.BREEZE_WIND_CHARGE_BURST);
            if (ground != null && this.level() instanceof ServerLevel server) {
                for (int i = 0; i < BREAK_PARTICLES; i++) {
                    double angle = server.random.nextDouble() * Math.PI * 2.0D;
                    double spread = 0.15D + server.random.nextDouble() * 0.25D;
                    server.sendParticles(dust, pos.x, ground.getY() + 1.05D, pos.z, 0, Math.cos(angle) * spread, 0.5D + server.random.nextDouble() * 0.4D, Math.sin(angle) * spread, 1.0D);
                }
            }
            return;
        }
        super.explode(pos);
        if (this.level() instanceof ServerLevel server) {
            server.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SAND.defaultBlockState()), pos.x, pos.y, pos.z, 24, 0.6D, 0.4D, 0.6D, 0.1D);
        }
    }

    private BlockPos ground(Vec3 pos) {
        BlockPos.MutableBlockPos cursor = BlockPos.containing(pos).mutable();
        for (int i = 0; i <= GROUND_SEARCH; i++) {
            if (!this.level().getBlockState(cursor).isAir()) {
                return cursor.immutable();
            }
            cursor.move(0, -1, 0);
        }
        return null;
    }

    @Override
    public @NotNull ItemStack getItem() {
        return new ItemStack(ObjectRegistry.DUST_CHARGE.get());
    }
}
