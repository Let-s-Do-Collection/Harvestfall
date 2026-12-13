package net.satisfy.harvestfall.core.world.biome.surface;

import net.satisfy.harvestfall.core.world.biome.HarvestfallRegions;
import java.util.ArrayList;
import java.util.List;

import static net.satisfy.harvestfall.core.world.biome.surface.RoadNetwork.*;
import static net.satisfy.harvestfall.core.world.biome.surface.FarmGround.*;
import static net.satisfy.harvestfall.core.world.biome.surface.RoadNoise.*;
import static net.satisfy.harvestfall.core.world.biome.surface.HarvestfallRoadLayer.*;

final class FarmLayout {
    private FarmLayout() {
    }

    static final double PLOT_REGION_MARGIN = 20.0D;

    static final int PLOT_MIN = 3;

    static final int PLOT_MAX = 5;

    static final double PLOT_MIN_RADIUS = 26.0D;

    static final double PLOT_MAX_RADIUS = 42.0D;

    static final double PLOT_WOBBLE = 0.22D;

    static final double PLOT_RAGGED = 0.06D;

    static final double PLOT_YARD_KEEP = 8.0D;

    static final double PLOT_SPREAD = 8.0D;

    static final double PLOT_GAP = 2.0D;

    static final double PLOT_PACKING = 0.8D;

    static final double PLOT_DRIVE_GAP = 0.6D;

    static final double PLOT_ROAD_OVERLAP = 0.2D;

    static final double FARM_CHANCE = 0.71D;

    static final double WINDMILL_CHANCE = 0.33D;

    static final double FARM_SETBACK = 31.0D;

    static final double FARM_MIN_SITE_DISTANCE = 40.0D;

    static final double YARD_RADIUS = 5.5D;

    static final double YARD_CLEARANCE = 6.0D;

    static final double HOUSE_YARD_RADIUS = 7.5D;

    static final double WINDMILL_PAD = 7.5D;

    static final double WINDMILL_ROAD_CLEARANCE = 16.0D;

    static final double WINDMILL_DRIVE_CLEARANCE = 22.0D;

    static final double WINDMILL_SPACING = 128.0D;

    static final int WINDMILL_SPOT_STEPS = 8;

    static final double WINDMILL_SPOT_REACH = 0.35D;

    static final double HOUSE_YARD_CLEARANCE = 16.0D;

    static final double TOWN_SETBACK = 48.0D;

    static final double STREET_TAIL = 130.0D;

    static final double STREET_END = 12.0D;

    static final double STREET_TAPER = 14.0D;

    static final double STREET_MIN_WIDTH = 0.3D;

    static final double STREET_MIN_KEEP = 0.25D;

    static final double STREET_LOT_STEP = 15.0D;

    static final double STREET_LOT_START = 22.0D;

    static final double STREET_FRONT_GAP = 7.0D;

    static final double BUILDING_LOT_RADIUS = 11.5D;

    static final double MINE_LOT_RADIUS = 11.0D;

    static final double LOT_PUSH = 2.0D;

    static final int LOT_PUSH_STEPS = 10;

    static final double LANE_HALF_WIDTH = 1.5D;

    static final double TOWN_CLEARANCE = 6.0D;

    static final int TOWN_MIN_EXTRAS = 6;

    static final double TOWN_LAMP_START = 6.0D;

    static final double TOWN_LAMP_STEP = 11.0D;

    static final double TOWN_LAMP_GAP = 1.5D;

    static final double TOWN_FENCE_GAP = 2.0D;

    static final double TOWN_FENCE_OPENING = 0.9D;

    static final double DRIVE_HALF_WIDTH = 2.0D;

    static final double DRIVE_FADE = 1.5D;

    static final double DRIVE_CLEARANCE = 4.0D;

