package net.satisfy.harvestfall.core.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.satisfy.harvestfall.Harvestfall;

public class StaggeredEffect extends MobEffect {
    public StaggeredEffect() {
        super(MobEffectCategory.HARMFUL, 0xB08A5A);
        this.addAttributeModifier(Attributes.MOVEMENT_SPEED, Harvestfall.identifier("effect.staggered"), -0.4D, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    }
}
