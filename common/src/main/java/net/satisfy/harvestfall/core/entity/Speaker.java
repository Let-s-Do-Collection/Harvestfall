package net.satisfy.harvestfall.core.entity;

import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.satisfy.harvestfall.Harvestfall;
import net.satisfy.harvestfall.core.registry.SoundEventRegistry;
import net.satisfy.harvestfall.platform.PlatformHelper;
import org.jetbrains.annotations.NotNull;

public class Speaker extends Mob implements Enemy {
    private static final double RANGE = 16.0D;
    public static final ResourceKey<DamageType> BASS_WAVE = ResourceKey.create(Registries.DAMAGE_TYPE, Harvestfall.identifier("bass_wave"));
    private static final int PULSE_BEATS = 6;
    private static final double KNOCKBACK = 0.6D;
    private static final double WAVE_STEP = 0.8D;

    public static final int DEATH_TICKS = 30;
    private static final int IDLE_BEATS = 2;
    private static final float IDLE_VOLUME = 0.3F;
    private int lastPulse = -1;
    private int lastBeat = -1;

    public Speaker(EntityType<? extends Speaker> type, Level level) {
        super(type, level);
        this.setPersistenceRequired();
    }

    public static AttributeSupplier.@NotNull Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, PlatformHelper.getSpeakerHealth())
                .add(Attributes.MOVEMENT_SPEED, 0.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
                .add(Attributes.FOLLOW_RANGE, RANGE);
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        ServerLevel level = (ServerLevel) this.level();
        int beat = Mth.floor(BigCheese.beats(level.getGameTime(), 0.0F));
        int pulse = beat / PULSE_BEATS;
        if (beat != this.lastBeat) {
            this.lastBeat = beat;
            if (beat % IDLE_BEATS == 0 && beat % PULSE_BEATS != 0) {
                level.playSound(null, this.blockPosition(), SoundEventRegistry.SPEAKER_BASS.get(), SoundSource.HOSTILE, IDLE_VOLUME, 0.7F + this.random.nextFloat() * 0.1F);
            }
        }
        Player target = level.getNearestPlayer(this, RANGE);
        if (target != null && !target.isCreative() && !target.isSpectator()) {
            float yaw = (float) (Mth.atan2(target.getZ() - this.getZ(), target.getX() - this.getX()) * Mth.RAD_TO_DEG) - 90.0F;
            this.setYRot(yaw);
            this.yBodyRot = yaw;
            this.yHeadRot = yaw;
        }
        if (pulse == this.lastPulse) {
            return;
        }
        this.lastPulse = pulse;
        if (target == null || target.isCreative() || target.isSpectator() || !this.hasLineOfSight(target)) {
            return;
        }
        Vec3 from = this.position().add(0.0D, 1.2D, 0.0D);
        Vec3 to = target.getEyePosition().subtract(0.0D, 0.4D, 0.0D);
        Vec3 path = to.subtract(from);
        Vec3 step = path.normalize().scale(WAVE_STEP);
        int steps = Mth.ceil(path.length() / WAVE_STEP);
        for (int i = 1; i <= steps; i++) {
            Vec3 at = from.add(step.scale(i));
            level.sendParticles(ParticleTypes.SONIC_BOOM, at.x, at.y, at.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        }
        level.playSound(null, this.blockPosition(), SoundEventRegistry.SPEAKER_BASS.get(), SoundSource.HOSTILE, 1.5F, 0.9F + this.random.nextFloat() * 0.2F);
        DamageSource source = new DamageSource(level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(BASS_WAVE), this);
        if (target.hurt(source, PlatformHelper.getBigCheeseSpeakerDamage() * DifficultyScale.pick(level, 0.75F, 1.0F, 1.25F))) {
            target.knockback(KNOCKBACK, this.getX() - target.getX(), this.getZ() - target.getZ());
            target.hurtMarked = true;
        }
    }

    @Override
    protected void tickDeath() {
        this.deathTime++;
        if (!(this.level() instanceof ServerLevel level)) {
            return;
        }
        float progress = this.deathTime / (float) DEATH_TICKS;
        if (this.deathTime % Math.max(1, 4 - this.deathTime / 10) == 0) {
            level.playSound(null, this.blockPosition(), SoundEventRegistry.BIG_CHEESE_RAVE_STAB.get(), SoundSource.HOSTILE, 0.8F, 0.6F + progress * 1.4F);
            level.sendParticles(ParticleTypes.NOTE, this.getX(), this.getY(1.0D) + 0.3D, this.getZ(), 0, this.random.nextInt(25) / 24.0D, 0.0D, 0.0D, 1.0D);
        }
        if (this.deathTime >= DEATH_TICKS) {
            for (int i = 0; i < 16; i++) {
                level.sendParticles(ParticleTypes.NOTE, this.getX() + (this.random.nextDouble() - 0.5D) * 1.2D, this.getY(1.0D) + this.random.nextDouble(), this.getZ() + (this.random.nextDouble() - 0.5D) * 1.2D, 0, this.random.nextInt(25) / 24.0D, 0.0D, 0.0D, 1.0D);
            }
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.NOTE_BLOCK.defaultBlockState()), this.getX(), this.getY(0.5D), this.getZ(), 50, 0.5D, 0.9D, 0.5D, 0.15D);
            level.sendParticles(ParticleTypes.POOF, this.getX(), this.getY(0.5D), this.getZ(), 20, 0.4D, 0.6D, 0.4D, 0.05D);
            level.playSound(null, this.blockPosition(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 0.6F, 1.8F);
            level.playSound(null, this.blockPosition(), SoundEventRegistry.BIG_CHEESE_RAVE_SPIN_DOWN.get(), SoundSource.HOSTILE, 2.0F, 1.8F);
            this.remove(RemovalReason.KILLED);
        }
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void doPush(@NotNull Entity entity) {
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    protected SoundEvent getHurtSound(@NotNull DamageSource source) {
        return SoundEvents.WOOD_HIT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.WOOD_BREAK;
    }
}