    static double plotInside(Plot plot, double worldX, double worldZ) {
        double dx = worldX - plot.x();
        double dz = worldZ - plot.z();
        if ((dx * dx) + (dz * dz) > (plot.bound() + 3.0D) * (plot.bound() + 3.0D)) {
            return -Double.MAX_VALUE;
        }
        double u = ((dx * plot.cos()) + (dz * plot.sin())) / plot.radiusA();
        double v = ((dz * plot.cos()) - (dx * plot.sin())) / plot.radiusB();
        double distance = Math.sqrt((u * u) + (v * v));
        double ringX = distance > 1.0E-6D ? u / distance : 1.0D;
        double ringZ = distance > 1.0E-6D ? v / distance : 0.0D;
        double outline = 1.0D + (sampleSignedNoise2D((ringX * 1.6D) + 7.0D, (ringZ * 1.6D) + 7.0D, 1.0D, plot.seed() ^ 0x71374491B5C0FBCFL) * PLOT_WOBBLE)
                + (sampleSignedNoise2D(worldX, worldZ, 9.0D, plot.seed() ^ 0x5BE0CD19137E2179L) * PLOT_RAGGED);
        return (outline - distance) * plot.radiusB();
    }

    static Plot[] computePlots(Site home, Site[] sites, double yardX, double yardZ, double normalX, double normalZ) {
        long seed = home.seed() ^ 0x3956C25BF348B538L;
        int count = PLOT_MIN + rangedInt(seed, 0, PLOT_MAX - PLOT_MIN);
        double driveAngle = Math.atan2(normalZ, normalX);
        List<Plot> plots = new ArrayList<>();
        int attempts = count * 16;
        for (int attempt = 0; attempt < attempts && plots.size() < count; attempt++) {
            long plotSeed = hash1D(attempt, seed);
            double shrink = 1.0D - (0.5D * attempt / attempts);
            double angle = driveAngle + PLOT_DRIVE_GAP + (unitDouble(plotSeed ^ 0x9216D5D98979FB1BL) * ((Math.PI * 2.0D) - (PLOT_DRIVE_GAP * 2.0D)));
            double radiusA = (PLOT_MIN_RADIUS + (unitDouble(plotSeed ^ 0xD1310BA698DFB5ACL) * (PLOT_MAX_RADIUS - PLOT_MIN_RADIUS))) * shrink;
            double radiusB = radiusA * (0.7D + (unitDouble(plotSeed ^ 0x2FFD72DBD01ADFB7L) * 0.25D));
            double bound = radiusA * (1.0D + PLOT_WOBBLE + PLOT_RAGGED) + 1.0D;
            double distance = PLOT_YARD_KEEP + radiusA + (unitDouble(plotSeed ^ 0xA4093822299F31D0L) * PLOT_SPREAD);
            double centerX = yardX + (Math.cos(angle) * distance);
            double centerZ = yardZ + (Math.sin(angle) * distance);
            if (distanceToParcelEdge(centerX, centerZ, home, sites) < (radiusB * PLOT_ROAD_OVERLAP) + FIELD_START) {
                continue;
            }
            double driveForward = clamp01((((centerX - yardX) * normalX) + ((centerZ - yardZ) * normalZ)) / FARM_SETBACK) * FARM_SETBACK;
            double driveX = yardX + (normalX * driveForward);
            double driveZ = yardZ + (normalZ * driveForward);
            if (Math.sqrt(squaredDistance(centerX, centerZ, driveX, driveZ)) < radiusB + DRIVE_CLEARANCE + DRIVE_HALF_WIDTH + 2.0D) {
                continue;
            }
            double worldX = centerX;
            double worldZ = centerZ;
            for (int iteration = 0; iteration < 4; iteration++) {
                worldX += centerX - warpedX(worldX, worldZ);
                worldZ += centerZ - warpedZ(worldX, worldZ);
            }
            boolean overlaps = false;
            for (Plot other : plots) {
                if (Math.sqrt(squaredDistance(worldX, worldZ, other.x(), other.z())) < ((radiusA + other.radiusA()) * PLOT_PACKING) + PLOT_GAP) {
                    overlaps = true;
                    break;
                }
            }
            if (overlaps || HarvestfallRegions.edgeDistance((int) Math.floor(worldX), (int) Math.floor(worldZ)) < bound + PLOT_REGION_MARGIN
                    || !HarvestfallRegions.isBuildable((int) Math.floor(worldX), (int) Math.floor(worldZ))) {
                continue;
            }
            double rotation = unitDouble(plotSeed ^ 0xBE5466CF34E90C6CL) * Math.PI;
            FieldType type = FieldType.select(unitDouble(plotSeed ^ 0xCBBB9D5DC1059ED8L));
            plots.add(new Plot(worldX, worldZ, radiusA, radiusB, bound, Math.cos(rotation), Math.sin(rotation), plotSeed, type));
        }
        return plots.toArray(new Plot[0]);
    }

