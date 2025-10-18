package net.satisfy.harvestfall;

import dev.architectury.event.events.common.LifecycleEvent;
import dev.architectury.hooks.item.tool.AxeItemHooks;
import net.minecraft.resources.ResourceLocation;
import net.satisfy.harvestfall.core.registry.*;
import net.satisfy.harvestfall.core.registry.WorldgenRegistry;

public final class Harvestfall {
    public static final String MOD_ID = "harvestfall";

    public static ResourceLocation identifier(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }

    public static void init() {
        ObjectRegistry.init();
        TabRegistry.init();
        EntityTypeRegistry.init();
        SoundEventRegistry.init();
        FeatureTypeRegistry.init();
        WorldgenRegistry.init();
        LifecycleEvent.SETUP.register(Harvestfall::setupSerial);
    }





    private static void setupSerial() {
        FlammableBlockRegistry.init();
        AxeItemHooks.addStrippable(ObjectRegistry.SUNSCORCHED_LOG.get(), ObjectRegistry.STRIPPED_SUNSCORCHED_LOG.get());
        AxeItemHooks.addStrippable(ObjectRegistry.SUNSCORCHED_WOOD.get(), ObjectRegistry.STRIPPED_SUNSCORCHED_WOOD.get());
    }
}