package net.satisfy.harvestfall.fabric.client;

import net.fabricmc.api.ClientModInitializer;
import net.satisfy.harvestfall.client.HarvestfallClient;


public final class HarvestfallFabricClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        HarvestfallClient.initClient();
        HarvestfallClient.preInitClient();
    }
}
