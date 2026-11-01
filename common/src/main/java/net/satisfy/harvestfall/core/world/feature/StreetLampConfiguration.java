package net.satisfy.harvestfall.core.world.feature;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;

public record StreetLampConfiguration(BlockStateProvider base, BlockStateProvider pillar, BlockStateProvider top, BlockStateProvider arm, BlockStateProvider lantern, IntProvider height, float chance, int spacing) implements FeatureConfiguration {
    public static final Codec<StreetLampConfiguration> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            BlockStateProvider.CODEC.fieldOf("base").forGetter(StreetLampConfiguration::base),
            BlockStateProvider.CODEC.fieldOf("pillar").forGetter(StreetLampConfiguration::pillar),
            BlockStateProvider.CODEC.fieldOf("top").forGetter(StreetLampConfiguration::top),
            BlockStateProvider.CODEC.fieldOf("arm").forGetter(StreetLampConfiguration::arm),
            BlockStateProvider.CODEC.fieldOf("lantern").forGetter(StreetLampConfiguration::lantern),
            IntProvider.codec(0, 8).fieldOf("height").forGetter(StreetLampConfiguration::height),
            Codec.floatRange(0.0F, 1.0F).fieldOf("chance").forGetter(StreetLampConfiguration::chance),
            Codec.intRange(1, 32).fieldOf("spacing").forGetter(StreetLampConfiguration::spacing)
    ).apply(instance, StreetLampConfiguration::new));
}
