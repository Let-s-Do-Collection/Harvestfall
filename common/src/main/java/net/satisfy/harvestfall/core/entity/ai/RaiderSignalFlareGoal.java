package net.satisfy.harvestfall.core.entity.ai;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.satisfy.harvestfall.core.entity.Raider;
import net.satisfy.harvestfall.core.entity.SignalFlare;
import net.satisfy.harvestfall.core.registry.ObjectRegistry;
import net.satisfy.harvestfall.core.world.spawner.RaiderSpawner;

import java.util.EnumSet;

public class RaiderSignalFlareGoal extends Goal {
    private static final float HEALTH_THRESHOLD = 0.35F;
    private static final int LOAD_TICK = 12;
    private static final int COCK_TICK = 22;
    private static final int LAUNCH_TICK = 34;
    private static final int LENGTH = 44;
    private static final float HELD_DROP_CHANCE = 2.0F;
    private final Raider raider;
    private ItemStack weapon = ItemStack.EMPTY;
    private int ticks;

    public RaiderSignalFlareGoal(Raider raider) {
        this.raider = raider;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
    }

    @Override
    public boolean canUse() {
        return raider.isProwler() && !raider.isSignalFlareUsed() && !raider.isHidden()
                && raider.getHealth() < raider.getMaxHealth() * HEALTH_THRESHOLD
                && !(raider.level() instanceof ServerLevel level && RaiderSpawner.hasEnoughHelp(level, raider.blockPosition()));
    }

    @Override
    public boolean canContinueToUse() {
        return ticks < LENGTH && raider.isAlive();
    }

    @Override
    public boolean isInterruptable() {
        return false;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void start() {
        ticks = 0;
        raider.setSignalFlareUsed(true);
        raider.getNavigation().stop();
        weapon = raider.getMainHandItem().copy();
        raider.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(ObjectRegistry.FLARE_GUN.get()));
        raider.setDropChance(EquipmentSlot.MAINHAND, HELD_DROP_CHANCE);
        raider.playSound(SoundEvents.ARMOR_EQUIP_LEATHER.value(), 1.0F, 1.0F);
    }

    @Override
    public void tick() {
        ticks++;
        raider.getLookControl().setLookAt(raider.getX() + raider.getLookAngle().x, raider.getEyeY() + 3.0D, raider.getZ() + raider.getLookAngle().z);
        if (!(raider.level() instanceof ServerLevel level)) {
            return;
        }
        if (ticks == LOAD_TICK) {
            level.playSound(null, raider.blockPosition(), SoundEvents.CROSSBOW_LOADING_MIDDLE.value(), SoundSource.HOSTILE, 1.0F, 1.2F);
        }
        if (ticks == COCK_TICK) {
            level.playSound(null, raider.blockPosition(), SoundEvents.CROSSBOW_LOADING_END.value(), SoundSource.HOSTILE, 1.0F, 1.4F);
        }
        if (ticks == LAUNCH_TICK) {
            Vec3 muzzle = raider.position().add(0.0D, 2.2D, 0.0D);
            level.sendParticles(ParticleTypes.FLAME, muzzle.x, muzzle.y, muzzle.z, 10, 0.1D, 0.1D, 0.1D, 0.05D);
            level.sendParticles(ParticleTypes.LARGE_SMOKE, muzzle.x, muzzle.y, muzzle.z, 6, 0.1D, 0.1D, 0.1D, 0.02D);
            SignalFlare.launch(level, raider);
            LivingEntity target = raider.getTarget();
            RaiderSpawner.callReinforcements(level, raider.blockPosition(), target);
        }
    }

    @Override
    public void stop() {
        if (!raider.isAlive()) {
            return;
        }
        raider.setItemSlot(EquipmentSlot.MAINHAND, weapon);
        raider.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
        weapon = ItemStack.EMPTY;
    }
}