    static Farm farmFor(Site home) {
        return cached(caches().farms, home.id(), key -> spaceWindmill(home, layoutFor(home)));
    }

    static Farm layoutFor(Site home) {
        return cached(caches().layouts, home.id(), key -> computeFarm(home));
    }

    static Farm spaceWindmill(Site home, Farm farm) {
        if (farm.type() != BranchType.WINDMILL) {
            return farm;
        }
        double priority = windmillPriority(home);
        for (Site other : nearbySites(home.x(), home.z())) {
            if (other.id() == home.id()) {
                continue;
            }
            Farm neighbour = layoutFor(other);
            if (neighbour.type() != BranchType.WINDMILL || squaredDistance(farm.markerX(), farm.markerZ(), neighbour.markerX(), neighbour.markerZ()) >= WINDMILL_SPACING * WINDMILL_SPACING) {
                continue;
            }
            double otherPriority = windmillPriority(other);
            if (otherPriority < priority || (otherPriority == priority && other.id() < home.id())) {
                return asHouse(farm);
            }
        }
        return farm;
    }

    static double windmillPriority(Site site) {
        return unitDouble(site.seed() ^ 0x8BB84B93962EACC9L);
    }

    static Farm asHouse(Farm farm) {
        double[] yard = unwarp(farm.yardX(), farm.yardZ());
        return new Farm(true, farm.yardX(), farm.yardZ(), farm.normalX(), farm.normalZ(), farm.bend(), farm.seed(), BranchType.HOUSE, (int) Math.floor(yard[0]), (int) Math.floor(yard[1]), farm.plots(), farm.setback(), farm.lots(), farm.alley(), farm.tail());
    }

