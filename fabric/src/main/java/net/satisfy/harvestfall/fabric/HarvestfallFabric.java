package net.satisfy.harvestfall.fabric;

import net.fabricmc.api.ModInitializer;
import net.satisfy.harvestfall.Harvestfall;
import net.satisfy.harvestfall.core.registry.CompostableRegistry;

public final class HarvestfallFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        Harvestfall.init();
        CompostableRegistry.init();
    }
}
