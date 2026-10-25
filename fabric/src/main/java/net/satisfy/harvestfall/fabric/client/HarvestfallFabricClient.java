package net.satisfy.harvestfall.fabric.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer;
import net.satisfy.foundation.fabric.client.FoundationArmorRenderer;
import net.satisfy.harvestfall.client.HarvestfallClient;
import net.satisfy.harvestfall.client.particle.DustStormParticle;
import net.satisfy.harvestfall.client.particle.DustSwirlParticle;
import net.satisfy.harvestfall.client.particle.GoldenSparkParticle;
import net.satisfy.harvestfall.client.particle.StrawParticle;
import net.satisfy.harvestfall.client.particle.WaterSprayParticle;
import net.satisfy.harvestfall.core.registry.ObjectRegistry;
import net.satisfy.harvestfall.core.registry.ParticleTypeRegistry;


public final class HarvestfallFabricClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        HarvestfallClient.initClient();
        HarvestfallClient.preInitClient();
        registerParticles();
        ArmorRenderer.register(FoundationArmorRenderer.INSTANCE, ObjectRegistry.BATTERED_HELMET.get(), ObjectRegistry.BATTERED_CHESTPLATE.get(), ObjectRegistry.BATTERED_LEGGINGS.get(), ObjectRegistry.BATTERED_BOOTS.get(), ObjectRegistry.RAIDER_MASK.get(), ObjectRegistry.TRUESIGHT_GOGGLES.get());
    }

    private static void registerParticles() {
        ParticleFactoryRegistry registry = ParticleFactoryRegistry.getInstance();
        registry.register(ParticleTypeRegistry.GOLDEN_SPARK.get(), GoldenSparkParticle.Provider::new);
        registry.register(ParticleTypeRegistry.STRAW.get(), StrawParticle.Provider::new);
        registry.register(ParticleTypeRegistry.DUST_STORM.get(), DustStormParticle.Provider::new);
        registry.register(ParticleTypeRegistry.DUST_SWIRL.get(), DustSwirlParticle.Provider::new);
        registry.register(ParticleTypeRegistry.WATER_SPRAY.get(), new WaterSprayParticle.Provider());
    }
}
