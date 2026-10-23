package net.satisfy.harvestfall.core.world.placers;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer.FoliageAttachment;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacer;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacerType;
import net.satisfy.harvestfall.core.registry.FeatureTypeRegistry;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;

public class MesquiteTrunkPlacer extends TrunkPlacer {
    public static final MapCodec<MesquiteTrunkPlacer> CODEC = RecordCodecBuilder.mapCodec(instance ->
            trunkPlacerParts(instance).and(instance.group(
                    IntProvider.codec(1, 8).fieldOf("limb_count").forGetter(placer -> placer.limbCount),
                    IntProvider.codec(1, 12).fieldOf("limb_length").forGetter(placer -> placer.limbLength),
                    Codec.intRange(0, 3).fieldOf("fork_depth").forGetter(placer -> placer.forkDepth),
                    IntProvider.codec(0, 4).fieldOf("root_count").forGetter(placer -> placer.rootCount)
            )).apply(instance, MesquiteTrunkPlacer::new)
    );

    private static final float TAU = Mth.TWO_PI;
    private static final float FORK_LENGTH = 0.65F;
    private static final float FORK_FLATTEN = 0.7F;

    private final IntProvider limbCount;
    private final IntProvider limbLength;
    private final int forkDepth;
    private final IntProvider rootCount;

    public MesquiteTrunkPlacer(int baseHeight, int heightRandA, int heightRandB, IntProvider limbCount, IntProvider limbLength, int forkDepth, IntProvider rootCount) {
        super(baseHeight, heightRandA, heightRandB);
        this.limbCount = limbCount;
        this.limbLength = limbLength;
        this.forkDepth = forkDepth;
        this.rootCount = rootCount;
    }

    @Override
    protected @NotNull TrunkPlacerType<?> type() {
        return FeatureTypeRegistry.MESQUITE_TRUNK_PLACER.get();
    }

    @Override
    public @NotNull List<FoliageAttachment> placeTrunk(@NotNull LevelSimulatedReader level, @NotNull BiConsumer<BlockPos, BlockState> setter, @NotNull RandomSource random, int height, @NotNull BlockPos origin, @NotNull TreeConfiguration config) {
        setDirtAt(level, setter, random, origin.below(), config);
        placeRoots(level, setter, random, origin, config);
        BlockPos crotch = placeCrookedTrunk(level, setter, random, height, origin, config);

        List<FoliageAttachment> attachments = new ArrayList<>();
        int limbs = limbCount.sample(random);
        float startYaw = random.nextFloat() * TAU;
        for (int i = 0; i < limbs; i++) {
            float yaw = startYaw + TAU * i / limbs + (random.nextFloat() - 0.5F) * 0.6F;
            float rise = 0.6F + random.nextFloat() * 0.5F;
            growBranch(level, setter, random, config, crotch, yaw, rise, limbLength.sample(random), forkDepth, attachments);
        }
        if (attachments.isEmpty()) {
            attachments.add(new FoliageAttachment(crotch, 0, false));
        }
        return attachments;
    }

    private BlockPos placeCrookedTrunk(LevelSimulatedReader level, BiConsumer<BlockPos, BlockState> setter, RandomSource random, int height, BlockPos origin, TreeConfiguration config) {
        Direction lean = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        int bends = height < 4 ? random.nextInt(2) : 1 + random.nextInt(2);
        int straight = Math.max(1, height / 3 + random.nextInt(2));
        List<Integer> bendHeights = new ArrayList<>();
        for (int i = 0; i < bends; i++) {
            int bendAt = straight + random.nextInt(Math.max(1, height - straight));
            if (bendAt < height && !bendHeights.contains(bendAt)) {
                bendHeights.add(bendAt);
            }
        }
        BlockPos cursor = origin;
        for (int i = 0; i < height; i++) {
            if (bendHeights.contains(i)) {
                Direction side = random.nextFloat() < 0.75F ? lean : random.nextBoolean() ? lean.getClockWise() : lean.getCounterClockWise();
                cursor = cursor.relative(side);
                placeLog(level, setter, random, cursor.below(), config, state -> state.trySetValue(RotatedPillarBlock.AXIS, side.getAxis()));
            }
            placeLog(level, setter, random, cursor, config);
            cursor = cursor.above();
        }
        return cursor.below();
    }

