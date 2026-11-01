package net.satisfy.harvestfall.core.world.biome.surface;

import static net.satisfy.harvestfall.core.world.biome.surface.RoadNetwork.*;
import static net.satisfy.harvestfall.core.world.biome.surface.FarmLayout.*;
import static net.satisfy.harvestfall.core.world.biome.surface.RoadNoise.*;
import static net.satisfy.harvestfall.core.world.biome.surface.HarvestfallRoadLayer.*;

final class FarmGround {
    private FarmGround() {
    }

    static final double FIELD_START = ROAD_MAX_HALF_WIDTH + BORDER_WIDTH + 1.75D;

    static final double HEDGE_HALF_WIDTH = 0.75D;

    static final double STRIPE_CHANCE = 0.5D;

    static final double STANDING_FADE = 3.0D;

    static Ground samplePlotGround(int x, int z, double px, double pz, Farm farm, Edge[] edges) {
        if (!farm.present()) {
            return Ground.NONE;
        }
        boolean roadside = false;
        for (Edge edge : edges) {
            if (edge.distance() < FIELD_START) {
                return Ground.NONE;
            }
            if (edge.distance() < FIELD_START + HEDGE_HALF_WIDTH * 2.0D) {
                roadside = true;
            }
        }

        double worldX = x + 0.5D;
        double worldZ = z + 0.5D;
        Plot[] plots = farm.plots();
        for (int index = 0; index < plots.length; index++) {
            Plot plot = plots[index];
            double inside = plotInside(plot, worldX, worldZ);
            if (inside <= 0.0D) {
                continue;
            }
            for (int other = 0; other < plots.length && !roadside; other++) {
                if (other != index && plotInside(plots[other], worldX, worldZ) > -HEDGE_HALF_WIDTH * 2.0D) {
                    roadside = true;
                }
            }

            double cellRoll = unitDouble(hash2D(x, z) ^ 0x6C8E9CF570932BD5L);
            if (roadside || inside < HEDGE_HALF_WIDTH * 2.0D) {
                if (plot.type() == FieldType.WHEAT) {
                    return cellRoll < 0.06D ? Ground.FIELD_EDGE_PARCHED : Ground.FIELD_EDGE_COARSE;
                }
                return cellRoll < 0.06D ? Ground.FIELD_EDGE_COARSE : Ground.FIELD_EDGE_PARCHED;
            }

            return switch (plot.type()) {
                case WHEAT -> Ground.FIELD_WHEAT;
                case SPENT -> isStriped(x, z, plot) || isPatch(x, z, plot, 0.62D) ? Ground.FIELD_PARCHED : Ground.FIELD_SPENT;
                case PARCHED -> isPatch(x, z, plot, 0.58D) ? Ground.FIELD_SPENT : Ground.FIELD_PARCHED;
                case HALF_SPENT -> isStanding(x, z, plot) ? Ground.FIELD_WHEAT : isPatch(x, z, plot, 0.66D) ? Ground.FIELD_PARCHED : Ground.FIELD_SPENT;
                case HALF_PARCHED -> isStanding(x, z, plot) ? Ground.FIELD_WHEAT : isPatch(x, z, plot, 0.62D) ? Ground.FIELD_SPENT : Ground.FIELD_PARCHED;
            };
        }
        return Ground.NONE;
    }

    static boolean isStriped(int x, int z, Plot plot) {
        if (unitDouble(plot.seed() ^ 0x452821E638D01377L) >= STRIPE_CHANCE) {
            return false;
        }
        double across = (x * plot.cos()) + (z * plot.sin());
        return Math.floorMod((int) Math.floor(across), 4) == 0;
    }

    static boolean isStanding(int x, int z, Plot plot) {
        double px = x + 0.5D;
        double pz = z + 0.5D;
        double offset = centeredUnitDouble(plot.seed() ^ 0x62B97A3CF8E8C1A5L) * plot.radiusA() * 0.4D;
        double along = ((px - plot.x()) * plot.cos()) + ((pz - plot.z()) * plot.sin());
        double signed = unitDouble(plot.seed() ^ 0x6C62272E07BB0142L) < 0.5D ? along - offset : offset - along;
        signed += sampleSignedNoise2D(px, pz, 7.0D, plot.seed() ^ 0x2B7E151628AED2A6L) * 4.5D;
        signed += sampleSignedNoise2D(px, pz, 2.5D, plot.seed() ^ 0x3C6EF372FE94F82BL) * 1.8D;
        double chance = clamp01((signed + STANDING_FADE) / (STANDING_FADE * 2.0D));
        chance = chance * chance * (3.0D - (2.0D * chance));
        return unitDouble(hash2D(x, z) ^ plot.seed() ^ 0x1F83D9ABFB41BD6BL) < chance;
    }

