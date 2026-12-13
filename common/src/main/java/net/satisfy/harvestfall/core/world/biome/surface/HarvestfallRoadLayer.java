package net.satisfy.harvestfall.core.world.biome.surface;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.OptionalLong;
import java.util.function.LongFunction;

import static net.satisfy.harvestfall.core.world.biome.surface.RoadNetwork.*;
import static net.satisfy.harvestfall.core.world.biome.surface.FarmLayout.*;
import static net.satisfy.harvestfall.core.world.biome.surface.FarmGround.*;
import static net.satisfy.harvestfall.core.world.biome.surface.RoadNoise.*;

public final class HarvestfallRoadLayer {
    static final int CACHE_LIMIT = 4096;

    static final ThreadLocal<Caches> CACHES = new ThreadLocal<>();

    static volatile long seedMix = mixSeed(0L);

    static volatile int seedGeneration;

    private HarvestfallRoadLayer() {
    }

    public static void setWorldSeed(long worldSeed) {
        long mixed = mixSeed(worldSeed);
        if (mixed != seedMix) {
            seedMix = mixed;
            seedGeneration++;
        }
    }

    static long mixSeed(long worldSeed) {
        long mixed = worldSeed ^ 0x5DEECE66DL;
        mixed ^= mixed >>> 33;
        mixed *= 0xFF51AFD7ED558CCDL;
        mixed ^= mixed >>> 33;
        mixed *= 0xC4CEB9FE1A85EC53L;
        mixed ^= mixed >>> 33;
        return mixed;
    }

    static Caches caches() {
        Caches caches = CACHES.get();
        if (caches == null || caches.generation != seedGeneration) {
            caches = new Caches(seedGeneration);
            CACHES.set(caches);
        }
        return caches;
    }

    static <V> V cached(Map<Long, V> cache, long key, LongFunction<V> compute) {
        V value = cache.get(key);
        if (value == null) {
            value = compute.apply(key);
            if (cache.size() >= CACHE_LIMIT) {
                cache.clear();
            }
            cache.put(key, value);
        }
        return value;
    }

    public static GroundSample sample(int x, int z) {
        double px = warpedX(x + 0.5D, z + 0.5D);
        double pz = warpedZ(x + 0.5D, z + 0.5D);
        Site[] sites = nearbySites(px, pz);
        Site home = nearestSite(sites, px, pz);
        Edge[] edges = collectEdges(px, pz, home, sites);

        Farm farm = farmFor(home);
        FarmSample farmSample = sampleFarm(x, z, px, pz, farm);
        if (farmSample.ground() != Ground.NONE) {
            return new GroundSample(farm.town() ? Ground.NONE : farmSample.ground(), farmSample.marker());
        }

        Ground road = edges.length > 0 ? sampleRoadGround(x, z, edges[0]) : Ground.NONE;
        if (road == Ground.PATH || (road != Ground.NONE && edges[0].distance() <= edges[0].coreHalfWidth())) {
            return new GroundSample(road, BranchType.NONE);
        }

        if (farmSample.zone() != FarmZone.CLEAR) {
            Ground field = samplePlotGround(x, z, px, pz, farm, edges);
            if (field != Ground.NONE) {
                return new GroundSample(farmSample.zone() == FarmZone.BORDER ? border(field) : field, BranchType.NONE);
            }
        }

        return road == Ground.NONE ? GroundSample.NONE : new GroundSample(road, BranchType.NONE);
    }

    public static Ground townGround(int x, int z) {
        double px = warpedX(x + 0.5D, z + 0.5D);
        double pz = warpedZ(x + 0.5D, z + 0.5D);
        Farm farm = farmFor(nearestSite(nearbySites(px, pz), px, pz));
        return farm.town() ? sampleFarm(x, z, px, pz, farm).ground() : Ground.NONE;
    }

