package net.satisfy.harvestfall.core.entity;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.satisfy.harvestfall.core.registry.EntityTypeRegistry;
import net.satisfy.harvestfall.core.registry.MobEffectRegistry;
import net.satisfy.harvestfall.core.registry.ObjectRegistry;
import net.satisfy.harvestfall.core.registry.ParticleTypeRegistry;
import net.satisfy.harvestfall.platform.PlatformHelper;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class ShockedArrow extends AbstractArrow {
    public ShockedArrow(EntityType<? extends ShockedArrow> type, Level level) {
        super(type, level);
    }

    public ShockedArrow(Level level, LivingEntity owner, ItemStack pickup, @Nullable ItemStack weapon) {
        super(EntityTypeRegistry.SHOCKED_ARROW.get(), owner, level, pickup, weapon);
    }

    public ShockedArrow(Level level, double x, double y, double z, ItemStack pickup, @Nullable ItemStack weapon) {
        super(EntityTypeRegistry.SHOCKED_ARROW.get(), x, y, z, level, pickup, weapon);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide() && !this.inGround && this.random.nextInt(2) == 0) {
            this.level().addParticle(ParticleTypeRegistry.ELECTRIC_SPARK.get(), this.getX(), this.getY(), this.getZ(), (this.random.nextDouble() - 0.5D) * 0.05D, 0.02D, (this.random.nextDouble() - 0.5D) * 0.05D);
        }
    }

    @Override
    protected void doPostHurtEffects(@NotNull LivingEntity target) {
        super.doPostHurtEffects(target);
        target.addEffect(new MobEffectInstance(MobEffectRegistry.holder(MobEffectRegistry.SHOCKED), MobEffectRegistry.duration(MobEffectRegistry.SHOCKED, Weaknesses.shockDuration(target, PlatformHelper.getShockedArrowDuration())), 0, false, false, true), this.getEffectSource());
    }

    @Override
    protected @NotNull ItemStack getDefaultPickupItem() {
        return new ItemStack(ObjectRegistry.SHOCKED_ARROW.get());
    }
}
