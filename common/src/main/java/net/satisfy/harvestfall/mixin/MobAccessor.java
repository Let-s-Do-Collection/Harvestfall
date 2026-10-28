package net.satisfy.harvestfall.mixin;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Mob.class)
public interface MobAccessor {
    @Accessor("targetSelector")
    GoalSelector harvestfall$getTargetSelector();

    @Accessor("goalSelector")
    GoalSelector harvestfall$getGoalSelector();
}
