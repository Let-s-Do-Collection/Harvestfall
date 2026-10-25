package net.satisfy.harvestfall.core.entity;

import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.windcharge.AbstractWindCharge;
import net.minecraft.world.entity.projectile.windcharge.BreezeWindCharge;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.satisfy.harvestfall.core.registry.EntityTypeRegistry;
import net.satisfy.harvestfall.core.registry.MobEffectRegistry;
import net.satisfy.harvestfall.core.registry.ObjectRegistry;
import org.jetbrains.annotations.NotNull;

public class DustCharge extends BreezeWindCharge {
    private static final int BLIND_DURATION = 20 * 5;
    private static final int CONCUSSED_DURATION = 30;
    private static final double KNOCKBACK = 0.6D;
    private static final double KNOCKBACK_LIFT = 0.25D;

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
            direction = direction.normalize().scale(KNOCKBACK);
            living.setDeltaMovement(living.getDeltaMovement().add(direction.x, KNOCKBACK_LIFT, direction.z));
            living.hurtMarked = true;
        }
        living.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, BLIND_DURATION), this.getOwner());
        living.addEffect(new MobEffectInstance(MobEffectRegistry.holder(MobEffectRegistry.CONCUSSED), CONCUSSED_DURATION), this.getOwner());
    }

    @Override
    protected void explode(@NotNull Vec3 pos) {
        super.explode(pos);
        if (this.level() instanceof ServerLevel server) {
            server.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SAND.defaultBlockState()), pos.x, pos.y, pos.z, 24, 0.6D, 0.4D, 0.6D, 0.1D);
        }
    }

    @Override
    public @NotNull ItemStack getItem() {
        return new ItemStack(ObjectRegistry.DUST_CHARGE.get());
    }
}
