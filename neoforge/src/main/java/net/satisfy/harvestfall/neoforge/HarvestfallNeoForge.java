package net.satisfy.harvestfall.neoforge;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.satisfy.harvestfall.Harvestfall;
import net.satisfy.harvestfall.core.registry.CompostableRegistry;

@Mod(Harvestfall.MOD_ID)
public final class HarvestfallNeoForge {
    public HarvestfallNeoForge(IEventBus modEventBus, ModContainer modContainer) {
        Harvestfall.init();
    }

    private void onCommonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(CompostableRegistry::init);
    }
}