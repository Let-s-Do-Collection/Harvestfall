package net.satisfy.harvestfall.core.effect;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.satisfy.harvestfall.Harvestfall;

public class ConcussedEffect extends MobEffect {
    private static final int STAR_INTERVAL = 4;

    public ConcussedEffect() {
        super(MobEffectCategory.HARMFUL, 0xD9A441);
        this.addAttributeModifier(Attributes.MOVEMENT_SPEED, Harvestfall.identifier("effect.concussed.speed"), -1.0D, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        this.addAttributeModifier(Attributes.JUMP_STRENGTH, Harvestfall.identifier("effect.concussed.jump"), -1.0D, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        this.addAttributeModifier(Attributes.ATTACK_SPEED, Harvestfall.identifier("effect.concussed.attack"), -0.75D, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return duration % STAR_INTERVAL == 0;
    }

    @Override
    public boolean applyEffectTick(LivingEntity entity, int amplifier) {
        if (entity.level() instanceof ServerLevel level) {
            float angle = entity.tickCount * 0.6F;
            for (int i = 0; i < 3; i++) {
                float a = angle + i * Mth.TWO_PI / 3.0F;
                level.sendParticles(ParticleTypes.CRIT, entity.getX() + Mth.cos(a) * 0.45D, entity.getEyeY() + 0.45D, entity.getZ() + Mth.sin(a) * 0.45D, 1, 0.0D, 0.0D, 0.0D, 0.0D);
            }
        }
        return true;
    }
}