    private void placeRoots(LevelSimulatedReader level, BiConsumer<BlockPos, BlockState> setter, RandomSource random, BlockPos origin, TreeConfiguration config) {
        int count = rootCount.sample(random);
        List<Direction> directions = Util.shuffledCopy(Direction.Plane.HORIZONTAL.stream().toArray(Direction[]::new), random);
        for (int i = 0; i < count && i < directions.size(); i++) {
            Direction direction = directions.get(i);
            BlockPos root = origin.relative(direction);
            if (!level.isStateAtPosition(root.below(), BlockState::isSolid)) {
                continue;
            }
            placeLog(level, setter, random, root, config, state -> state.trySetValue(RotatedPillarBlock.AXIS, direction.getAxis()));
            if (random.nextFloat() < 0.4F) {
                placeLog(level, setter, random, root.above(), config);
            }
        }
    }

    private void growBranch(LevelSimulatedReader level, BiConsumer<BlockPos, BlockState> setter, RandomSource random, TreeConfiguration config, BlockPos start, float yaw, float rise, int length, int depth, List<FoliageAttachment> attachments) {
        float dx = Mth.cos(yaw);
        float dz = Mth.sin(yaw);
        float norm = Mth.sqrt(dx * dx + dz * dz + rise * rise);
        dx /= norm;
        dz /= norm;
        float dy = rise / norm;
        Direction.Axis axis = rise >= 1.0F ? Direction.Axis.Y : Math.abs(dx) > Math.abs(dz) ? Direction.Axis.X : Direction.Axis.Z;

        BlockPos cursor = start;
        boolean blocked = false;
        for (int step = 1; step <= length * 2 && !blocked; step++) {
            float t = step * 0.5F;
            BlockPos target = BlockPos.containing(start.getX() + 0.5F + dx * t, start.getY() + 0.5F + dy * t, start.getZ() + 0.5F + dz * t);
            while (!cursor.equals(target)) {
                BlockPos next = stepTowards(cursor, target);
                if (!placeLog(level, setter, random, next, config, state -> state.trySetValue(RotatedPillarBlock.AXIS, axis)) && !level.isStateAtPosition(next, state -> state.is(BlockTags.LOGS))) {
                    blocked = true;
                    break;
                }
                cursor = next;
            }
        }

        if (cursor.equals(start)) {
            return;
        }
        if (depth <= 0 || blocked) {
            attachments.add(new FoliageAttachment(cursor, 0, false));
            return;
        }

        attachments.add(new FoliageAttachment(cursor, -1, false));
        int childLength = Math.max(1, Math.round(length * FORK_LENGTH));
        int forks = random.nextFloat() < 0.25F ? 1 : random.nextFloat() < 0.8F ? 2 : 3;
        float spread = 0.35F + random.nextFloat() * 0.3F;
        float offset = (random.nextFloat() - 0.5F) * 0.4F;
        for (int i = 0; i < forks; i++) {
            float forkYaw = forks == 1 ? yaw + offset : yaw + offset + spread * (2.0F * i / (forks - 1) - 1.0F);
            int forkLength = Math.max(1, childLength - random.nextInt(2));
            growBranch(level, setter, random, config, cursor, forkYaw, rise * FORK_FLATTEN, forkLength, depth - 1, attachments);
        }
    }

    private static BlockPos stepTowards(BlockPos from, BlockPos to) {
        int ox = to.getX() - from.getX();
        int oy = to.getY() - from.getY();
        int oz = to.getZ() - from.getZ();
        int ax = Math.abs(ox);
        int ay = Math.abs(oy);
        int az = Math.abs(oz);
        if (ax >= ay && ax >= az) {
            return from.offset(Integer.signum(ox), 0, 0);
        }
        if (az >= ay) {
            return from.offset(0, 0, Integer.signum(oz));
        }
        return from.offset(0, Integer.signum(oy), 0);
    }
}