    static Farm computeFarm(Site home) {
        boolean town = isTownSite(home);
        if (!town && unitDouble(home.seed() ^ 0xE7037ED1A0B428DBL) >= FARM_CHANCE) {
            return Farm.NONE;
        }

        Site[] sites = nearbySites(home.x(), home.z());
        double setback = town ? TOWN_SETBACK : FARM_SETBACK;
        List<double[]> candidates = new ArrayList<>();
        for (Site other : sites) {
            if (other.id() == home.id()) {
                continue;
            }
            double dx = other.x() - home.x();
            double dz = other.z() - home.z();
            double length = Math.sqrt((dx * dx) + (dz * dz));
            double midX = (home.x() + other.x()) * 0.5D;
            double midZ = (home.z() + other.z()) * 0.5D;
            if ((town || length * 0.5D >= FARM_MIN_SITE_DISTANCE) && isOnVoronoiEdge(midX, midZ, home, other, sites)) {
                candidates.add(new double[]{length * 0.5D, dx / length, dz / length, midX, midZ});
            }
        }
        candidates.sort((a, b) -> Double.compare(a[0], b[0]));

        double normalX = 0.0D;
        double normalZ = 0.0D;
        double yardX = 0.0D;
        double yardZ = 0.0D;
        boolean found = false;
        for (double[] candidate : candidates) {
            yardX = candidate[3] - (candidate[1] * setback);
            yardZ = candidate[4] - (candidate[2] * setback);
            double[] yardWorld = unwarp(yardX, yardZ);
            if (HarvestfallRegions.isBuildable((int) Math.floor(yardWorld[0]), (int) Math.floor(yardWorld[1]))) {
                normalX = candidate[1];
                normalZ = candidate[2];
                found = true;
                break;
            }
        }
        if (!found) {
            return Farm.NONE;
        }
        double bend = (unitDouble(home.seed() ^ 0xA0761D6478BD642FL) * 2.0D - 1.0D) * 5.0D;
        if (town) {
            Alley[] alley = new Alley[1];
            Lot[] lots = computeLots(home.seed(), yardX, yardZ, normalX, normalZ, bend, setback, alley);
            return new Farm(true, yardX, yardZ, normalX, normalZ, bend, home.seed(), BranchType.NONE, 0, 0, new Plot[0], setback, lots, alley[0], streetTail(lots));
        }
        BranchType type = unitDouble(home.seed() ^ 0x94D049BB133111EBL) < WINDMILL_CHANCE ? BranchType.WINDMILL : BranchType.HOUSE;

        double markerX = yardX;
        double markerZ = yardZ;
        for (int iteration = 0; iteration < 4; iteration++) {
            markerX += yardX - warpedX(markerX, markerZ);
            markerZ += yardZ - warpedZ(markerX, markerZ);
        }
        Plot[] plots = computePlots(home, sites, yardX, yardZ, normalX, normalZ);
        if (type == BranchType.WINDMILL) {
            double[] spot = windmillSpot(plots, home, sites, yardX, yardZ, normalX, normalZ, setback);
            if (spot == null) {
                type = BranchType.HOUSE;
            } else {
                markerX = spot[0];
                markerZ = spot[1];
            }
        }

        return new Farm(true, yardX, yardZ, normalX, normalZ, bend, home.seed(), type, (int) Math.floor(markerX), (int) Math.floor(markerZ), plots, setback, new Lot[0], Alley.NONE, -STREET_TAIL);
    }

    static double[] windmillSpot(Plot[] plots, Site home, Site[] sites, double yardX, double yardZ, double normalX, double normalZ, double setback) {
        double[] best = null;
        double bestArea = 0.0D;
        for (Plot plot : plots) {
            double area = plot.radiusA() * plot.radiusB();
            if (area <= bestArea) {
                continue;
            }
            for (int step = 0; step <= WINDMILL_SPOT_STEPS; step++) {
                double offset = step == 0 ? 0.0D : plot.radiusB() * WINDMILL_SPOT_REACH;
                double angle = step * (Math.PI * 2.0D / WINDMILL_SPOT_STEPS);
                double spotX = plot.x() + (Math.cos(angle) * offset);
                double spotZ = plot.z() + (Math.sin(angle) * offset);
                if (windmillFits(plot, spotX, spotZ, home, sites, yardX, yardZ, normalX, normalZ, setback)) {
                    best = new double[]{spotX, spotZ};
                    bestArea = area;
                    break;
                }
            }
        }
        return best;
    }

    static boolean windmillFits(Plot plot, double worldX, double worldZ, Site home, Site[] sites, double yardX, double yardZ, double normalX, double normalZ, double setback) {
        if (plotInside(plot, worldX, worldZ) <= WINDMILL_PAD + HEDGE_HALF_WIDTH * 2.0D
                || !HarvestfallRegions.isBuildable((int) Math.floor(worldX), (int) Math.floor(worldZ))) {
            return false;
        }
        double px = warpedX(worldX, worldZ);
        double pz = warpedZ(worldX, worldZ);
        return distanceToParcelEdge(px, pz, home, sites) >= WINDMILL_ROAD_CLEARANCE
                && segmentDistance(px, pz, yardX, yardZ, yardX + (normalX * setback), yardZ + (normalZ * setback)) >= WINDMILL_DRIVE_CLEARANCE;
    }

    static boolean isTownSite(Site home) {
        double[] world = unwarp(home.x(), home.z());
        double[] center = HarvestfallRegions.regionCenter((int) Math.floor(world[0]), (int) Math.floor(world[1]));
        if (center == null) {
            return false;
        }
        double townX = warpedX(center[0], center[1]);
        double townZ = warpedZ(center[0], center[1]);
        return nearestSite(nearbySites(townX, townZ), townX, townZ).id() == home.id();
    }

