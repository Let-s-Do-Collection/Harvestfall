package net.satisfy.harvestfall.core.world.skirmish;

import dev.architectury.event.EventResult;
import dev.architectury.event.events.common.EntityEvent;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.satisfy.harvestfall.core.entity.Cinderraider;
import net.satisfy.harvestfall.core.entity.Courier;
import net.satisfy.harvestfall.core.entity.Harrower;
import net.satisfy.harvestfall.core.entity.Raider;
import net.satisfy.harvestfall.core.entity.Strawlurker;
import net.satisfy.harvestfall.core.world.biome.HarvestfallBiomeKeys;
import net.satisfy.harvestfall.mixin.MobAccessor;
import org.jetbrains.annotations.Nullable;

public final class NightSkirmish {
    private static final int TARGET_PRIORITY = 3;

    private NightSkirmish() {
    }

    public static void init() {
        EntityEvent.ADD.register(NightSkirmish::onAdd);
    }

    public static boolean isNight(Level level) {
        return level.isNight();
    }

    public static boolean isRaider(Entity entity) {
        return entity instanceof Raider || entity instanceof Cinderraider || entity instanceof Strawlurker;
    }

    public static boolean isPillager(@Nullable Entity entity) {
        return isRaider(entity) || entity instanceof Harrower || entity instanceof Courier;
    }

    public static boolean isUndead(Entity entity) {
        return entity instanceof Monster && entity.getType().is(EntityTypeTags.UNDEAD);
    }

    private static boolean isSkirmishing(LivingEntity target) {
        return isNight(target.level()) && target.level().getBiome(target.blockPosition()).is(HarvestfallBiomeKeys.HARVESTFALL);
    }

    private static EventResult onAdd(Entity entity, Level level) {
        if (level.isClientSide() || !(entity instanceof Mob mob)) {
            return EventResult.pass();
        }
        if (isRaider(mob)) {
            ((MobAccessor) mob).harvestfall$getTargetSelector().addGoal(TARGET_PRIORITY, new NearestAttackableTargetGoal<>(mob, Monster.class, 10, true, false, target -> isUndead(target) && isSkirmishing(target)));
        } else if (isUndead(mob)) {
            ((MobAccessor) mob).harvestfall$getTargetSelector().addGoal(TARGET_PRIORITY, new NearestAttackableTargetGoal<>(mob, Monster.class, 10, true, false, target -> isRaider(target) && isSkirmishing(target)));
        }
        return EventResult.pass();
    }
}
