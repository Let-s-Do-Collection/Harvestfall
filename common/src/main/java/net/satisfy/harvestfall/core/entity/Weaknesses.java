package net.satisfy.harvestfall.core.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.windcharge.AbstractWindCharge;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.satisfy.harvestfall.core.world.brawl.HarvestBrawlStars;

import java.util.Map;
import java.util.WeakHashMap;

public final class Weaknesses {
    public static final int HEAVY_SHOCK_DURATION = 90;
    private static final float IRONWARDEN_SHOCK = 1.5F;
    private static final float IRONWARDEN_ARROW = 0.6F;
    private static final float HARVESTER_SHOCK = 1.75F;
    private static final float CINDERRAIDER_AXE = 1.5F;
    private static final float STRAWLURKER_FIRE = 2.0F;
    private static final float RAIDER_SWORD = 1.2F;
    private static final float RAIDER_ARROW = 0.75F;
    private static final float CROSSBOW = 1.25F;
    private static final float POISON = 1.2F;
    private static final float BROKEN_DEALT = 0.9F;
    private static final float BROKEN_TAKEN = 1.05F;
    private static final float BROKEN_HEALTH = 0.25F;
    private static final int BROKEN_TICKS = 600;
    private static final double BROKEN_RANGE = 12.0D;
    private static final Map<LivingEntity, Long> BROKEN_UNTIL = new WeakHashMap<>();

    private Weaknesses() {
    }

    public static float scale(LivingEntity target, DamageSource source, float amount) {
        if (target instanceof DustDevil && isWindCharge(source)) {
            return Float.MAX_VALUE;
        }
        float scaled = amount * typeFactor(target, source);
        if (HarvestBrawlStars.isPillager(target)) {
            if (source.is(DamageTypes.MAGIC) && target.hasEffect(MobEffects.POISON)) {
                scaled *= POISON;
            }
            if (isBroken(target)) {
                scaled *= BROKEN_TAKEN;
            }
        }
        if (source.getEntity() instanceof LivingEntity attacker && isBroken(attacker)) {
            scaled *= BROKEN_DEALT;
        }
        return scaled;
    }

    private static float typeFactor(LivingEntity target, DamageSource source) {
        boolean shockArrow = source.getDirectEntity() instanceof ShockedArrow;
        boolean arrow = source.getDirectEntity() instanceof AbstractArrow && !shockArrow;
        boolean crossbow = source.getDirectEntity() instanceof AbstractArrow projectile && isCrossbow(projectile.getWeaponItem());
        LivingEntity attacker = source.getDirectEntity() instanceof LivingEntity living && living == source.getEntity() ? living : null;
        if (target instanceof Ironwarden) {
            return (shockArrow ? IRONWARDEN_SHOCK : arrow ? IRONWARDEN_ARROW : 1.0F) * (crossbow ? CROSSBOW : 1.0F);
        }
        if (target instanceof Raider) {
            float factor = arrow ? RAIDER_ARROW : attacker != null && attacker.getMainHandItem().getItem() instanceof SwordItem ? RAIDER_SWORD : 1.0F;
            return factor * (crossbow ? CROSSBOW : 1.0F);
        }
        if (target instanceof Harvester) {
            return shockArrow ? HARVESTER_SHOCK : 1.0F;
        }
        if (target instanceof Cinderraider) {
            return isAxe(attacker) ? CINDERRAIDER_AXE : 1.0F;
        }
        if (target instanceof Strawlurker) {
            return source.is(DamageTypeTags.IS_FIRE) ? STRAWLURKER_FIRE : 1.0F;
        }
        return 1.0F;
    }

    private static boolean isCrossbow(ItemStack weapon) {
        return weapon != null && weapon.getItem() instanceof CrossbowItem;
    }

    public static boolean isAxe(LivingEntity attacker) {
        return attacker != null && attacker.getMainHandItem().getItem() instanceof AxeItem;
    }

    public static boolean isMeleeAxe(DamageSource source) {
        return source.getDirectEntity() instanceof LivingEntity attacker && attacker == source.getEntity() && isAxe(attacker);
    }

    public static boolean isWindCharge(DamageSource source) {
        return source.getDirectEntity() instanceof AbstractWindCharge;
    }

    public static int shockDuration(LivingEntity target, int normal) {
        return target instanceof Ironwarden || target instanceof Harvester ? HEAVY_SHOCK_DURATION : normal;
    }

    public static boolean isBroken(LivingEntity entity) {
        if (!HarvestBrawlStars.isPillager(entity)) {
            return false;
        }
        if (entity.getHealth() < entity.getMaxHealth() * BROKEN_HEALTH) {
            return true;
        }
        Long until = BROKEN_UNTIL.get(entity);
        return until != null && until > entity.level().getGameTime();
    }

    public static void onPillagerDeath(LivingEntity dead) {
        if (!(dead.level() instanceof ServerLevel level) || !HarvestBrawlStars.isPillager(dead)) {
            return;
        }
        long until = level.getGameTime() + BROKEN_TICKS;
        for (LivingEntity ally : level.getEntitiesOfClass(LivingEntity.class, dead.getBoundingBox().inflate(BROKEN_RANGE), entity -> entity != dead && entity.isAlive() && HarvestBrawlStars.isPillager(entity))) {
            BROKEN_UNTIL.put(ally, until);
            level.sendParticles(ParticleTypes.SMOKE, ally.getX(), ally.getEyeY() + 0.5D, ally.getZ(), 6, 0.15D, 0.1D, 0.15D, 0.01D);
        }
    }
}