    public static double clearance(int x, int z) {
        double px = warpedX(x + 0.5D, z + 0.5D);
        double pz = warpedZ(x + 0.5D, z + 0.5D);
        Site[] sites = nearbySites(px, pz);
        Site home = nearestSite(sites, px, pz);
        double nearest = ROUTE_REACH;
        for (Edge edge : collectEdges(px, pz, home, sites)) {
            nearest = Math.min(nearest, edge.distance() - edge.coreHalfWidth() - BORDER_WIDTH);
        }
        Farm farm = farmFor(home);
        if (farm.present()) {
            double relativeX = px - farm.yardX();
            double relativeZ = pz - farm.yardZ();
            double forward = Math.max(0.0D, Math.min(farm.setback(), (relativeX * farm.normalX()) + (relativeZ * farm.normalZ())));
            double driveX = relativeX - farm.normalX() * forward;
            double driveZ = relativeZ - farm.normalZ() * forward;
            if (farm.town()) {
                double forwardTown = (relativeX * farm.normalX()) + (relativeZ * farm.normalZ());
                double lateralTown = (relativeX * -farm.normalZ()) + (relativeZ * farm.normalX());
                nearest = Math.min(nearest, streetDistance(farm, forwardTown, lateralTown) - DRIVE_HALF_WIDTH);
                for (Lot lot : farm.lots()) {
                    nearest = Math.min(nearest, Math.sqrt(squaredDistance(px, pz, lot.x(), lot.z())) - lot.radius());
                }
            } else {
                nearest = Math.min(nearest, Math.sqrt((driveX * driveX) + (driveZ * driveZ)) - HOUSE_YARD_RADIUS - DRIVE_HALF_WIDTH);
            }
            for (Plot plot : farm.plots()) {
                nearest = Math.min(nearest, -plotInside(plot, x + 0.5D, z + 0.5D));
            }
        }
        return nearest;
    }

    public static List<FarmGate> farmGates(int minX, int minZ) {
        List<FarmGate> gates = new ArrayList<>();
        for (Site site : nearbySites(minX + 8.0D, minZ + 8.0D)) {
            FarmGate gate = gateFor(site);
            if (gate.present() && gate.x() >= minX && gate.x() < minX + 16 && gate.z() >= minZ && gate.z() < minZ + 16) {
                gates.add(gate);
            }
        }
        return gates;
    }

    public static List<FarmGate> farmGates(int minX, int minZ, int maxX, int maxZ) {
        List<FarmGate> gates = new ArrayList<>();
        int minCellX = floorDiv(minX, SITE_CELL) - SITE_SEARCH;
        int minCellZ = floorDiv(minZ, SITE_CELL) - SITE_SEARCH;
        int maxCellX = floorDiv(maxX, SITE_CELL) + SITE_SEARCH;
        int maxCellZ = floorDiv(maxZ, SITE_CELL) + SITE_SEARCH;
        for (int cellX = minCellX; cellX <= maxCellX; cellX++) {
            for (int cellZ = minCellZ; cellZ <= maxCellZ; cellZ++) {
                FarmGate gate = gateFor(site(cellX, cellZ));
                if (gate.present() && gate.x() >= minX && gate.x() < maxX && gate.z() >= minZ && gate.z() < maxZ) {
                    gates.add(gate);
                }
            }
        }
        return gates;
    }

    public static List<TownLamp> townLamps(int minX, int minZ) {
        List<TownLamp> lamps = new ArrayList<>();
        for (Site site : nearbySites(minX + 8.0D, minZ + 8.0D)) {
            Farm farm = farmFor(site);
            if (!farm.present() || !farm.town()) {
                continue;
            }
            int index = 0;
            for (double forward = farm.setback() - TOWN_LAMP_START; forward > farm.tail() + TOWN_LAMP_STEP * 0.5D; forward -= TOWN_LAMP_STEP, index++) {
                int side = index % 2 == 0 ? 1 : -1;
                double curve = streetCurve(forward, farm.bend(), farm.setback(), farm.seed());
                double lateral = curve + side * (DRIVE_HALF_WIDTH + TOWN_LAMP_GAP);
                double[] world = unwarp(farm.yardX() + (farm.normalX() * forward) - (farm.normalZ() * lateral), farm.yardZ() + (farm.normalZ() * forward) + (farm.normalX() * lateral));
                double[] street = unwarp(farm.yardX() + (farm.normalX() * forward) - (farm.normalZ() * curve), farm.yardZ() + (farm.normalZ() * forward) + (farm.normalX() * curve));
                int x = (int) Math.floor(world[0]);
                int z = (int) Math.floor(world[1]);
                if (x >= minX && x < minX + 16 && z >= minZ && z < minZ + 16) {
                    lamps.add(new TownLamp(x, z, (int) Math.floor(street[0]), (int) Math.floor(street[1])));
                }
            }
        }
        return lamps;
    }

