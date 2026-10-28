package net.satisfy.harvestfall.core.registry;

import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.satisfy.harvestfall.Harvestfall;

public class ParticleTypeRegistry {
    private static final DeferredRegister<ParticleType<?>> PARTICLE_TYPES = DeferredRegister.create(Harvestfall.MOD_ID, Registries.PARTICLE_TYPE);

    public static final RegistrySupplier<SimpleParticleType> ELECTRIC_SPARK = PARTICLE_TYPES.register("electric_spark", () -> new SimpleParticleType(false) {});

    public static final RegistrySupplier<SimpleParticleType> STRAW = PARTICLE_TYPES.register("straw", () -> new SimpleParticleType(false) {});

    public static final RegistrySupplier<SimpleParticleType> DUST_STORM = PARTICLE_TYPES.register("dust_storm", () -> new SimpleParticleType(false) {});

    public static final RegistrySupplier<SimpleParticleType> DUST_SWIRL = PARTICLE_TYPES.register("dust_swirl", () -> new SimpleParticleType(false) {});

    public static final RegistrySupplier<SimpleParticleType> WATER_SPRAY = PARTICLE_TYPES.register("water_spray", () -> new SimpleParticleType(false) {});

    public static void init() {
        PARTICLE_TYPES.register();
    }
}