    static Lot[] computeLots(long seed, double yardX, double yardZ, double normalX, double normalZ, double bend, double setback, Alley[] alleyOut) {
        List<BranchType> pool = new ArrayList<>(List.of(BranchType.ARMORER, BranchType.MASON, BranchType.BLACKSMITH, BranchType.BUTCHER, BranchType.HOUSE_1, BranchType.HOUSE_2, BranchType.HOUSE_3));
        for (int index = pool.size() - 1; index > 0; index--) {
            int swap = (int) Math.floor(unitDouble(seed ^ (0x1F83D9ABFB41BD6BL * (index + 1))) * (index + 1));
            BranchType held = pool.get(index);
            pool.set(index, pool.get(swap));
            pool.set(swap, held);
        }
        List<BranchType> extras = new ArrayList<>();
        extras.add(BranchType.TOWNHOUSE);
        extras.addAll(pool.subList(0, rangedInt(seed ^ 0x5BE0CD19137E2179L, TOWN_MIN_EXTRAS, pool.size())));
        for (int index = extras.size() - 1; index > 0; index--) {
            int swap = (int) Math.floor(unitDouble(seed ^ (0x6A09E667F3BCC908L * (index + 1))) * (index + 1));
            BranchType held = extras.get(index);
            extras.set(index, extras.get(swap));
            extras.set(swap, held);
        }
        extras.add(extras.size() / 2, BranchType.MINE);

        Lot[] lots = new Lot[extras.size()];
        int firstSide = unitDouble(seed ^ 0x3F84D5B5B5470917L) < 0.5D ? 1 : -1;
        double start = setback - STREET_LOT_START;
        Alley alley = Alley.NONE;
        alleyOut[0] = alley;
        for (int index = 0; index < lots.length; index++) {
            BranchType type = extras.get(index);
            double radius = lotRadius(type);
            double offset = DRIVE_HALF_WIDTH + STREET_FRONT_GAP + radius + (unitDouble(seed ^ (0x9216D5D98979FB1BL * (index + 3))) * 3.0D);
            double jitter = centeredUnitDouble(seed ^ (0x3C6EF372FE94F82BL * (index + 7))) * 2.0D;
            double anchorForward = 0.0D;
            double anchorLateral = 0.0D;
            double forward = 0.0D;
            double lateral = 0.0D;
            double need = radius + DRIVE_HALF_WIDTH + STREET_FRONT_GAP;
            for (int push = 0; push < LOT_PUSH_STEPS; push++) {
                int side = index % 2 == 0 ? firstSide : -firstSide;
                forward = start - (index * STREET_LOT_STEP) + jitter;
                anchorForward = forward;
                anchorLateral = streetCurve(forward, bend, setback, seed);
                lateral = anchorLateral + (side * offset);
                if (!lotBlocked(forward, lateral, radius, need, lots, index, alley, bend, setback, seed)) {
                    break;
                }
                offset += LOT_PUSH;
            }
            double lotX = yardX + (normalX * forward) - (normalZ * lateral);
            double lotZ = yardZ + (normalZ * forward) + (normalX * lateral);
            double[] world = unwarp(lotX, lotZ);
            lots[index] = new Lot(lotX, lotZ, radius, (int) Math.floor(world[0]), (int) Math.floor(world[1]), type, anchorForward, anchorLateral, forward, lateral);
        }
        return lots;
    }

    static double lotRadius(BranchType type) {
        return switch (type) {
            case MINE -> MINE_LOT_RADIUS;
            case HOUSE_3 -> 7.0D;
            case HOUSE_1 -> 8.5D;
            case BLACKSMITH, HOUSE_2 -> 9.0D;
            case ARMORER -> 9.5D;
            case TOWNHOUSE, MASON -> 11.0D;
            default -> BUILDING_LOT_RADIUS;
        };
    }

