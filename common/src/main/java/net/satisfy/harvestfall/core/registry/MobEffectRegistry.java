package net.satisfy.harvestfall.core.registry;

import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.satisfy.harvestfall.Harvestfall;
import net.satisfy.harvestfall.core.effect.BleedingEffect;
import net.satisfy.harvestfall.core.effect.ConcussedEffect;
import net.satisfy.harvestfall.core.effect.StaggeredEffect;
import net.satisfy.harvestfall.core.effect.ShockedEffect;
import net.satisfy.harvestfall.platform.PlatformHelper;

public class MobEffectRegistry {
    private static final DeferredRegister<MobEffect> MOB_EFFECTS = DeferredRegister.create(Harvestfall.MOD_ID, Registries.MOB_EFFECT);

    public static final RegistrySupplier<MobEffect> BLEEDING = MOB_EFFECTS.register("bleeding", BleedingEffect::new);
    public static final RegistrySupplier<MobEffect> STAGGERED = MOB_EFFECTS.register("staggered", StaggeredEffect::new);
    public static final RegistrySupplier<MobEffect> SHOCKED = MOB_EFFECTS.register("shocked", ShockedEffect::new);
    public static final RegistrySupplier<MobEffect> CONCUSSED = MOB_EFFECTS.register("concussed", ConcussedEffect::new);

    public static Holder<MobEffect> holder(RegistrySupplier<MobEffect> effect) {
        return BuiltInRegistries.MOB_EFFECT.wrapAsHolder(effect.get());
    }

    public static int duration(RegistrySupplier<MobEffect> effect, int ticks) {
        double multiplier = effect == STAGGERED ? PlatformHelper.getStaggeredEffectDurationMultiplier() : effect == SHOCKED ? PlatformHelper.getShockedEffectDurationMultiplier() : effect == CONCUSSED ? PlatformHelper.getConcussedEffectDurationMultiplier() : 1.0D;
        return (int) Math.round(ticks * multiplier);
    }

    public static void init() {
        MOB_EFFECTS.register();
    }
}
