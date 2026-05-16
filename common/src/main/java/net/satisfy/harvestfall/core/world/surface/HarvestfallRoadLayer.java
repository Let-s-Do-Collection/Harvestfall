package net.satisfy.harvestfall.core.world.surface;

public final class HarvestfallRoadLayer {

    private static final int PRIMARY_SPACING = 184;
    private static final int SECONDARY_SPACING = 296;
    private static final int SECONDARY_NODE_SPACING = 344;
    private static final int SECONDARY_EDGE_FADE = 18;
    private static final int MIN_ROUTE_SEPARATION = 52;
    private static final int PARALLEL_CHECK_STEP = 28;
    private static final int PARALLEL_CHECK_RADIUS = 112;
    private static final int BRANCH_REGION_SIZE = 128;
    private static final double PRIMARY_PRIORITY_BIAS = 0.2D;
    private static final double SECONDARY_THRESHOLD = 0.55D;

    private HarvestfallRoadLayer() {
    }

    public static RoadSample sample(int x, int z) {
        RouteSample verticalPrimary = sampleVerticalFamily(x, z, PRIMARY_SPACING, 0x4F1BBCDCBFA54001L, true);
        RouteSample horizontalPrimary = sampleHorizontalFamily(x, z, PRIMARY_SPACING, 0x6A09E667F3BCC909L, true);
        RouteSample verticalSecondary = sampleVerticalFamily(x, z, SECONDARY_SPACING, 0x94D049BB133111EBL, false);
        RouteSample horizontalSecondary = sampleHorizontalFamily(x, z, SECONDARY_SPACING, 0x2545F4914F6CDD1DL, false);

        RouteSample strongestRoute = selectStrongest(verticalPrimary, horizontalPrimary, verticalSecondary, horizontalSecondary);
        if (strongestRoute.influence <= 0.0D) {
            return RoadSample.NONE;
        }

        boolean core = strongestRoute.distance <= strongestRoute.coreHalfWidth;
        boolean edge = !core && strongestRoute.distance <= strongestRoute.edgeHalfWidth;
        if (!core && !edge) {
            return RoadSample.NONE;
        }

        return new RoadSample(core, edge, (float) strongestRoute.influence, strongestRoute.axis);
    }

    public static BranchSample sampleBranch(int x, int z) {
        int regionX = floorDiv(x, BRANCH_REGION_SIZE);
        int regionZ = floorDiv(z, BRANCH_REGION_SIZE);

        for (int offsetX = -1; offsetX <= 1; offsetX++) {
            for (int offsetZ = -1; offsetZ <= 1; offsetZ++) {
                BranchSample branchSample = sampleBranchRegion(x, z, regionX + offsetX, regionZ + offsetZ);
                if (branchSample.type() != BranchType.NONE) {
                    return branchSample;
                }
            }
        }

        return BranchSample.NONE;
    }

    private static BranchSample sampleBranchRegion(int x, int z, int regionX, int regionZ) {
        long regionSeed = hash2D(regionX, regionZ);
        int anchorX = (regionX * BRANCH_REGION_SIZE) + 20 + rangedInt(regionSeed ^ 0x9E3779B97F4A7C15L, 0, BRANCH_REGION_SIZE - 41);
        int anchorZ = (regionZ * BRANCH_REGION_SIZE) + 20 + rangedInt(regionSeed ^ 0xBF58476D1CE4E5B9L, 0, BRANCH_REGION_SIZE - 41);

        RoadSample anchorRoadSample = sample(anchorX, anchorZ);
        if (anchorRoadSample.axis() == RoadAxis.NONE || anchorRoadSample.influence() < 0.28F) {
            return BranchSample.NONE;
        }

        double typeNoise = unitDouble(regionSeed ^ 0x94D049BB133111EBL);
        BranchType branchType;
        if (typeNoise < 0.34D) {
            branchType = BranchType.FARM;
        } else if (typeNoise < 0.67D) {
            branchType = BranchType.WINDMILL;
        } else {
            branchType = BranchType.HOUSE;
        }

        int side = unitDouble(regionSeed ^ 0xA24BAED4963EE407L) < 0.5D ? -1 : 1;
        return sampleBranchShape(x, z, anchorX, anchorZ, anchorRoadSample.axis(), side, branchType);
    }