    static boolean lotBlocked(double forward, double lateral, double radius, double need, Lot[] lots, int count, Alley alley, double bend, double setback, long seed) {
        if (setback - forward < need + ROAD_MAX_HALF_WIDTH) {
            return true;
        }
        if (streetDistance(alley, bend, setback, -STREET_TAIL, seed, forward, lateral) < need) {
            return true;
        }
        for (int other = 0; other < count; other++) {
            Lot lot = lots[other];
            if (Math.sqrt(squaredDistance(forward, lateral, lot.forward(), lot.lateral())) < radius + lot.radius() + TOWN_CLEARANCE) {
                return true;
            }
        }
        return false;
    }

    static FarmGate gateFor(Site home) {
        return cached(caches().gates, home.id(), key -> computeGate(home));
    }

    static FarmGate computeGate(Site home) {
        Farm farm = farmFor(home);
        if (!farm.present()) {
            return FarmGate.NONE;
        }

        double mouth = -1.0D;
        for (double forward = farm.setback() - 16.0D; forward <= farm.setback() + 4.0D; forward += 0.5D) {
            double px = farm.yardX() + (farm.normalX() * forward);
            double pz = farm.yardZ() + (farm.normalZ() * forward);
            Edge[] edges = collectEdges(px, pz, home, nearbySites(px, pz));
            if (edges.length > 0 && edges[0].distance() <= edges[0].coreHalfWidth() + BORDER_WIDTH) {
                mouth = forward;
                break;
            }
        }
        if (mouth < 0.0D) {
            return FarmGate.NONE;
        }

        double forward = mouth - 2.5D;
        double envelope = Math.sin(Math.PI * clamp01(forward / farm.setback()));
        double curve = (farm.bend() * envelope) + (sampleSignedNoise(forward, farm.seed() ^ 0xD6E8FEB86659FD93L, 9.0D) * 0.9D * envelope);
        double gateX = farm.yardX() + (farm.normalX() * forward) - (farm.normalZ() * curve);
        double gateZ = farm.yardZ() + (farm.normalZ() * forward) + (farm.normalX() * curve);
        double worldX = gateX;
        double worldZ = gateZ;
        for (int iteration = 0; iteration < 4; iteration++) {
            worldX += gateX - warpedX(worldX, worldZ);
            worldZ += gateZ - warpedZ(worldX, worldZ);
        }

        int roadX = 0;
        int roadZ = 0;
        if (Math.abs(farm.normalX()) >= Math.abs(farm.normalZ())) {
            roadX = farm.normalX() >= 0.0D ? 1 : -1;
        } else {
            roadZ = farm.normalZ() >= 0.0D ? 1 : -1;
        }
        int side = unitDouble(farm.seed() ^ 0x3F84D5B5B5470917L) < 0.5D ? 1 : -1;
        return new FarmGate(true, (int) Math.floor(worldX), (int) Math.floor(worldZ), roadX, roadZ, -roadZ * side, roadX * side, farm.seed());
    }

    static double streetDistance(Farm farm, double forward, double lateral) {
        return streetDistance(farm.alley(), farm.bend(), farm.setback(), farm.tail(), farm.seed(), forward, lateral);
    }

    static double streetDistance(Alley alley, double bend, double setback, double tail, long seed, double forward, double lateral) {
        double nearest = alley.length() > 0.0D
                ? segmentDistance(forward, lateral, alley.forward(), alley.lateral(), alley.forward() + (alley.dirForward() * alley.length()), alley.lateral() + (alley.dirLateral() * alley.length()))
                : Double.MAX_VALUE;
        if (forward < tail || forward > setback) {
            return nearest;
        }
        return Math.min(nearest, Math.abs(lateral - streetCurve(forward, bend, setback, seed)));
    }

