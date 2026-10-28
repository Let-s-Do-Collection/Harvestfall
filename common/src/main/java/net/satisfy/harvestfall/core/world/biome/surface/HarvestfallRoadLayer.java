package net.satisfy.harvestfall.core.world.biome.surface;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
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
            return new GroundSample(farmSample.ground(), farmSample.marker());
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

    public static List<WaterTower> waterTowers(int minX, int minZ) {
        List<WaterTower> towers = new ArrayList<>();
        for (Site site : nearbySites(minX + 8.0D, minZ + 8.0D)) {
            Farm farm = farmFor(site);
            WaterTower tower = farm.tower();
            if (farm.present() && tower.present() && tower.x() >= minX && tower.x() < minX + 16 && tower.z() >= minZ && tower.z() < minZ + 16) {
                towers.add(tower);
            }
        }
        return towers;
    }

    public static List<TownBell> townBells(int minX, int minZ) {
        List<TownBell> bells = new ArrayList<>();
        for (Site site : nearbySites(minX + 8.0D, minZ + 8.0D)) {
            Farm farm = farmFor(site);
            if (!farm.present() || !farm.town() || farm.lots().length == 0) {
                continue;
            }
            double first = Double.MAX_VALUE;
            double last = -Double.MAX_VALUE;
            for (Lot lot : farm.lots()) {
                first = Math.min(first, lot.anchorForward());
                last = Math.max(last, lot.anchorForward());
            }
            double forward = (first + last) * 0.5D;
            double lateral = streetCurve(forward, farm.bend(), farm.setback(), farm.seed());
            double[] world = unwarp(farm.yardX() + (farm.normalX() * forward) - (farm.normalZ() * lateral), farm.yardZ() + (farm.normalZ() * forward) + (farm.normalX() * lateral));
            int x = (int) Math.floor(world[0]);
            int z = (int) Math.floor(world[1]);
            if (x >= minX && x < minX + 16 && z >= minZ && z < minZ + 16) {
                bells.add(new TownBell(x, z, Math.abs(farm.normalX()) > Math.abs(farm.normalZ()), farm.seed()));
            }
        }
        return bells;
    }

    public static List<FarmMarker> farmMarkers(int minX, int minZ) {
        List<FarmMarker> markers = new ArrayList<>();
        for (Site site : nearbySites(minX + 8.0D, minZ + 8.0D)) {
            Farm farm = farmFor(site);
            if (!farm.present() || farm.town() || farm.type() == BranchType.NONE) {
                continue;
            }
            if (farm.markerX() >= minX && farm.markerX() < minX + 16 && farm.markerZ() >= minZ && farm.markerZ() < minZ + 16) {
                double[] yard = unwarp(farm.yardX(), farm.yardZ());
                markers.add(new FarmMarker(farm.markerX(), farm.markerZ(), farm.type(), (int) Math.floor(yard[0]), (int) Math.floor(yard[1]), farm.seed()));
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
        CHURCH,
        INN,
        RESIDENCE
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
        final Map<Long, FarmGate> gates = new HashMap<>();

        Caches(int generation) {
            this.generation = generation;
        }
    }

    public record FarmMarker(int x, int z, BranchType type, int yardX, int yardZ, long seed) {
    }

    public record TownBell(int x, int z, boolean alongX, long seed) {
    }

    public record WaterTower(boolean present, int x, int z, long seed) {
        static final WaterTower NONE = new WaterTower(false, 0, 0, 0L);
    }

    public record FarmGate(boolean present, int x, int z, int roadX, int roadZ, int sideX, int sideZ, long seed) {
        static final FarmGate NONE = new FarmGate(false, 0, 0, 0, 0, 0, 0, 0L);
    }
}
