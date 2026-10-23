package net.satisfy.harvestfall.fabric.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer;
import net.satisfy.foundation.fabric.client.FoundationArmorRenderer;
import net.satisfy.harvestfall.client.HarvestfallClient;
import net.satisfy.harvestfall.core.registry.ObjectRegistry;


public final class HarvestfallFabricClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        HarvestfallClient.initClient();
        HarvestfallClient.preInitClient();
        ArmorRenderer.register(FoundationArmorRenderer.INSTANCE, ObjectRegistry.BATTERED_HELMET.get(), ObjectRegistry.BATTERED_CHESTPLATE.get(), ObjectRegistry.BATTERED_LEGGINGS.get(), ObjectRegistry.BATTERED_BOOTS.get());
    }
}