    private static BranchSample sampleBranchShape(int x, int z, int anchorX, int anchorZ, RoadAxis roadAxis, int side, BranchType branchType) {
        int longitudinal;
        int outward;

        if (roadAxis == RoadAxis.VERTICAL) {
            longitudinal = z - anchorZ;
            outward = side * (x - anchorX);
        } else {
            longitudinal = x - anchorX;
            outward = side * (z - anchorZ);
        }

        if (branchType == BranchType.FARM) {
            if (outward >= 1 && outward <= 20 && longitudinal >= -9 && longitudinal <= 10) {
                boolean marker = outward == 17 && longitudinal == 0;
                return new BranchSample(branchType, false, true, marker);
            }
            return BranchSample.NONE;
        }

        if (outward >= 0 && outward <= 20) {
            if (Math.abs(longitudinal) <= 1) {
                return new BranchSample(branchType, true, false, false);
            }
            if (Math.abs(longitudinal) <= 3) {
                return new BranchSample(branchType, false, true, false);
            }
        }

        if (outward >= 20 && outward <= 23 && Math.abs(longitudinal) <= 4) {
            boolean marker = outward == 21 && longitudinal == 0;
            return new BranchSample(branchType, false, true, marker);
        }

        return BranchSample.NONE;
    }

    private static RouteSample selectStrongest(RouteSample first, RouteSample second, RouteSample third, RouteSample fourth) {
        RouteSample strongestRoute = first;
        if (second.influence > strongestRoute.influence) {
            strongestRoute = second;
        }
        if (third.influence > strongestRoute.influence) {
            strongestRoute = third;
        }
        if (fourth.influence > strongestRoute.influence) {
            strongestRoute = fourth;
        }
        return strongestRoute;
    }

    private static RouteSample sampleVerticalFamily(int x, int z, int spacing, long familySeed, boolean continuous) {
        int routeIndex = floorDiv(x, spacing);
        RouteSample bestSample = RouteSample.NONE;

        for (int candidateOffset = -1; candidateOffset <= 1; candidateOffset++) {
            int candidateIndex = routeIndex + candidateOffset;
            RouteSample candidateSample = sampleVerticalRoute(x, z, spacing, candidateIndex, familySeed, continuous);
            if (candidateSample.influence > bestSample.influence) {
                bestSample = candidateSample;
            }
        }

        return bestSample;
    }

    private static RouteSample sampleHorizontalFamily(int x, int z, int spacing, long familySeed, boolean continuous) {
        int routeIndex = floorDiv(z, spacing);
        RouteSample bestSample = RouteSample.NONE;

        for (int candidateOffset = -1; candidateOffset <= 1; candidateOffset++) {
            int candidateIndex = routeIndex + candidateOffset;
            RouteSample candidateSample = sampleHorizontalRoute(x, z, spacing, candidateIndex, familySeed, continuous);
            if (candidateSample.influence > bestSample.influence) {
                bestSample = candidateSample;
            }
        }

        return bestSample;
    }

    private static RouteSample sampleVerticalRoute(int x, int z, int spacing, int routeIndex, long familySeed, boolean continuous) {
        long routeSeed = hash1D(routeIndex, familySeed);
        double routeCenterX = sampleVerticalCenter(routeIndex, spacing, z, routeSeed);
        if (isParallelBlockedVertical(routeIndex, spacing, z, familySeed, routeCenterX, continuous)) {
            return RouteSample.NONE;
        }

        WidthProfile widthProfile = sampleWidthProfile(z, routeSeed, continuous);
        if (widthProfile.edgeScale <= 0.0D) {
            return RouteSample.NONE;
        }

        double coreHalfWidth = sampleCoreHalfWidth(z, routeSeed, widthProfile.coreScale);
        double edgeHalfWidth = sampleEdgeHalfWidth(x, z, routeSeed, widthProfile.edgeScale, coreHalfWidth);

        double distance = Math.abs(x - routeCenterX);
        if (distance > edgeHalfWidth) {
            return RouteSample.NONE;
        }

        double influence = (1.0D - clamp01(distance / edgeHalfWidth)) * widthProfile.influence * (continuous ? 1.0D : 0.92D);
        return new RouteSample(distance, coreHalfWidth, edgeHalfWidth, influence, RoadAxis.VERTICAL);
    }

