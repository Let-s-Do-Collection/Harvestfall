package net.satisfy.harvestfall.neoforge;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.items.wrapper.InvWrapper;
import net.neoforged.neoforge.items.wrapper.SidedInvWrapper;
import net.satisfy.harvestfall.Harvestfall;
import net.satisfy.harvestfall.core.registry.EntityTypeRegistry;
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
        modEventBus.addListener((RegisterCapabilitiesEvent event) -> event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, EntityTypeRegistry.WEATHERED_SMOKEHOUSE.get(), (smokehouse, side) -> side == null ? new InvWrapper(smokehouse) : new SidedInvWrapper(smokehouse, side)));
        Harvestfall.init();
    }
}