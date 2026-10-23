package net.satisfy.harvestfall.core.world.placers;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacerType;
import net.satisfy.harvestfall.core.registry.FeatureTypeRegistry;
import org.jetbrains.annotations.NotNull;

public class ScorchedFoliagePlacer extends FoliagePlacer {
  public static final MapCodec<ScorchedFoliagePlacer> CODEC = RecordCodecBuilder.mapCodec(instance -> foliagePlacerParts(instance).apply(instance, ScorchedFoliagePlacer::new));


  public ScorchedFoliagePlacer(IntProvider radius, IntProvider offset) {
    super(radius, offset);
  }

  @Override
  protected @NotNull FoliagePlacerType<?> type() {
    return FeatureTypeRegistry.SCORCHED_FOLIAGE_PLACER.get();
  }

  @Override
  public int foliageHeight(@NotNull RandomSource random, int height, @NotNull TreeConfiguration config) {
    return 3;
  }

  @Override
  protected void createFoliage(@NotNull LevelSimulatedReader level, @NotNull FoliageSetter foliageSetter, @NotNull RandomSource random, @NotNull TreeConfiguration config, int maxFreeTreeHeight, FoliageAttachment attachment, int foliageHeight, int foliageRadius, int offset) {
    int radius = Math.max(1, foliageRadius + attachment.radiusOffset());
    BlockPos center = attachment.pos().above(offset);
    placeDisc(level, foliageSetter, random, config, center, -2, radius - 2, 0.6F);
    placeDisc(level, foliageSetter, random, config, center, -1, radius - 1, 0.45F);
    placeDisc(level, foliageSetter, random, config, center, 0, radius, 0.35F);
    placeDisc(level, foliageSetter, random, config, center, 1, radius - 1, 0.25F);
    placeDisc(level, foliageSetter, random, config, center, 2, radius - 2, 0.3F);
  }

  private void placeDisc(LevelSimulatedReader level, FoliageSetter foliageSetter, RandomSource random, TreeConfiguration config, BlockPos center, int dy, int radius, float dropChance) {
    if (radius < 0) {
      return;
    }
    BlockPos.MutableBlockPos mutable = new BlockPos.MutableBlockPos();
    float outer = (radius + 0.5F) * (radius + 0.5F);
    float inner = (radius - 0.5F) * (radius - 0.5F);
    for (int dx = -radius; dx <= radius; dx++) {
      for (int dz = -radius; dz <= radius; dz++) {
        float distance = dx * dx + dz * dz;
        if (distance > outer || distance > inner && random.nextFloat() < dropChance) {
          continue;
        }
        mutable.setWithOffset(center, dx, dy, dz);
        FoliagePlacer.tryPlaceLeaf(level, foliageSetter, random, config, mutable);
      }
    }
  }

  @Override
  protected boolean shouldSkipLocation(@NotNull RandomSource random, int localX, int localY, int localZ, int range, boolean large) {
    return false;
  }
}
