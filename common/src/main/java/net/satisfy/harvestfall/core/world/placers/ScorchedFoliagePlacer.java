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
    BlockPos center = attachment.pos().above(offset);
    this.placeLeavesRow(level, foliageSetter, random, config, center, foliageRadius, -1, true);
    this.placeLeavesRow(level, foliageSetter, random, config, center, foliageRadius + 1, 0, true);
    this.placeLeavesRow(level, foliageSetter, random, config, center, foliageRadius, 1, true);
    BlockPos.MutableBlockPos mutable = center.mutable();
    for (int i = 0; i < 60; ++i) {
      int dx = random.nextInt(foliageRadius) - random.nextInt(foliageRadius);
      int dz = random.nextInt(foliageRadius) - random.nextInt(foliageRadius);
      mutable.set(center.getX() + dx, center.getY() - 2, center.getZ() + dz);
      FoliagePlacer.tryPlaceLeaf(level, foliageSetter, random, config, mutable);
      FoliagePlacer.tryPlaceLeaf(level, foliageSetter, random, config, mutable.immutable().below());
      FoliagePlacer.tryPlaceLeaf(level, foliageSetter, random, config, mutable.immutable().below(2));
    }
    for (int i = 0; i < 10; ++i) {
      int dx = random.nextInt(foliageRadius + 2) - random.nextInt(foliageRadius + 2);
      int dz = random.nextInt(foliageRadius + 2) - random.nextInt(foliageRadius + 2);
      mutable.set(center.getX() + dx, center.getY(), center.getZ() + dz);
      FoliagePlacer.tryPlaceLeaf(level, foliageSetter, random, config, mutable);
      FoliagePlacer.tryPlaceLeaf(level, foliageSetter, random, config, mutable.immutable().below());
      FoliagePlacer.tryPlaceLeaf(level, foliageSetter, random, config, mutable.immutable().below(2));
    }
    for (int i = 0; i < 10; ++i) {
      int dx = random.nextInt(foliageRadius + 2) - random.nextInt(foliageRadius + 2);
      int dz = random.nextInt(foliageRadius + 2) - random.nextInt(foliageRadius + 2);
      mutable.set(center.getX() + dx, center.getY(), center.getZ() + dz);
      FoliagePlacer.tryPlaceLeaf(level, foliageSetter, random, config, mutable);
      FoliagePlacer.tryPlaceLeaf(level, foliageSetter, random, config, mutable.immutable().below());
    }
    for (int i = 0; i < 80; ++i) {
      int dx = random.nextInt(foliageRadius + 2) - random.nextInt(foliageRadius + 2);
      int dz = random.nextInt(foliageRadius + 2) - random.nextInt(foliageRadius + 2);
      mutable.set(center.getX() + dx, center.getY(), center.getZ() + dz);
      FoliagePlacer.tryPlaceLeaf(level, foliageSetter, random, config, mutable);
    }
  }

  @Override
  protected boolean shouldSkipLocation(@NotNull RandomSource random, int localX, int localY, int localZ, int range, boolean large) {
    return localY == 0 && (localX == -range || localX >= range) && (localZ == -range || localZ >= range);
  }
}