    public static List<TownFence> townFences(int minX, int minZ) {
        List<TownFence> fences = new ArrayList<>();
        for (Site site : nearbySites(minX + 8.0D, minZ + 8.0D)) {
            Farm farm = farmFor(site);
            if (!farm.present() || !farm.town()) {
                continue;
            }
            for (Lot lot : farm.lots()) {
                if (lot.type() == BranchType.MINE) {
                    continue;
                }
                double fenceRadius = lot.radius() + TOWN_FENCE_GAP;
                double frontForward = lot.anchorForward() - lot.forward();
                double frontLateral = lot.anchorLateral() - lot.lateral();
                double frontAngle = Math.atan2(frontLateral, frontForward);
                int steps = (int) Math.ceil(fenceRadius * Math.PI * 4.0D);
                int lastX = Integer.MIN_VALUE;
                int lastZ = Integer.MIN_VALUE;
                for (int step = 0; step < steps; step++) {
                    double angle = step * Math.PI * 2.0D / steps;
                    double away = Math.abs(Math.atan2(Math.sin(angle - frontAngle), Math.cos(angle - frontAngle)));
                    if (away < TOWN_FENCE_OPENING) {
                        continue;
                    }
                    double forward = lot.forward() + Math.cos(angle) * fenceRadius;
                    double lateral = lot.lateral() + Math.sin(angle) * fenceRadius;
                    if (streetDistance(farm, forward, lateral) < DRIVE_HALF_WIDTH + 1.5D) {
                        continue;
                    }
                    double[] world = unwarp(farm.yardX() + (farm.normalX() * forward) - (farm.normalZ() * lateral), farm.yardZ() + (farm.normalZ() * forward) + (farm.normalX() * lateral));
                    int x = (int) Math.floor(world[0]);
                    int z = (int) Math.floor(world[1]);
                    if ((x == lastX && z == lastZ) || x < minX || x >= minX + 16 || z < minZ || z >= minZ + 16) {
                        continue;
                    }
                    lastX = x;
                    lastZ = z;
                    fences.add(new TownFence(x, z, farm.seed() ^ lot.markerX() * 31L ^ lot.markerZ()));
                }
            }
        }
        return fences;
    }

    public static boolean inTown(int x, int z, double margin) {
        double px = warpedX(x + 0.5D, z + 0.5D);
        double pz = warpedZ(x + 0.5D, z + 0.5D);
        for (Site site : nearbySites(px, pz)) {
            Farm farm = farmFor(site);
            if (!farm.present() || !farm.town()) {
                continue;
            }
            for (Lot lot : farm.lots()) {
                if (Math.sqrt(squaredDistance(px, pz, lot.x(), lot.z())) <= lot.radius() + margin) {
                    return true;
                }
            }
        }
        return false;
    }

    public static OptionalLong farmsteadAt(int x, int z, double yardReach) {
        double px = warpedX(x + 0.5D, z + 0.5D);
        double pz = warpedZ(x + 0.5D, z + 0.5D);
        for (Site site : nearbySites(px, pz)) {
            Farm farm = farmFor(site);
            if (!farm.present() || farm.town() || farm.type() == BranchType.NONE || farm.type() == BranchType.MINE) {
                continue;
            }
            if (squaredDistance(px, pz, farm.yardX(), farm.yardZ()) <= yardReach * yardReach) {
                return OptionalLong.of(farm.seed());
            }
            for (Plot plot : farm.plots()) {
                if (squaredDistance(px, pz, plot.x(), plot.z()) <= plot.radiusA() * plot.radiusA()) {
                    return OptionalLong.of(farm.seed());
                }
            }
        }
        return OptionalLong.empty();
    }