    private static RouteSample sampleHorizontalRoute(int x, int z, int spacing, int routeIndex, long familySeed, boolean continuous) {
        long routeSeed = hash1D(routeIndex, familySeed);
        double routeCenterZ = sampleHorizontalCenter(routeIndex, spacing, x, routeSeed);
        if (isParallelBlockedHorizontal(routeIndex, spacing, x, familySeed, routeCenterZ, continuous)) {
            return RouteSample.NONE;
        }

        WidthProfile widthProfile = sampleWidthProfile(x, routeSeed, continuous);
        if (widthProfile.edgeScale <= 0.0D) {
            return RouteSample.NONE;
        }

        double coreHalfWidth = sampleCoreHalfWidth(x, routeSeed, widthProfile.coreScale);
        double edgeHalfWidth = sampleEdgeHalfWidth(x, z, routeSeed, widthProfile.edgeScale, coreHalfWidth);

        double distance = Math.abs(z - routeCenterZ);
        if (distance > edgeHalfWidth) {
            return RouteSample.NONE;
        }

        double influence = (1.0D - clamp01(distance / edgeHalfWidth)) * widthProfile.influence * (continuous ? 1.0D : 0.92D);
        return new RouteSample(distance, coreHalfWidth, edgeHalfWidth, influence, RoadAxis.HORIZONTAL);
    }

    private static double sampleCoreHalfWidth(int axisCoordinate, long routeSeed, double coreScale) {
        if (coreScale <= 0.0D) {
            return 0.0D;
        }

        double widthNoise = samplePositiveNoise(axisCoordinate + 19.0D, routeSeed ^ 0x9FB21C651E98DF25L, 54.0D);
        double widthClass;
        if (widthNoise < 0.18D) {
            widthClass = 1.5D;
        } else if (widthNoise < 0.58D) {
            widthClass = 2.0D;
        } else if (widthNoise < 0.88D) {
            widthClass = 2.5D;
        } else {
            widthClass = 3.0D;
        }

        return widthClass * coreScale;
    }

    private static double sampleEdgeHalfWidth(int x, int z, long routeSeed, double edgeScale, double coreHalfWidth) {
        double rimNoise = samplePositiveNoise((x * 0.27D) + (z * 0.73D), routeSeed ^ 0x165667B19E3779F9L, 36.0D);
        double rimWidth;
        if (rimNoise < 0.22D) {
            rimWidth = 2.0D;
        } else if (rimNoise < 0.56D) {
            rimWidth = 2.5D;
        } else if (rimNoise < 0.82D) {
            rimWidth = 3.0D;
        } else if (rimNoise < 0.94D) {
            rimWidth = 3.5D;
        } else {
            rimWidth = 4.0D;
        }

        double broadFray = sampleSignedNoise((x * 0.61D) + (z * 0.39D), routeSeed ^ 0xE8FEB86659FD93L, 15.0D) * 0.85D;
        double mediumFray = sampleSignedNoise((x * 0.43D) - (z * 0.57D), routeSeed ^ 0xA24BAED4963EE407L, 6.4D) * 0.55D;
        double fineFray = sampleSignedNoise((x * 0.81D) + (z * 0.19D), routeSeed ^ 0x27BB2EE687B0B0FDL, 2.9D) * 0.28D;
        double frayedRimWidth = rimWidth + broadFray + mediumFray + fineFray;
        if (frayedRimWidth < 2.0D) {
            frayedRimWidth = 2.0D;
        }
        if (frayedRimWidth > 4.0D) {
            frayedRimWidth = 4.0D;
        }

        return coreHalfWidth + (frayedRimWidth * edgeScale);
    }