    static double streetTaper(Farm farm, double forward, double lateral) {
        Alley alley = farm.alley();
        double main = forward < farm.tail() || forward > farm.setback() ? Double.MAX_VALUE : Math.abs(lateral - streetCurve(forward, farm.bend(), farm.setback(), farm.seed()));
        if (alley.length() > 0.0D) {
            double alleyEndForward = alley.forward() + (alley.dirForward() * alley.length());
            double alleyEndLateral = alley.lateral() + (alley.dirLateral() * alley.length());
            if (segmentDistance(forward, lateral, alley.forward(), alley.lateral(), alleyEndForward, alleyEndLateral) < main) {
                double along = ((forward - alley.forward()) * alley.dirForward()) + ((lateral - alley.lateral()) * alley.dirLateral());
                return clamp01((alley.length() - along) / STREET_TAPER);
            }
        }
        return clamp01((forward - farm.tail()) / STREET_TAPER);
    }

    static double streetTail(Lot[] lots) {
        double last = 0.0D;
        for (int index = 0; index < lots.length; index++) {
            last = Math.min(last, lots[index].anchorForward() - lots[index].radius());
        }
        return Math.max(-STREET_TAIL, last - STREET_END);
    }

    static double segmentDistance(double px, double pz, double ax, double az, double bx, double bz) {
        double dx = bx - ax;
        double dz = bz - az;
        double lengthSquared = (dx * dx) + (dz * dz);
        double t = lengthSquared > 0.0D ? clamp01((((px - ax) * dx) + ((pz - az) * dz)) / lengthSquared) : 0.0D;
        return Math.sqrt(squaredDistance(px, pz, ax + (dx * t), az + (dz * t)));
    }

    static double streetCurve(double forward, double bend, double setback, long seed) {
        double envelope = forward <= 0.0D ? 0.0D : Math.sin(Math.PI * Math.min(1.0D, forward / setback));
        return (bend * envelope) + (sampleSignedNoise(forward, seed ^ 0xD6E8FEB86659FD93L, 9.0D) * 0.9D * envelope);
    }

    static double driveDistance(Farm farm, double relativeX, double relativeZ) {
        double forward = (relativeX * farm.normalX()) + (relativeZ * farm.normalZ());
        double lateral = (relativeX * -farm.normalZ()) + (relativeZ * farm.normalX());
        if (forward < 0.0D || forward > farm.setback()) {
            return Double.MAX_VALUE;
        }
        double envelope = Math.sin(Math.PI * (forward / farm.setback()));
        double curve = (farm.bend() * envelope) + (sampleSignedNoise(forward, farm.seed() ^ 0xD6E8FEB86659FD93L, 9.0D) * 0.9D * envelope);
        return Math.abs(lateral - curve);
    }

    enum FieldType {
        WHEAT,
        SPENT,
        HALF_SPENT,
        PARCHED,
        HALF_PARCHED;

        static final double[] WEIGHTS = {0.08D, 0.32D, 0.17D, 0.28D, 0.15D};

        static FieldType select(double roll) {
            FieldType[] types = values();
            for (int index = 0; index < types.length; index++) {
                roll -= WEIGHTS[index];
                if (roll < 0.0D) {
                    return types[index];
                }
            }
            return types[types.length - 1];
        }
    }

    record Farm(boolean present, double yardX, double yardZ, double normalX, double normalZ, double bend, long seed, BranchType type, int markerX, int markerZ, Plot[] plots, double setback, Lot[] lots, Alley alley, double tail) {
        static final Farm NONE = new Farm(false, 0.0D, 0.0D, 0.0D, 0.0D, 0.0D, 0L, BranchType.NONE, 0, 0, new Plot[0], FARM_SETBACK, new Lot[0], Alley.NONE, -STREET_TAIL);

        boolean town() {
            return lots.length > 0;
        }
    }

    record Lot(double x, double z, double radius, int markerX, int markerZ, BranchType type, double anchorForward, double anchorLateral, double forward, double lateral) {
    }

    record Alley(double forward, double lateral, double dirForward, double dirLateral, double length) {
        static final Alley NONE = new Alley(0.0D, 0.0D, 0.0D, 0.0D, 0.0D);
    }

    record Plot(double x, double z, double radiusA, double radiusB, double bound, double cos, double sin, long seed, FieldType type) {
    }
}
