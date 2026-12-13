package net.satisfy.harvestfall.core.world.brawl;

import dev.architectury.event.EventResult;
import dev.architectury.event.events.common.EntityEvent;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.level.Level;
import net.satisfy.harvestfall.core.entity.Cinderraider;
import net.satisfy.harvestfall.core.entity.DustDevil;
import net.satisfy.harvestfall.core.entity.Outlaw;
import net.satisfy.harvestfall.core.entity.Strawlurker;
import net.satisfy.harvestfall.core.entity.Weaknesses;
import net.satisfy.harvestfall.core.registry.TagRegistry;
import net.satisfy.harvestfall.core.world.biome.HarvestfallBiomeKeys;
import net.satisfy.harvestfall.mixin.MobAccessor;
import org.jetbrains.annotations.Nullable;

public final class HarvestBrawlStars {
    public static final int TARGET_PRIORITY = 3;

    private HarvestBrawlStars() {
    }

    public static void init() {
        EntityEvent.ADD.register(HarvestBrawlStars::onAdd);
        EntityEvent.LIVING_DEATH.register((entity, source) -> {
            Weaknesses.onPillagerDeath(entity);
            return EventResult.pass();
        });
    }

    public static boolean isNight(Level level) {
        return level.isNight();
    }

    public static boolean isRaider(Entity entity) {
        return entity instanceof Outlaw || entity instanceof Cinderraider || entity instanceof Strawlurker;
    }

    public static boolean isPillager(@Nullable Entity entity) {
        return entity != null && entity.getType().is(TagRegistry.PILLAGERS);
    }

    public static boolean isRaidingParty(@Nullable Entity entity) {
        return isPillager(entity) || entity instanceof Raider;
    }

    public static boolean breaksShutters(Entity entity) {
        return isRaider(entity) || entity.getType().is(EntityTypeTags.RAIDERS);
    }

    public static boolean isUndead(Entity entity) {
        return entity instanceof Monster && entity.getType().is(EntityTypeTags.UNDEAD);
    }

    public static boolean hasLostTarget(Mob mob) {
        LivingEntity target = mob.getTarget();
        if (target == null) {
            return false;
        }
        if (!target.isAlive() || target.level() != mob.level() || target instanceof Player player && (player.isCreative() || player.isSpectator())) {
            return true;
        }
        double range = mob.getAttributeValue(Attributes.FOLLOW_RANGE) * 1.5D;
        return mob.distanceToSqr(target) > range * range;
    }

    public static NearestAttackableTargetGoal<Monster> brawlTargetGoal(Mob mob) {
        return new NearestAttackableTargetGoal<>(mob, Monster.class, 10, true, false, target -> (isUndead(target) || target instanceof DustDevil) && isBrawling(target));
    }

    private static boolean isBrawling(LivingEntity target) {
        return target.level().getBiome(target.blockPosition()).is(HarvestfallBiomeKeys.IS_HARVESTFALL);
    }

    private static EventResult onAdd(Entity entity, Level level) {
        if (level.isClientSide() || !(entity instanceof Mob mob)) {
            return EventResult.pass();
        }
        if (isUndead(mob)) {
            ((MobAccessor) mob).harvestfall$getTargetSelector().addGoal(TARGET_PRIORITY, new NearestAttackableTargetGoal<>(mob, Monster.class, 10, true, false, target -> isRaider(target) && isBrawling(target)));
        }
        return EventResult.pass();
    }
}