    public static List<FarmMarker> farmMarkers(int minX, int minZ) {
        List<FarmMarker> markers = new ArrayList<>();
        for (Site site : nearbySites(minX + 8.0D, minZ + 8.0D)) {
            Farm farm = farmFor(site);
            if (!farm.present() || farm.town() || farm.type() == BranchType.NONE) {
                continue;
            }
            double[] yard = unwarp(farm.yardX(), farm.yardZ());
            double[] street = unwarp(farm.yardX() + farm.normalX() * farm.setback(), farm.yardZ() + farm.normalZ() * farm.setback());
            if (farm.markerX() >= minX && farm.markerX() < minX + 16 && farm.markerZ() >= minZ && farm.markerZ() < minZ + 16) {
                double[] facing = farm.type() == BranchType.HOUSE ? street : yard;
                markers.add(new FarmMarker(farm.markerX(), farm.markerZ(), farm.type(), (int) Math.floor(facing[0]), (int) Math.floor(facing[1]), farm.seed()));
            }
            int houseX = (int) Math.floor(yard[0]);
            int houseZ = (int) Math.floor(yard[1]);
            if (farm.type() == BranchType.WINDMILL && houseX >= minX && houseX < minX + 16 && houseZ >= minZ && houseZ < minZ + 16) {
                markers.add(new FarmMarker(houseX, houseZ, BranchType.HOUSE, (int) Math.floor(street[0]), (int) Math.floor(street[1]), farm.seed()));
            }
        }
        return markers;
    }

    public static List<FarmMarker> townMarkers(int minX, int minZ) {
        List<FarmMarker> markers = new ArrayList<>();
        for (Site site : nearbySites(minX + 8.0D, minZ + 8.0D)) {
            Farm farm = farmFor(site);
            if (!farm.present() || !farm.town()) {
                continue;
            }
            for (Lot lot : farm.lots()) {
                if (lot.type() == BranchType.NONE || lot.markerX() < minX || lot.markerX() >= minX + 16 || lot.markerZ() < minZ || lot.markerZ() >= minZ + 16) {
                    continue;
                }
                double[] street = unwarp(farm.yardX() + (farm.normalX() * lot.anchorForward()) - (farm.normalZ() * lot.anchorLateral()), farm.yardZ() + (farm.normalZ() * lot.anchorForward()) + (farm.normalX() * lot.anchorLateral()));
                markers.add(new FarmMarker(lot.markerX(), lot.markerZ(), lot.type(), (int) Math.floor(street[0]), (int) Math.floor(street[1]), farm.seed() ^ lot.markerX() * 31L ^ lot.markerZ()));
            }
        }
        return markers;
    }

    public static long hash2D(int x, int z) {
        long mixed = 0x9E3779B97F4A7C15L ^ seedMix;
        mixed ^= (long) x * 0x632BE59BD9B4E019L;
        mixed ^= (long) z * 0x85157AF5D66D3E39L;
        mixed ^= mixed >>> 33;
        mixed *= 0xFF51AFD7ED558CCDL;
        mixed ^= mixed >>> 33;
        mixed *= 0xC4CEB9FE1A85EC53L;
        mixed ^= mixed >>> 33;
        return mixed;
    }

    public enum BranchType {
        NONE,
        WINDMILL,
        HOUSE,
        MINE,
        TOWNHOUSE,
        ARMORER,
        MASON,
        BLACKSMITH,
        BUTCHER,
        HOUSE_1,
        HOUSE_2,
        HOUSE_3
    }

    public enum Ground {
        NONE,
        PATH,
        PATH_DIRT,
        PATH_COARSE,
        FIELD_EDGE_COARSE,
        FIELD_EDGE_PARCHED,
        FIELD_PARCHED,
        FIELD_SPENT,
        FIELD_WHEAT;

        public boolean isRoad() {
            return this == PATH || this == PATH_DIRT || this == PATH_COARSE;
        }

        public boolean isField() {
            return this == FIELD_EDGE_COARSE || this == FIELD_EDGE_PARCHED || this == FIELD_PARCHED || this == FIELD_SPENT || this == FIELD_WHEAT;
        }
    }

    public record GroundSample(Ground ground, BranchType marker) {
        public static final GroundSample NONE = new GroundSample(Ground.NONE, BranchType.NONE);
    }

    static final class Caches {
        final int generation;
        final Map<Long, Farm> farms = new HashMap<>();
        final Map<Long, Farm> layouts = new HashMap<>();
        final Map<Long, FarmGate> gates = new HashMap<>();

        Caches(int generation) {
            this.generation = generation;
        }
    }

    public record TownLamp(int x, int z, int streetX, int streetZ) {
    }

    public record TownFence(int x, int z, long seed) {
    }

    public record FarmMarker(int x, int z, BranchType type, int yardX, int yardZ, long seed) {
    }

    public record FarmGate(boolean present, int x, int z, int roadX, int roadZ, int sideX, int sideZ, long seed) {
        static final FarmGate NONE = new FarmGate(false, 0, 0, 0, 0, 0, 0, 0L);
    }
}