    private static boolean isParallelBlockedVertical(int routeIndex, int spacing, int axisCoordinate, long familySeed, double currentCenter, boolean continuous) {
        long currentSeed = hash1D(routeIndex, familySeed);
        double currentPriority = routePriority(currentSeed, continuous);

        long previousSeed = hash1D(routeIndex - 1, familySeed);
        if (isVerticalConflict(routeIndex - 1, spacing, axisCoordinate, previousSeed, currentCenter, currentPriority, continuous)) {
            return true;
        }

        long nextSeed = hash1D(routeIndex + 1, familySeed);
        return isVerticalConflict(routeIndex + 1, spacing, axisCoordinate, nextSeed, currentCenter, currentPriority, continuous);
    }

    private static boolean isParallelBlockedHorizontal(int routeIndex, int spacing, int axisCoordinate, long familySeed, double currentCenter, boolean continuous) {
        long currentSeed = hash1D(routeIndex, familySeed);
        double currentPriority = routePriority(currentSeed, continuous);

        long previousSeed = hash1D(routeIndex - 1, familySeed);
        if (isHorizontalConflict(routeIndex - 1, spacing, axisCoordinate, previousSeed, currentCenter, currentPriority, continuous)) {
            return true;
        }

        long nextSeed = hash1D(routeIndex + 1, familySeed);
        return isHorizontalConflict(routeIndex + 1, spacing, axisCoordinate, nextSeed, currentCenter, currentPriority, continuous);
    }

    private static boolean isVerticalConflict(int routeIndex, int spacing, int axisCoordinate, long otherSeed, double currentCenter, double currentPriority, boolean continuous) {
        double otherPriority = routePriority(otherSeed, continuous);
        if (otherPriority <= currentPriority) {
            return false;
        }

        double smallestDistance = Math.abs(currentCenter - sampleVerticalCenter(routeIndex, spacing, axisCoordinate, otherSeed));
        if (smallestDistance >= MIN_ROUTE_SEPARATION) {
            for (int offset = -PARALLEL_CHECK_RADIUS; offset <= PARALLEL_CHECK_RADIUS; offset += PARALLEL_CHECK_STEP) {
                double sampledDistance = Math.abs(currentCenter - sampleVerticalCenter(routeIndex, spacing, axisCoordinate + offset, otherSeed));
                if (sampledDistance < smallestDistance) {
                    smallestDistance = sampledDistance;
                }
                if (smallestDistance < MIN_ROUTE_SEPARATION) {
                    return true;
                }
            }
            return false;
        }

        return true;
    }

    private static boolean isHorizontalConflict(int routeIndex, int spacing, int axisCoordinate, long otherSeed, double currentCenter, double currentPriority, boolean continuous) {
        double otherPriority = routePriority(otherSeed, continuous);
        if (otherPriority <= currentPriority) {
            return false;
        }

        double smallestDistance = Math.abs(currentCenter - sampleHorizontalCenter(routeIndex, spacing, axisCoordinate, otherSeed));
        if (smallestDistance >= MIN_ROUTE_SEPARATION) {
            for (int offset = -PARALLEL_CHECK_RADIUS; offset <= PARALLEL_CHECK_RADIUS; offset += PARALLEL_CHECK_STEP) {
                double sampledDistance = Math.abs(currentCenter - sampleHorizontalCenter(routeIndex, spacing, axisCoordinate + offset, otherSeed));
                if (sampledDistance < smallestDistance) {
                    smallestDistance = sampledDistance;
                }
                if (smallestDistance < MIN_ROUTE_SEPARATION) {
                    return true;
                }
            }
            return false;
        }

        return true;
    }

    private static double routePriority(long routeSeed, boolean continuous) {
        double priority = unitDouble(routeSeed ^ 0x27BB2EE687B0B0FDL);
        if (continuous) {
            priority += PRIMARY_PRIORITY_BIAS;
        }
        return priority;
    }

    private static double sampleVerticalCenter(int routeIndex, int spacing, int z, long routeSeed) {
        int baseX = routeIndex * spacing + rangedInt(routeSeed ^ 0x9E3779B97F4A7C15L, -26, 26);
        return baseX + meander(z, routeSeed);
    }

    private static double sampleHorizontalCenter(int routeIndex, int spacing, int x, long routeSeed) {
        int baseZ = routeIndex * spacing + rangedInt(routeSeed ^ 0xD1B54A32D192ED03L, -26, 26);
        return baseZ + meander(x, routeSeed);
    }

