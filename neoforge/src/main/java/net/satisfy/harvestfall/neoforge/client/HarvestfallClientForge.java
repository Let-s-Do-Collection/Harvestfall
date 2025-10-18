package net.satisfy.harvestfall.neoforge.client;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.registries.RegisterEvent;
import net.satisfy.harvestfall.Harvestfall;
import net.satisfy.harvestfall.client.HarvestfallClient;
import net.satisfy.harvestfall.core.registry.ObjectRegistry;
import net.satisfy.harvestfall.neoforge.client.extensions.DustwatchBootsExtensions;
import net.satisfy.harvestfall.neoforge.client.extensions.DustwatchChestplateExtensions;
import net.satisfy.harvestfall.neoforge.client.extensions.DustwatchHelmetExtensions;
import net.satisfy.harvestfall.neoforge.client.extensions.DustwatchLeggingsExtensions;

@SuppressWarnings("removal")
@EventBusSubscriber(modid = Harvestfall.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public class HarvestfallClientForge {
    @SubscribeEvent
    public static void beforeClientSetup(RegisterEvent event) {
        HarvestfallClient.preInitClient();
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        HarvestfallClient.initClient();
    }


    @SubscribeEvent
    public static void registerClientExtensions(RegisterClientExtensionsEvent event) {
        event.registerItem(new DustwatchHelmetExtensions(), ObjectRegistry.DUSTWATCH_HELMET.get());
        event.registerItem(new DustwatchChestplateExtensions(), ObjectRegistry.DUSTWATCH_CHESTPLATE.get());
        event.registerItem(new DustwatchLeggingsExtensions(), ObjectRegistry.DUSTWATCH_LEGGINGS.get());
        event.registerItem(new DustwatchBootsExtensions(), ObjectRegistry.DUSTWATCH_BOOTS.get());
    }
}
