package net.satisfy.harvestfall.core.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.satisfy.foundation.registry.FoundationParticles;
import net.satisfy.harvestfall.core.block.entity.SpotlightBlockEntity;
import net.satisfy.harvestfall.platform.PlatformHelper;
import org.jetbrains.annotations.Nullable;

import java.util.Comparator;

final class BigCheeseSpray {
    static final int SPRAY_WINDUP = 24;
    private static final double SPRAY_RANGE = 20.0D;
    private static final double SPRAY_HEIGHT = 1.6D;
    private static final double SPRAY_KNOCKBACK = 0.6D;
    private static final int SPRAY_LENGTH = 14;
    private static final int SPRAY_REACH = 8;
    private static final int SPRAY_PARTICLES = 10;
    private static final double SPRAY_SIDE = 0.35D;
    private static final int CHAMPAGNE_COLOR = 0xFFF2C14E;

    private final BigCheese boss;
    private final BigCheeseStage stage;
    private int cooldown = 60;
    private int ticks;
    private @Nullable Player target;

    BigCheeseSpray(BigCheese boss, BigCheeseStage stage) {
        this.boss = boss;
        this.stage = stage;
    }

    @Nullable Player target() {
        return this.target;
    }

    void tick(ServerLevel level) {
        if (this.ticks > 0) {
            tickActive(level);
            return;
        }
        if (--this.cooldown > 0) {
            return;
        }
        Player target = this.boss.fighters().stream().filter(player -> player.distanceTo(this.boss) <= SPRAY_RANGE && this.boss.hasLineOfSight(player)).min(Comparator.comparingDouble(player -> player.distanceToSqr(this.boss))).orElse(null);
        if (target == null) {
            this.cooldown = 20;
            return;
        }
        this.target = target;
        this.ticks = SPRAY_WINDUP + SPRAY_LENGTH;
        this.boss.syncSpraying(true);
        if (!this.boss.inAfterhour()) {
            this.stage.aimAll(this.boss.blockPosition().above());
            this.stage.cue(SpotlightBlockEntity.Cue.STAR);
        }
    }

    private void tickActive(ServerLevel level) {
        this.ticks--;
        Player target = this.target;
        if (target == null || !target.isAlive()) {
            stop();
            return;
        }
        BlockPos at = this.boss.blockPosition();
        if (this.ticks > SPRAY_LENGTH) {
            if (this.ticks % 4 == 0) {
                level.playSound(null, at, SoundEvents.BUBBLE_COLUMN_UPWARDS_INSIDE, SoundSource.HOSTILE, 1.0F, 1.6F);
            }
            return;
        }
        if (this.ticks == SPRAY_LENGTH) {
            level.playSound(null, at, SoundEvents.FIREWORK_ROCKET_BLAST, SoundSource.HOSTILE, 1.5F, 1.8F);
        }
        RandomSource random = this.boss.getRandom();
        Vec3 forward = Vec3.directionFromRotation(0.0F, this.boss.getYRot());
        Vec3 right = new Vec3(-forward.z, 0.0D, forward.x);
        Vec3 from = this.boss.position().add(0.0D, SPRAY_HEIGHT, 0.0D).add(forward.scale(0.9D)).add(right.scale(SPRAY_SIDE));
        Vec3 to = target.position().add(0.0D, target.getBbHeight() * 0.6D, 0.0D);
        Vec3 path = to.subtract(from);
        Vec3 aim = path.normalize();
        float reach = Math.min(1.0F, (SPRAY_LENGTH - this.ticks + 1) / (float) SPRAY_REACH);
        ColorParticleOption gold = ColorParticleOption.create(FoundationParticles.DYE_SPLASH.get(), CHAMPAGNE_COLOR);
        for (int i = 0; i < SPRAY_PARTICLES; i++) {
            Vec3 point = from.add(path.scale(random.nextDouble() * reach));
            level.sendParticles(gold, point.x, point.y, point.z, 0, aim.x, aim.y * 0.2D, aim.z, 0.25D);
        }
        for (int i = 0; i < 3; i++) {
            level.sendParticles(gold, from.x, from.y, from.z, 0, aim.x + (random.nextDouble() - 0.5D) * 0.3D, 0.1D, aim.z + (random.nextDouble() - 0.5D) * 0.3D, 0.6D);
        }
        if (this.ticks == SPRAY_LENGTH - SPRAY_REACH && this.boss.hasLineOfSight(target)) {
            DamageSource source = this.boss.damage(level, BigCheese.CHAMPAGNE_DAMAGE);
            if (target.hurt(source, PlatformHelper.getBigCheeseSprayDamage())) {
                target.knockback(SPRAY_KNOCKBACK, this.boss.getX() - target.getX(), this.boss.getZ() - target.getZ());
                target.hurtMarked = true;
            }
            ColorParticleOption drip = ColorParticleOption.create(FoundationParticles.COLORED_DRIP.get(), CHAMPAGNE_COLOR);
            level.sendParticles(drip, target.getX(), target.getY() + target.getBbHeight() * 0.8D, target.getZ(), 14, 0.3D, 0.4D, 0.3D, 0.0D);
            level.playSound(null, target.blockPosition(), SoundEvents.GENERIC_SPLASH, SoundSource.HOSTILE, 1.0F, 1.4F);
        }
        if (this.ticks == 0) {
            stop();
        }
    }

    private void stop() {
        if (!this.boss.inAfterhour() && (this.ticks > 0 || this.target != null)) {
            this.stage.releaseSpotlights();
        }
        this.ticks = 0;
        this.target = null;
        this.boss.syncSpraying(false);
        this.cooldown = PlatformHelper.getBigCheeseSprayInterval() / 2 + this.boss.getRandom().nextInt(PlatformHelper.getBigCheeseSprayInterval());
    }
}
