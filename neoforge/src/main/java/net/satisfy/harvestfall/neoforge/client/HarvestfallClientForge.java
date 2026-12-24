package net.satisfy.harvestfall.neoforge.client;

import net.minecraft.core.registries.Registries;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.registries.RegisterEvent;
import net.satisfy.foundation.neoforge.client.FoundationArmorExtensions;
import net.satisfy.harvestfall.Harvestfall;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.satisfy.harvestfall.client.ExtraModels;
import net.satisfy.harvestfall.client.HarvestfallClient;
import net.satisfy.harvestfall.client.particle.DustStormParticle;
import net.satisfy.harvestfall.client.particle.DustSwirlParticle;
import net.satisfy.harvestfall.client.particle.ElectricSparkParticle;
import net.satisfy.harvestfall.client.particle.StrawParticle;
import net.satisfy.harvestfall.client.particle.WaterSprayParticle;
import net.satisfy.harvestfall.core.registry.ObjectRegistry;
import net.satisfy.harvestfall.core.registry.ParticleTypeRegistry;
import net.satisfy.harvestfall.neoforge.client.model.NeoForgeConnectedPlasterModel;

@SuppressWarnings("removal")
@EventBusSubscriber(modid = Harvestfall.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public class HarvestfallClientForge {
    @SubscribeEvent
    public static void beforeClientSetup(RegisterEvent event) {
        if (event.getRegistryKey().equals(Registries.PARTICLE_TYPE)) {
            HarvestfallClient.preInitClient();
        }
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        HarvestfallClient.initClient();
    }


    @SubscribeEvent
    public static void registerClientExtensions(RegisterClientExtensionsEvent event) {
        event.registerItem(FoundationArmorExtensions.INSTANCE, ObjectRegistry.BATTERED_HELMET.get(), ObjectRegistry.BATTERED_CHESTPLATE.get(), ObjectRegistry.BATTERED_LEGGINGS.get(), ObjectRegistry.BATTERED_BOOTS.get(), ObjectRegistry.RAIDER_MASK.get(), ObjectRegistry.TRUESIGHT_GOGGLES.get());
    }

    @SubscribeEvent
    public static void registerExtraModels(ModelEvent.RegisterAdditional event) {
        ExtraModels.ALL.forEach(id -> event.register(ModelResourceLocation.standalone(id)));
    }

    @SubscribeEvent
    public static void connectPlaster(ModelEvent.ModifyBakingResult event) {
        NeoForgeConnectedPlasterModel.wrap(event);
    }

    @SubscribeEvent
    public static void registerParticles(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(ParticleTypeRegistry.ELECTRIC_SPARK.get(), ElectricSparkParticle.Provider::new);
        event.registerSpriteSet(ParticleTypeRegistry.STRAW.get(), StrawParticle.Provider::new);
        event.registerSpriteSet(ParticleTypeRegistry.DUST_STORM.get(), DustStormParticle.Provider::new);
        event.registerSpriteSet(ParticleTypeRegistry.DUST_SWIRL.get(), DustSwirlParticle.Provider::new);
        event.registerSpecial(ParticleTypeRegistry.WATER_SPRAY.get(), new WaterSprayParticle.Provider());
    }
}