    static boolean isPatch(int x, int z, Plot plot, double threshold) {
        double px = x + 0.5D;
        double pz = z + 0.5D;
        double noise = sampleValueNoise2D(px, pz, 9.0D, plot.seed() ^ 0x9B05688C2B3E6C1FL) * 0.75D
                + sampleValueNoise2D(px, pz, 3.0D, plot.seed() ^ 0x510E527FADE682D1L) * 0.25D;
        double dither = (unitDouble(hash2D(x, z) ^ plot.seed() ^ 0x5BE0CD19137E2179L) - 0.5D) * 0.12D;
        return noise + dither > threshold;
    }

    static FarmSample sampleFarm(int x, int z, double px, double pz, Farm farm) {
        if (!farm.present()) {
            return FarmSample.NONE;
        }

        double relativeX = px - farm.yardX();
        double relativeZ = pz - farm.yardZ();
        double yardDistance = Math.sqrt((relativeX * relativeX) + (relativeZ * relativeZ));
        if (farm.town()) {
            return sampleTown(x, z, px, pz, farm, relativeX, relativeZ);
        }
        boolean house = farm.type() == BranchType.HOUSE || farm.type() == BranchType.WINDMILL;
        boolean marker = x == farm.markerX() && z == farm.markerZ();
        BranchType markerType = marker ? farm.type() : BranchType.NONE;
        if (farm.type() == BranchType.WINDMILL) {
            double padX = x + 0.5D - (farm.markerX() + 0.5D);
            double padZ = z + 0.5D - (farm.markerZ() + 0.5D);
            double padDistance = Math.sqrt((padX * padX) + (padZ * padZ));
            double padRadius = WINDMILL_PAD + ((sampleValueNoise2D(x, z, 2.0D, farm.seed() ^ 0x243F6A8885A308D3L) - 0.5D) * 1.5D);
            if (marker || padDistance <= padRadius) {
                double roll = unitDouble(hash2D(x, z) ^ 0x2127599BF4325C37L);
                return new FarmSample(roll < 0.75D ? Ground.PATH_DIRT : Ground.PATH_COARSE, markerType, FarmZone.CLEAR);
            }
        }
        WaterTower tower = farm.tower();
        if (tower.present()) {
            double padX = x - tower.x();
            double padZ = z - tower.z();
            double padRadius = WATER_TOWER_PAD + ((sampleValueNoise2D(x, z, 2.0D, tower.seed() ^ 0x243F6A8885A308D3L) - 0.5D) * 1.5D);
            if ((padX * padX) + (padZ * padZ) <= padRadius * padRadius) {
                double roll = unitDouble(hash2D(x, z) ^ 0x2127599BF4325C37L);
                return new FarmSample(roll < 0.6D ? Ground.PATH_DIRT : Ground.PATH_COARSE, BranchType.NONE, FarmZone.CLEAR);
            }
        }
        if (yardDistance > FARM_SETBACK + DRIVE_CLEARANCE + 8.0D) {
            return FarmSample.NONE;
        }

        double clearance = house ? HOUSE_YARD_CLEARANCE : YARD_CLEARANCE;
        double radius = (house ? HOUSE_YARD_RADIUS : YARD_RADIUS) + ((sampleValueNoise2D(x, z, 3.0D, farm.seed() ^ 0x5BE0CD19137E2179L) - 0.5D) * 2.0D);
        if (yardDistance <= radius) {
            double roll = unitDouble(hash2D(x, z) ^ 0x2127599BF4325C37L);
            Ground ground = yardDistance <= radius - 1.5D ? (roll < 0.85D ? Ground.PATH_DIRT : Ground.PATH_COARSE) : (roll < 0.5D ? Ground.PATH_DIRT : Ground.PATH_COARSE);
            return new FarmSample(ground, markerType, FarmZone.CLEAR);
        }
        if (marker) {
            return new FarmSample(Ground.PATH_DIRT, markerType, FarmZone.CLEAR);
        }
        if (yardDistance <= radius + 1.5D) {
            Ground ground = sampleTrackGround(x, z, yardDistance, radius, 1.5D, 0.16D);
            if (ground != Ground.NONE) {
                return new FarmSample(ground, BranchType.NONE, FarmZone.CLEAR);
            }
        }

        double driveDistance = driveDistance(farm, relativeX, relativeZ);
        if (driveDistance <= DRIVE_HALF_WIDTH + BORDER_WIDTH + DRIVE_FADE) {
            Ground ground = sampleTrackGround(x, z, driveDistance, DRIVE_HALF_WIDTH, DRIVE_FADE, 0.16D);
            if (ground != Ground.NONE) {
                return new FarmSample(ground, BranchType.NONE, FarmZone.CLEAR);
            }
        }

        if (yardDistance <= radius + clearance || driveDistance <= DRIVE_CLEARANCE) {
            return new FarmSample(Ground.NONE, BranchType.NONE, FarmZone.CLEAR);
        }
        if (yardDistance <= radius + clearance + 1.0D || driveDistance <= DRIVE_CLEARANCE + 1.0D) {
            return new FarmSample(Ground.NONE, BranchType.NONE, FarmZone.BORDER);
        }
        return FarmSample.NONE;
    }

