package net.satisfy.harvestfall.neoforge;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.satisfy.harvestfall.Harvestfall;
import net.satisfy.harvestfall.core.registry.CompostableRegistry;
import net.satisfy.harvestfall.neoforge.config.HarvestfallNeoForgeConfig;

@Mod(Harvestfall.MOD_ID)
public final class HarvestfallNeoForge {
    public HarvestfallNeoForge(IEventBus modEventBus, ModContainer modContainer) {
        modContainer.registerConfig(ModConfig.Type.COMMON, HarvestfallNeoForgeConfig.COMMON_CONFIG);
        modContainer.registerConfig(ModConfig.Type.STARTUP, HarvestfallNeoForgeConfig.STARTUP_CONFIG);
        modEventBus.addListener((ModConfigEvent.Loading event) -> {
            if (event.getConfig().getSpec() == HarvestfallNeoForgeConfig.COMMON_CONFIG) {
                HarvestfallNeoForgeConfig.sync();
            }
        });
        modEventBus.addListener((ModConfigEvent.Reloading event) -> {
            if (event.getConfig().getSpec() == HarvestfallNeoForgeConfig.COMMON_CONFIG) {
                HarvestfallNeoForgeConfig.sync();
            }
        });
        Harvestfall.init();
    }

    private void onCommonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(CompostableRegistry::init);
    }
}