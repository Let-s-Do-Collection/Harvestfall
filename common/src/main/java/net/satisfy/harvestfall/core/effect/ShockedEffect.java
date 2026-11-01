package net.satisfy.harvestfall.core.effect;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.satisfy.harvestfall.Harvestfall;
import net.satisfy.harvestfall.core.registry.ParticleTypeRegistry;
import org.joml.Vector3f;

public class ShockedEffect extends MobEffect {
    private static final int SPARK_INTERVAL = 3;
    private static final DustParticleOptions[] SPARKS = {
            new DustParticleOptions(new Vector3f(70 / 255.0F, 154 / 255.0F, 185 / 255.0F), 0.8F),
            new DustParticleOptions(new Vector3f(118 / 255.0F, 189 / 255.0F, 196 / 255.0F), 0.7F),
            new DustParticleOptions(new Vector3f(175 / 255.0F, 212 / 255.0F, 212 / 255.0F), 0.6F),
            new DustParticleOptions(new Vector3f(59 / 255.0F, 120 / 255.0F, 159 / 255.0F), 0.8F)
    };

    public static void spark(ServerLevel level, double x, double y, double z, int count, double spreadXZ, double spreadY) {
        for (int i = 0; i < count; i++) {
            DustParticleOptions color = SPARKS[level.random.nextInt(SPARKS.length)];
            level.sendParticles(color, x, y, z, 1, spreadXZ, spreadY, spreadXZ, 0.0D);
        }
        if (level.random.nextInt(3) == 0) {
            level.sendParticles(ParticleTypeRegistry.ELECTRIC_SPARK.get(), x, y, z, 1, spreadXZ, spreadY, spreadXZ, 0.05D);
        }
    }

    public ShockedEffect() {
        super(MobEffectCategory.HARMFUL, 0x3FA8FF);
        this.addAttributeModifier(Attributes.MOVEMENT_SPEED, Harvestfall.identifier("effect.shocked.speed"), -1.0D, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        this.addAttributeModifier(Attributes.JUMP_STRENGTH, Harvestfall.identifier("effect.shocked.jump"), -1.0D, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return duration % SPARK_INTERVAL == 0;
    }

    @Override
    public boolean applyEffectTick(LivingEntity entity, int amplifier) {
        if (entity.level() instanceof ServerLevel level) {
            spark(level, entity.getX(), entity.getY(0.5D), entity.getZ(), 6, 0.3D, 0.5D);
        }
        return true;
    }
}