    static FarmSample sampleTown(int x, int z, double px, double pz, Farm farm, double relativeX, double relativeZ) {
        double forward = (relativeX * farm.normalX()) + (relativeZ * farm.normalZ());
        double lateral = (relativeX * -farm.normalZ()) + (relativeZ * farm.normalX());
        double reach = Math.abs(farm.bend()) + 1.0D + DRIVE_HALF_WIDTH + STREET_FRONT_GAP + 3.0D + (Math.max(MINE_LOT_RADIUS, BUILDING_LOT_RADIUS) * 2.0D) + TOWN_CLEARANCE + 1.0D;
        if (forward < -STREET_TAIL - reach || forward > farm.setback() + reach || Math.abs(lateral) > reach + farm.alley().length()) {
            return FarmSample.NONE;
        }

        boolean nearTown = false;
        for (Lot lot : farm.lots()) {
            if (x == lot.markerX() && z == lot.markerZ()) {
                return new FarmSample(Ground.PATH_DIRT, lot.type(), FarmZone.CLEAR);
            }
            double lotDistance = Math.sqrt(squaredDistance(px, pz, lot.x(), lot.z()));
            if (lot.type() == BranchType.MINE && lotDistance <= lot.radius()) {
                double roll = unitDouble(hash2D(x, z) ^ 0x14057B7EF767814FL);
                return new FarmSample(roll < 0.8D ? Ground.PATH_DIRT : Ground.PATH_COARSE, BranchType.NONE, FarmZone.CLEAR);
            }
            if (segmentDistance(forward, lateral, lot.anchorForward(), lot.anchorLateral(), lot.forward(), lot.lateral()) <= LANE_HALF_WIDTH) {
                return new FarmSample(unitDouble(hash2D(x, z) ^ 0x14057B7EF767814FL) < 0.85D ? Ground.PATH : Ground.PATH_COARSE, BranchType.NONE, FarmZone.CLEAR);
            }
            if (lotDistance <= lot.radius() + TOWN_CLEARANCE) {
                nearTown = true;
            }
        }

        double streetDistance = streetDistance(farm, forward, lateral);
        double taper = streetTaper(farm, forward, lateral);
        double halfWidth = DRIVE_HALF_WIDTH * (STREET_MIN_WIDTH + (1.0D - STREET_MIN_WIDTH) * taper);
        if (streetDistance <= halfWidth + BORDER_WIDTH + DRIVE_FADE) {
            Ground ground = sampleTrackGround(x, z, streetDistance, halfWidth, DRIVE_FADE, 0.16D);
            boolean worn = taper < 1.0D && unitDouble(hash2D(x, z) ^ 0x2545F4914F6CDD1DL) > STREET_MIN_KEEP + (1.0D - STREET_MIN_KEEP) * taper;
            if (ground != Ground.NONE && !worn) {
                return new FarmSample(ground, BranchType.NONE, FarmZone.CLEAR);
            }
        }
        if (nearTown || streetDistance <= DRIVE_CLEARANCE) {
            return new FarmSample(Ground.NONE, BranchType.NONE, FarmZone.CLEAR);
        }
        return FarmSample.NONE;
    }

    enum FarmZone {
        NONE,
        BORDER,
        CLEAR
    }

    record FarmSample(Ground ground, BranchType marker, FarmZone zone) {
        static final FarmSample NONE = new FarmSample(Ground.NONE, BranchType.NONE, FarmZone.NONE);
    }
}
