package net.satisfy.harvestfall.fabric;

import me.shedaniel.autoconfig.AutoConfig;
import me.shedaniel.autoconfig.serializer.GsonConfigSerializer;
import net.fabricmc.api.ModInitializer;
import net.satisfy.harvestfall.Harvestfall;
import net.satisfy.harvestfall.core.registry.CompostableRegistry;
import net.satisfy.harvestfall.fabric.config.HarvestfallFabricConfig;

public final class HarvestfallFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        AutoConfig.register(HarvestfallFabricConfig.class, GsonConfigSerializer::new);
        Harvestfall.init();
        CompostableRegistry.init();
    }
}
