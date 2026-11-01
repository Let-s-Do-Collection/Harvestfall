package net.satisfy.harvestfall.client;

import dev.architectury.injectables.annotations.ExpectPlatform;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.resources.ResourceLocation;
import net.satisfy.harvestfall.Harvestfall;

import java.util.List;

public final class ExtraModels {
    public static final ResourceLocation WIND_VANE_ARROW = Harvestfall.identifier("block/wind_vane_arrow");
    public static final ResourceLocation WATER_PUMP_WHEEL = Harvestfall.identifier("block/water_pump_wheel");
    public static final ResourceLocation CANDLELIT_LANTERN_HANGING = Harvestfall.identifier("block/candlelit_lantern_hanging");
    public static final ResourceLocation CANDLELIT_LANTERN_HANGING_LIT = Harvestfall.identifier("block/candlelit_lantern_hanging_lit");
    public static final ResourceLocation SPOTLIGHT_BRACKET = Harvestfall.identifier("block/spotlight_bracket");
    public static final ResourceLocation SPOTLIGHT_LAMP = Harvestfall.identifier("block/spotlight_lamp");
    public static final ResourceLocation SPOTLIGHT_GLOW = Harvestfall.identifier("block/spotlight_glow");
    public static final ResourceLocation WINDOWSILL_POT_LEFT = Harvestfall.identifier("block/windowsill_pot_left");
    public static final ResourceLocation WINDOWSILL_POT_RIGHT = Harvestfall.identifier("block/windowsill_pot_right");
    public static final ResourceLocation DROPPED_RAIDER_TORCH_FLAME = Harvestfall.identifier("block/dropped_raider_torch_flame");
    public static final List<ResourceLocation> ALL = List.of(WIND_VANE_ARROW, WATER_PUMP_WHEEL, CANDLELIT_LANTERN_HANGING, CANDLELIT_LANTERN_HANGING_LIT, SPOTLIGHT_BRACKET, SPOTLIGHT_LAMP, SPOTLIGHT_GLOW, WINDOWSILL_POT_LEFT, WINDOWSILL_POT_RIGHT, DROPPED_RAIDER_TORCH_FLAME);

    private ExtraModels() {
    }

    @ExpectPlatform
    public static BakedModel get(ResourceLocation id) {
        throw new AssertionError();
    }
}