    private static WidthProfile sampleWidthProfile(int axisCoordinate, long routeSeed, boolean continuous) {
        if (continuous) {
            return new WidthProfile(1.0D, 1.0D, 1.0D);
        }

        double routeActivation = samplePositiveNoise(axisCoordinate + rangedInt(routeSeed ^ 0xC6BC279692B5CC83L, -52, 52), routeSeed ^ 0xDB4F0B9175AE2165L, 248.0D);
        if (routeActivation < SECONDARY_THRESHOLD) {
            return WidthProfile.NONE;
        }

        int nodeIndex = floorDiv(axisCoordinate, SECONDARY_NODE_SPACING);
        double bestInfluence = 0.0D;
        double bestCoreScale = 0.0D;
        double bestEdgeScale = 0.0D;

        for (int candidateOffset = -1; candidateOffset <= 1; candidateOffset++) {
            int candidateIndex = nodeIndex + candidateOffset;
            long nodeSeed = hash1D(candidateIndex, routeSeed ^ 0x165667B19E3779F9L);
            int center = candidateIndex * SECONDARY_NODE_SPACING + rangedInt(nodeSeed ^ 0x27BB2EE687B0B0FDL, -108, 108);
            int totalLength = 184 + rangedInt(nodeSeed ^ 0xE7037ED1A0B428DBL, 0, 112);
            int coreInset = 10 + rangedInt(nodeSeed ^ 0xA0761D6478BD642FL, 0, 18);

            int edgeStart = center - (totalLength / 2);
            int edgeEnd = center + (totalLength / 2);
            int coreStart = edgeStart + coreInset;
            int coreEnd = edgeEnd - coreInset;

            if (axisCoordinate < edgeStart || axisCoordinate > edgeEnd) {
                continue;
            }

            double edgeScale;
            if (axisCoordinate < coreStart) {
                edgeScale = smoothStep(edgeStart, Math.min(coreStart, edgeStart + SECONDARY_EDGE_FADE), axisCoordinate);
            } else if (axisCoordinate > coreEnd) {
                edgeScale = 1.0D - smoothStep(Math.max(coreEnd, edgeEnd - SECONDARY_EDGE_FADE), edgeEnd, axisCoordinate);
            } else {
                edgeScale = 1.0D;
            }

            double coreScale;
            if (axisCoordinate < coreStart || axisCoordinate > coreEnd) {
                coreScale = 0.0D;
            } else {
                int coreFade = Math.max(4, Math.min(11, (coreEnd - coreStart) / 5));
                if (axisCoordinate < coreStart + coreFade) {
                    coreScale = smoothStep(coreStart, coreStart + coreFade, axisCoordinate);
                } else if (axisCoordinate > coreEnd - coreFade) {
                    coreScale = 1.0D - smoothStep(coreEnd - coreFade, coreEnd, axisCoordinate);
                } else {
                    coreScale = 1.0D;
                }
            }

            double influence = Math.max(coreScale, edgeScale * 0.9D);
            if (influence > bestInfluence) {
                bestInfluence = influence;
                bestCoreScale = coreScale;
                bestEdgeScale = edgeScale;
            }
        }

        if (bestEdgeScale <= 0.0D) {
            return WidthProfile.NONE;
        }

        return new WidthProfile(bestCoreScale, bestEdgeScale, bestInfluence);
    }

    private static double meander(int axisCoordinate, long seed) {
        double macroWarp = sampleSignedNoise(axisCoordinate + 13.0D, seed ^ 0xF1357AEA2E62A9C5L, 176.0D) * 34.0D;
        double warpedCoordinate = axisCoordinate + macroWarp;
        double broadCurve = sampleSignedNoise(warpedCoordinate, seed ^ 0x94D049BB133111EBL, 246.0D) * 28.0D;
        double mediumCurve = sampleSignedNoise(warpedCoordinate + 29.0D, seed ^ 0xBF58476D1CE4E5B9L, 88.0D) * 11.5D;
        double localCurve = sampleSignedNoise(warpedCoordinate - 17.0D, seed ^ 0xD6E8FEB86659FD93L, 29.0D) * 4.2D;
        double fineCurve = sampleSignedNoise(warpedCoordinate + 7.0D, seed ^ 0xA24BAED4963EE407L, 11.0D) * 1.35D;
        return broadCurve + mediumCurve + localCurve + fineCurve;
    }

    private static double samplePositiveNoise(double coordinate, long seed, double scale) {
        return (sampleSignedNoise(coordinate, seed, scale) * 0.5D) + 0.5D;
    }

    private static double sampleSignedNoise(double coordinate, long seed, double scale) {
        double scaledCoordinate = coordinate / scale;
        int baseCell = (int) Math.floor(scaledCoordinate);
        double localProgress = scaledCoordinate - Math.floor(scaledCoordinate);
        double previousValue = centeredUnitDouble(hash1D(baseCell, seed));
        double nextValue = centeredUnitDouble(hash1D(baseCell + 1, seed));
        double smoothProgress = localProgress * localProgress * (3.0D - (2.0D * localProgress));
        return previousValue + ((nextValue - previousValue) * smoothProgress);
    }

    public static long hash2D(int x, int z) {
        long mixed = 0x9E3779B97F4A7C15L;
        mixed ^= (long) x * 0x632BE59BD9B4E019L;
        mixed ^= (long) z * 0x85157AF5D66D3E39L;
        mixed ^= mixed >>> 33;
        mixed *= 0xFF51AFD7ED558CCDL;
        mixed ^= mixed >>> 33;
        mixed *= 0xC4CEB9FE1A85EC53L;
        mixed ^= mixed >>> 33;
        return mixed;
    }

    private static long hash1D(int value, long seed) {
        long mixed = seed ^ ((long) value * 0x9E3779B97F4A7C15L);
        mixed ^= mixed >>> 30;
        mixed *= 0xBF58476D1CE4E5B9L;
        mixed ^= mixed >>> 27;
        mixed *= 0x94D049BB133111EBL;
        mixed ^= mixed >>> 31;
        return mixed;
    }

    private static int rangedInt(long seed, int minInclusive, int maxInclusive) {
        int range = (maxInclusive - minInclusive) + 1;
        return minInclusive + (int) Math.floor(unitDouble(seed) * range);
    }

    private static double unitDouble(long seed) {
        return (double) ((seed >>> 11) & ((1L << 53) - 1)) / (double) (1L << 53);
    }

    private static double centeredUnitDouble(long seed) {
        return (unitDouble(seed) * 2.0D) - 1.0D;
    }

    private static double smoothStep(double edge0, double edge1, double value) {
        if (edge0 >= edge1) {
            return value >= edge1 ? 1.0D : 0.0D;
        }

        double scaled = clamp01((value - edge0) / (edge1 - edge0));
        return scaled * scaled * (3.0D - (2.0D * scaled));
    }

    private static double clamp01(double value) {
        if (value < 0.0D) {
            return 0.0D;
        }
        if (value > 1.0D) {
            return 1.0D;
        }
        return value;
    }

    private static int floorDiv(int value, int divisor) {
        int quotient = value / divisor;
        int remainder = value % divisor;
        if (remainder != 0 && ((remainder < 0) != (divisor < 0))) {
            quotient--;
        }
        return quotient;
    }

    public enum RoadAxis {
        NONE,
        HORIZONTAL,
        VERTICAL
    }

    public enum BranchType {
        NONE,
        FARM,
        WINDMILL,
        HOUSE
    }

    public record RoadSample(boolean core, boolean edge, float influence, RoadAxis axis) {
        public static final RoadSample NONE = new RoadSample(false, false, 0.0F, RoadAxis.NONE);
    }

    public record BranchSample(BranchType type, boolean core, boolean dirt, boolean marker) {
        public static final BranchSample NONE = new BranchSample(BranchType.NONE, false, false, false);
    }

    private record RouteSample(double distance, double coreHalfWidth, double edgeHalfWidth, double influence, RoadAxis axis) {
        private static final RouteSample NONE = new RouteSample(Double.MAX_VALUE, 0.0D, 0.0D, 0.0D, RoadAxis.NONE);
    }

    private record WidthProfile(double coreScale, double edgeScale, double influence) {
        private static final WidthProfile NONE = new WidthProfile(0.0D, 0.0D, 0.0D);
    }
}