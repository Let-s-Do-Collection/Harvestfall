package net.satisfy.harvestfall.core.world.biome.surface;

import net.satisfy.harvestfall.core.world.biome.HarvestfallRegions;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.LongFunction;

public final class HarvestfallRoadLayer {

    private static final int SITE_CELL = 168;
    private static final int SITE_MARGIN = 22;
    private static final int SITE_SEARCH = 2;
    private static final double WARP_SCALE = 220.0D;
    private static final double WARP_AMPLITUDE = 38.0D;
    private static final double WARP_MEANDER_SCALE = 78.0D;
    private static final double WARP_MEANDER_AMPLITUDE = 24.0D;
    private static final double WARP_DETAIL_SCALE = 57.0D;
    private static final double WARP_DETAIL_AMPLITUDE = 4.0D;
    private static final double EDGE_TOLERANCE = 0.75D;

    private static final double ROAD_FADE = 1.5D;
    private static final double BORDER_WIDTH = 1.0D;
    private static final double MIN_HALF_WIDTH = 2.0D;
    private static final double ROAD_MAX_HALF_WIDTH = 2.75D;
    private static final double PLOT_REGION_MARGIN = 20.0D;
    private static final double FIELD_START = ROAD_MAX_HALF_WIDTH + BORDER_WIDTH + 1.75D;
    private static final double HEDGE_HALF_WIDTH = 0.75D;
    private static final double STRIPE_CHANCE = 0.5D;
    private static final double STANDING_FADE = 3.0D;
    private static final double ROUTE_REACH = 70.0D;
    private static final int PLOT_MIN = 3;
    private static final int PLOT_MAX = 5;
    private static final double PLOT_MIN_RADIUS = 26.0D;
    private static final double PLOT_MAX_RADIUS = 42.0D;
    private static final double PLOT_WOBBLE = 0.22D;
    private static final double PLOT_RAGGED = 0.06D;
    private static final double PLOT_YARD_KEEP = 8.0D;
    private static final double PLOT_SPREAD = 8.0D;
    private static final double PLOT_GAP = 2.0D;
    private static final double PLOT_PACKING = 0.8D;
    private static final double PLOT_DRIVE_GAP = 0.6D;
    private static final double PLOT_ROAD_OVERLAP = 0.2D;

    private static final double FARM_CHANCE = 0.84D;
    private static final double FARM_SETBACK = 31.0D;
    private static final double FARM_MIN_SITE_DISTANCE = 44.0D;
    private static final double YARD_RADIUS = 5.5D;
    private static final double YARD_CLEARANCE = 6.0D;
    private static final double HOUSE_YARD_RADIUS = 7.5D;
    private static final double WINDMILL_PAD = 7.5D;
    private static final double HOUSE_YARD_CLEARANCE = 4.0D;
    private static final double TOWN_SETBACK = 48.0D;
    private static final double STREET_TAIL = 130.0D;
    private static final double STREET_END = 12.0D;
    private static final double STREET_TAPER = 14.0D;
    private static final double STREET_MIN_WIDTH = 0.3D;
    private static final double STREET_MIN_KEEP = 0.25D;
    private static final double STREET_LOT_STEP = 15.0D;
    private static final double STREET_LOT_START = 22.0D;
    private static final double STREET_FRONT_GAP = 7.0D;
    private static final double LOT_RADIUS = 8.0D;
    private static final double MINE_LOT_RADIUS = 11.0D;
    private static final double LOT_PUSH = 2.0D;
    private static final int LOT_PUSH_STEPS = 10;
    private static final double LANE_HALF_WIDTH = 1.5D;
    private static final double TOWN_CLEARANCE = 6.0D;
    private static final int TOWN_MIN_LOTS = 6;
    private static final int TOWN_MAX_LOTS = 8;
    private static final double DRIVE_HALF_WIDTH = 2.0D;
    private static final double DRIVE_FADE = 1.5D;
    private static final double DRIVE_CLEARANCE = 4.0D;
    private static final int CACHE_LIMIT = 4096;
    private static final ThreadLocal<Caches> CACHES = new ThreadLocal<>();
    private static volatile long seedMix = mixSeed(0L);
    private static volatile int seedGeneration;

    private HarvestfallRoadLayer() {
    }

    public static void setWorldSeed(long worldSeed) {
        long mixed = mixSeed(worldSeed);
        if (mixed != seedMix) {
            seedMix = mixed;
            seedGeneration++;
        }
    }

    private static long mixSeed(long worldSeed) {
        long mixed = worldSeed ^ 0x5DEECE66DL;
        mixed ^= mixed >>> 33;
        mixed *= 0xFF51AFD7ED558CCDL;
        mixed ^= mixed >>> 33;
        mixed *= 0xC4CEB9FE1A85EC53L;
        mixed ^= mixed >>> 33;
        return mixed;
    }

    private static Caches caches() {
        Caches caches = CACHES.get();
        if (caches == null || caches.generation != seedGeneration) {
            caches = new Caches(seedGeneration);
            CACHES.set(caches);
        }
        return caches;
    }

    private static <V> V cached(Map<Long, V> cache, long key, LongFunction<V> compute) {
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

    private static double warpedX(double x, double z) {
        return x + (sampleSignedNoise2D(x, z, WARP_SCALE, 0x4F1BBCDCBFA54001L) * WARP_AMPLITUDE)
                + (sampleSignedNoise2D(x, z, WARP_MEANDER_SCALE, 0x8A5CD789635D2DFFL) * WARP_MEANDER_AMPLITUDE)
                + (sampleSignedNoise2D(x, z, WARP_DETAIL_SCALE, 0x94D049BB133111EBL) * WARP_DETAIL_AMPLITUDE);
    }

    private static double warpedZ(double x, double z) {
        return z + (sampleSignedNoise2D(x, z, WARP_SCALE, 0x6A09E667F3BCC909L) * WARP_AMPLITUDE)
                + (sampleSignedNoise2D(x, z, WARP_MEANDER_SCALE, 0x121625E8A15B2A7FL) * WARP_MEANDER_AMPLITUDE)
                + (sampleSignedNoise2D(x, z, WARP_DETAIL_SCALE, 0x2545F4914F6CDD1DL) * WARP_DETAIL_AMPLITUDE);
    }

    private static Site[] nearbySites(double px, double pz) {
        int cellX = floorDiv((int) Math.floor(px), SITE_CELL);
        int cellZ = floorDiv((int) Math.floor(pz), SITE_CELL);
        int span = (SITE_SEARCH * 2) + 1;
        Site[] sites = new Site[span * span];
        int index = 0;
        for (int offsetX = -SITE_SEARCH; offsetX <= SITE_SEARCH; offsetX++) {
            for (int offsetZ = -SITE_SEARCH; offsetZ <= SITE_SEARCH; offsetZ++) {
                sites[index++] = site(cellX + offsetX, cellZ + offsetZ);
            }
        }
        return sites;
    }

    private static Site site(int cellX, int cellZ) {
        long id = ((long) cellX << 32) ^ (cellZ & 0xFFFFFFFFL);
        long seed = hash2D(cellX, cellZ);
        double siteX = (cellX * (double) SITE_CELL) + SITE_MARGIN + rangedInt(seed ^ 0x9E3779B97F4A7C15L, 0, SITE_CELL - (SITE_MARGIN * 2));
        double siteZ = (cellZ * (double) SITE_CELL) + SITE_MARGIN + rangedInt(seed ^ 0xBF58476D1CE4E5B9L, 0, SITE_CELL - (SITE_MARGIN * 2));
        return new Site(id, seed, siteX, siteZ);
    }

    private static Site nearestSite(Site[] sites, double px, double pz) {
        Site nearest = sites[0];
        double nearestDistance = Double.MAX_VALUE;
        for (Site site : sites) {
            double distance = squaredDistance(px, pz, site.x(), site.z());
            if (distance < nearestDistance) {
                nearestDistance = distance;
                nearest = site;
            }
        }
        return nearest;
    }

    private static Edge[] collectEdges(double px, double pz, Site home, Site[] sites) {
        Edge[] buffer = new Edge[sites.length];
        int count = 0;

        for (Site other : sites) {
            if (other.id() == home.id()) {
                continue;
            }

            double dx = other.x() - home.x();
            double dz = other.z() - home.z();
            double length = Math.sqrt((dx * dx) + (dz * dz));
            double normalX = dx / length;
            double normalZ = dz / length;
            double midX = (home.x() + other.x()) * 0.5D;
            double midZ = (home.z() + other.z()) * 0.5D;
            double distance = -(((px - midX) * normalX) + ((pz - midZ) * normalZ));
            if (distance < 0.0D || distance > ROUTE_REACH) {
                continue;
            }

            double footX = px + (normalX * distance);
            double footZ = pz + (normalZ * distance);
            if (!isOnVoronoiEdge(footX, footZ, home, other, sites)) {
                continue;
            }

            Site first = home.id() < other.id() ? home : other;
            Site second = first == home ? other : home;
            double orderedX = (second.x() - first.x()) / length;
            double orderedZ = (second.z() - first.z()) / length;
            double alongExact = ((px - midX) * -orderedZ) + ((pz - midZ) * orderedX);
            int along = (int) Math.floor(alongExact);

            long edgeSeed = edgeSeed(first, second);
            long sideSeed = hash1D(home == first ? -1 : 1, edgeSeed ^ 0xA54FF53A5F1D36F1L);
            double coreHalfWidth = sampleCoreHalfWidth(along, edgeSeed);
            Edge edge = new Edge(distance, coreHalfWidth, along, alongExact, edgeSeed, sideSeed, midX, midZ, -orderedZ, orderedX, -normalX, -normalZ, home.id());

            int insert = count++;
            while (insert > 0 && buffer[insert - 1].roadDistance() > edge.roadDistance()) {
                buffer[insert] = buffer[insert - 1];
                insert--;
            }
            buffer[insert] = edge;
        }

        Edge[] edges = new Edge[count];
        System.arraycopy(buffer, 0, edges, 0, count);
        return edges;
    }

    private static long edgeSeed(Site first, Site second) {
        return hash1D((int) (first.id() ^ (first.id() >>> 32)), second.seed() ^ 0x3C6EF372FE94F82BL);
    }

    private static boolean isOnVoronoiEdge(double footX, double footZ, Site home, Site other, Site[] sites) {
        double ownDistance = Math.sqrt(squaredDistance(footX, footZ, home.x(), home.z()));
        for (Site site : sites) {
            if (site == home || site == other) {
                continue;
            }
            if (Math.sqrt(squaredDistance(footX, footZ, site.x(), site.z())) < ownDistance - EDGE_TOLERANCE) {
                return false;
            }
        }
        return true;
    }

    private static double sampleCoreHalfWidth(int along, long edgeSeed) {
        double base = 2.0D + (unitDouble(edgeSeed ^ 0x9FB21C651E98DF25L) * 0.75D);
        double sway = sampleSignedNoise(along - 7.0D, edgeSeed ^ 0x165667B19E3779F9L, 13.0D) * 0.35D;
        return Math.max(MIN_HALF_WIDTH, Math.min(ROAD_MAX_HALF_WIDTH, base + sway));
    }

    private static Ground sampleRoadGround(int x, int z, Edge edge) {
        return sampleTrackGround(x, z, edge.distance(), edge.coreHalfWidth(), ROAD_FADE, 0.0D);
    }

    private static Ground sampleTrackGround(int x, int z, double distance, double halfWidth, double fade, double wear) {
        if (distance <= halfWidth) {
            double patch = sampleValueNoise2D(x, z, 3.0D, 0x3A8F05C5D2E1B947L);
            double roll = unitDouble(hash2D(x, z) ^ 0x6C8E9CF570932BD5L);
            return patch > 0.9D || roll < 0.015D ? Ground.PATH_COARSE : Ground.PATH;
        }
        if (distance <= halfWidth + BORDER_WIDTH) {
            return Ground.PATH_COARSE;
        }
        if (distance > halfWidth + BORDER_WIDTH + fade) {
            return Ground.NONE;
        }
        double closeness = 1.0D - clamp01((distance - halfWidth - BORDER_WIDTH) / fade);
        return unitDouble(hash2D(x, z) ^ 0x14057B7EF767814FL) < closeness * 0.7D ? Ground.PATH_COARSE : Ground.NONE;
    }

    private static Ground samplePlotGround(int x, int z, double px, double pz, Farm farm, Edge[] edges) {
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

    private static double plotInside(Plot plot, double worldX, double worldZ) {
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

    private static double distanceToParcelEdge(double px, double pz, Site home, Site[] sites) {
        double nearest = Double.MAX_VALUE;
        for (Site other : sites) {
            if (other == home) {
                continue;
            }
            double dx = other.x() - home.x();
            double dz = other.z() - home.z();
            double length = Math.sqrt((dx * dx) + (dz * dz));
            double midX = (home.x() + other.x()) * 0.5D;
            double midZ = (home.z() + other.z()) * 0.5D;
            nearest = Math.min(nearest, -(((px - midX) * dx) + ((pz - midZ) * dz)) / length);
        }
        return nearest;
    }

    private static boolean isStriped(int x, int z, Plot plot) {
        if (unitDouble(plot.seed() ^ 0x452821E638D01377L) >= STRIPE_CHANCE) {
            return false;
        }
        double across = (x * plot.cos()) + (z * plot.sin());
        return Math.floorMod((int) Math.floor(across), 4) == 0;
    }

    private static boolean isStanding(int x, int z, Plot plot) {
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

    private static boolean isPatch(int x, int z, Plot plot, double threshold) {
        double px = x + 0.5D;
        double pz = z + 0.5D;
        double noise = sampleValueNoise2D(px, pz, 9.0D, plot.seed() ^ 0x9B05688C2B3E6C1FL) * 0.75D
                + sampleValueNoise2D(px, pz, 3.0D, plot.seed() ^ 0x510E527FADE682D1L) * 0.25D;
        double dither = (unitDouble(hash2D(x, z) ^ plot.seed() ^ 0x5BE0CD19137E2179L) - 0.5D) * 0.12D;
        return noise + dither > threshold;
    }

    private static Plot[] computePlots(Site home, Site[] sites, double yardX, double yardZ, double normalX, double normalZ) {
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

    private static Farm farmFor(Site home) {
        return cached(caches().farms, home.id(), key -> computeFarm(home));
    }

    private static Farm computeFarm(Site home) {
        boolean town = isTownSite(home);
        if (!town && unitDouble(home.seed() ^ 0xE7037ED1A0B428DBL) >= FARM_CHANCE) {
            return Farm.NONE;
        }

        Site[] sites = nearbySites(home.x(), home.z());
        double bestDistance = Double.MAX_VALUE;
        double normalX = 0.0D;
        double normalZ = 0.0D;
        double roadX = 0.0D;
        double roadZ = 0.0D;

        for (Site other : sites) {
            if (other.id() == home.id()) {
                continue;
            }
            double dx = other.x() - home.x();
            double dz = other.z() - home.z();
            double length = Math.sqrt((dx * dx) + (dz * dz));
            double midX = (home.x() + other.x()) * 0.5D;
            double midZ = (home.z() + other.z()) * 0.5D;
            if (length * 0.5D < bestDistance && isOnVoronoiEdge(midX, midZ, home, other, sites)) {
                bestDistance = length * 0.5D;
                normalX = dx / length;
                normalZ = dz / length;
                roadX = midX;
                roadZ = midZ;
            }
        }

        if (bestDistance < FARM_MIN_SITE_DISTANCE || bestDistance == Double.MAX_VALUE) {
            return Farm.NONE;
        }

        double setback = town ? TOWN_SETBACK : FARM_SETBACK;
        double yardX = roadX - (normalX * setback);
        double yardZ = roadZ - (normalZ * setback);
        double[] yardWorld = unwarp(yardX, yardZ);
        if (!HarvestfallRegions.isBuildable((int) Math.floor(yardWorld[0]), (int) Math.floor(yardWorld[1]))) {
            return Farm.NONE;
        }
        double bend = (unitDouble(home.seed() ^ 0xA0761D6478BD642FL) * 2.0D - 1.0D) * 5.0D;
        if (town) {
            Alley[] alley = new Alley[1];
            Lot[] lots = computeLots(home.seed(), yardX, yardZ, normalX, normalZ, bend, setback, alley);
            return new Farm(true, yardX, yardZ, normalX, normalZ, bend, home.seed(), BranchType.NONE, 0, 0, new Plot[0], setback, lots, alley[0], streetTail(lots));
        }
        BranchType type = unitDouble(home.seed() ^ 0x94D049BB133111EBL) < 0.5D ? BranchType.WINDMILL : BranchType.HOUSE;

        double markerX = yardX;
        double markerZ = yardZ;
        for (int iteration = 0; iteration < 4; iteration++) {
            markerX += yardX - warpedX(markerX, markerZ);
            markerZ += yardZ - warpedZ(markerX, markerZ);
        }
        Plot[] plots = computePlots(home, sites, yardX, yardZ, normalX, normalZ);
        if (type == BranchType.WINDMILL) {
            Plot field = windmillField(plots);
            if (field != null) {
                markerX = field.x();
                markerZ = field.z();
            }
        }

        return new Farm(true, yardX, yardZ, normalX, normalZ, bend, home.seed(), type, (int) Math.floor(markerX), (int) Math.floor(markerZ), plots, setback, new Lot[0], Alley.NONE, -STREET_TAIL);
    }

    private static Plot windmillField(Plot[] plots) {
        Plot best = null;
        double bestArea = 0.0D;
        for (Plot plot : plots) {
            double area = plot.radiusA() * plot.radiusB();
            if (area > bestArea && plotInside(plot, plot.x(), plot.z()) > WINDMILL_PAD + HEDGE_HALF_WIDTH * 2.0D
                    && HarvestfallRegions.isBuildable((int) Math.floor(plot.x()), (int) Math.floor(plot.z()))) {
                best = plot;
                bestArea = area;
            }
        }
        return best;
    }

    private static boolean isTownSite(Site home) {
        double[] world = unwarp(home.x(), home.z());
        double[] center = HarvestfallRegions.regionCenter((int) Math.floor(world[0]), (int) Math.floor(world[1]));
        if (center == null) {
            return false;
        }
        double townX = warpedX(center[0], center[1]);
        double townZ = warpedZ(center[0], center[1]);
        return nearestSite(nearbySites(townX, townZ), townX, townZ).id() == home.id();
    }

    private static Lot[] computeLots(long seed, double yardX, double yardZ, double normalX, double normalZ, double bend, double setback, Alley[] alleyOut) {
        List<BranchType> extras = new ArrayList<>();
        double worship = unitDouble(seed ^ 0x1F83D9ABFB41BD6BL);
        if (worship < 0.35D) {
            extras.add(BranchType.CHURCH);
        } else if (worship < 0.7D) {
            extras.add(BranchType.INN);
        } else {
            extras.add(BranchType.CHURCH);
            extras.add(BranchType.INN);
        }
        extras.add(BranchType.RESIDENCE);
        extras.add(BranchType.RESIDENCE);
        int count = Math.max(extras.size() + 1, rangedInt(seed ^ 0x5BE0CD19137E2179L, TOWN_MIN_LOTS, TOWN_MAX_LOTS));
        while (extras.size() + 1 < count) {
            extras.add(BranchType.RESIDENCE);
        }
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
            double radius = type == BranchType.MINE ? MINE_LOT_RADIUS : LOT_RADIUS;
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

    private static boolean lotBlocked(double forward, double lateral, double radius, double need, Lot[] lots, int count, Alley alley, double bend, double setback, long seed) {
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

    private static double[] unwarp(double px, double pz) {
        double worldX = px;
        double worldZ = pz;
        for (int iteration = 0; iteration < 4; iteration++) {
            worldX += px - warpedX(worldX, worldZ);
            worldZ += pz - warpedZ(worldX, worldZ);
        }
        return new double[]{worldX, worldZ};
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

    private static FarmGate gateFor(Site home) {
        return cached(caches().gates, home.id(), key -> computeGate(home));
    }

    private static FarmGate computeGate(Site home) {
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

    private static FarmSample sampleFarm(int x, int z, double px, double pz, Farm farm) {
        if (!farm.present()) {
            return FarmSample.NONE;
        }

        double relativeX = px - farm.yardX();
        double relativeZ = pz - farm.yardZ();
        double yardDistance = Math.sqrt((relativeX * relativeX) + (relativeZ * relativeZ));
        if (farm.town()) {
            return sampleTown(x, z, px, pz, farm, relativeX, relativeZ);
        }
        boolean house = farm.type() == BranchType.HOUSE;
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

    private static FarmSample sampleTown(int x, int z, double px, double pz, Farm farm, double relativeX, double relativeZ) {
        double forward = (relativeX * farm.normalX()) + (relativeZ * farm.normalZ());
        double lateral = (relativeX * -farm.normalZ()) + (relativeZ * farm.normalX());
        double reach = Math.abs(farm.bend()) + 1.0D + DRIVE_HALF_WIDTH + STREET_FRONT_GAP + 3.0D + (MINE_LOT_RADIUS * 2.0D) + TOWN_CLEARANCE + 1.0D;
        if (forward < -STREET_TAIL - reach || forward > farm.setback() + reach || Math.abs(lateral) > reach + farm.alley().length()) {
            return FarmSample.NONE;
        }

        boolean nearTown = false;
        for (Lot lot : farm.lots()) {
            if (x == lot.markerX() && z == lot.markerZ()) {
                return new FarmSample(Ground.PATH_DIRT, lot.type(), FarmZone.CLEAR);
            }
            double lotDistance = Math.sqrt(squaredDistance(px, pz, lot.x(), lot.z()));
            if (lotDistance <= lot.radius()) {
                double roll = unitDouble(hash2D(x, z) ^ 0x14057B7EF767814FL);
                return new FarmSample(roll < 0.8D ? Ground.PATH_DIRT : Ground.PATH_COARSE, BranchType.NONE, FarmZone.CLEAR);
            }
            if (segmentDistance(forward, lateral, lot.anchorForward(), lot.anchorLateral(), lot.forward(), lot.lateral()) <= LANE_HALF_WIDTH) {
                return new FarmSample(Ground.PATH_DIRT, BranchType.NONE, FarmZone.CLEAR);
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

    private static double streetDistance(Farm farm, double forward, double lateral) {
        return streetDistance(farm.alley(), farm.bend(), farm.setback(), farm.tail(), farm.seed(), forward, lateral);
    }

    private static double streetDistance(Alley alley, double bend, double setback, double tail, long seed, double forward, double lateral) {
        double nearest = alley.length() > 0.0D
                ? segmentDistance(forward, lateral, alley.forward(), alley.lateral(), alley.forward() + (alley.dirForward() * alley.length()), alley.lateral() + (alley.dirLateral() * alley.length()))
                : Double.MAX_VALUE;
        if (forward < tail || forward > setback) {
            return nearest;
        }
        return Math.min(nearest, Math.abs(lateral - streetCurve(forward, bend, setback, seed)));
    }

    private static double streetTaper(Farm farm, double forward, double lateral) {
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

    private static double streetTail(Lot[] lots) {
        double last = 0.0D;
        for (int index = 0; index < lots.length; index++) {
            last = Math.min(last, lots[index].anchorForward() - lots[index].radius());
        }
        return Math.max(-STREET_TAIL, last - STREET_END);
    }

    private static double segmentDistance(double px, double pz, double ax, double az, double bx, double bz) {
        double dx = bx - ax;
        double dz = bz - az;
        double lengthSquared = (dx * dx) + (dz * dz);
        double t = lengthSquared > 0.0D ? clamp01((((px - ax) * dx) + ((pz - az) * dz)) / lengthSquared) : 0.0D;
        return Math.sqrt(squaredDistance(px, pz, ax + (dx * t), az + (dz * t)));
    }

    private static double streetCurve(double forward, double bend, double setback, long seed) {
        double envelope = forward <= 0.0D ? 0.0D : Math.sin(Math.PI * Math.min(1.0D, forward / setback));
        return (bend * envelope) + (sampleSignedNoise(forward, seed ^ 0xD6E8FEB86659FD93L, 9.0D) * 0.9D * envelope);
    }

    private static double driveDistance(Farm farm, double relativeX, double relativeZ) {
        double forward = (relativeX * farm.normalX()) + (relativeZ * farm.normalZ());
        double lateral = (relativeX * -farm.normalZ()) + (relativeZ * farm.normalX());
        if (forward < 0.0D || forward > farm.setback()) {
            return Double.MAX_VALUE;
        }
        double envelope = Math.sin(Math.PI * (forward / farm.setback()));
        double curve = (farm.bend() * envelope) + (sampleSignedNoise(forward, farm.seed() ^ 0xD6E8FEB86659FD93L, 9.0D) * 0.9D * envelope);
        return Math.abs(lateral - curve);
    }

    private static Ground border(Ground ground) {
        return ground == Ground.FIELD_EDGE_COARSE || ground == Ground.FIELD_WHEAT ? Ground.FIELD_EDGE_COARSE : Ground.FIELD_EDGE_PARCHED;
    }

    private static double squaredDistance(double ax, double az, double bx, double bz) {
        double dx = ax - bx;
        double dz = az - bz;
        return (dx * dx) + (dz * dz);
    }

    private static double sampleSignedNoise2D(double x, double z, double scale, long seed) {
        return (sampleValueNoise2D(x, z, scale, seed) * 2.0D) - 1.0D;
    }

    private static double sampleValueNoise2D(double x, double z, double scale, long seed) {
        double scaledX = x / scale;
        double scaledZ = z / scale;
        int cellX = (int) Math.floor(scaledX);
        int cellZ = (int) Math.floor(scaledZ);
        double progressX = scaledX - cellX;
        double progressZ = scaledZ - cellZ;
        progressX = progressX * progressX * (3.0D - (2.0D * progressX));
        progressZ = progressZ * progressZ * (3.0D - (2.0D * progressZ));

        double northWest = unitDouble(hash2D(cellX, cellZ) ^ seed);
        double northEast = unitDouble(hash2D(cellX + 1, cellZ) ^ seed);
        double southWest = unitDouble(hash2D(cellX, cellZ + 1) ^ seed);
        double southEast = unitDouble(hash2D(cellX + 1, cellZ + 1) ^ seed);

        double north = northWest + ((northEast - northWest) * progressX);
        double south = southWest + ((southEast - southWest) * progressX);
        return north + ((south - north) * progressZ);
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
        return Math.floorDiv(value, divisor);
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

    private enum FieldType {
        WHEAT,
        SPENT,
        HALF_SPENT,
        PARCHED,
        HALF_PARCHED;

        private static final double[] WEIGHTS = {0.08D, 0.32D, 0.17D, 0.28D, 0.15D};

        private static FieldType select(double roll) {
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

    private enum FarmZone {
        NONE,
        BORDER,
        CLEAR
    }

    public record GroundSample(Ground ground, BranchType marker) {
        public static final GroundSample NONE = new GroundSample(Ground.NONE, BranchType.NONE);
    }

    private static final class Caches {
        private final int generation;
        private final Map<Long, Farm> farms = new HashMap<>();
        private final Map<Long, FarmGate> gates = new HashMap<>();

        private Caches(int generation) {
            this.generation = generation;
        }
    }

    private record Site(long id, long seed, double x, double z) {
    }

    private record Edge(double distance, double coreHalfWidth, int along, double alongExact, long seed, long sideSeed,
                        double midX, double midZ, double tangentX, double tangentZ, double inwardX, double inwardZ, long homeId) {
        private double roadDistance() {
            return distance - coreHalfWidth;
        }
    }

    private record Farm(boolean present, double yardX, double yardZ, double normalX, double normalZ, double bend, long seed, BranchType type, int markerX, int markerZ, Plot[] plots, double setback, Lot[] lots, Alley alley, double tail) {
        private static final Farm NONE = new Farm(false, 0.0D, 0.0D, 0.0D, 0.0D, 0.0D, 0L, BranchType.NONE, 0, 0, new Plot[0], FARM_SETBACK, new Lot[0], Alley.NONE, -STREET_TAIL);

        private boolean town() {
            return lots.length > 0;
        }
    }

    private record Lot(double x, double z, double radius, int markerX, int markerZ, BranchType type, double anchorForward, double anchorLateral, double forward, double lateral) {
    }

    private record Alley(double forward, double lateral, double dirForward, double dirLateral, double length) {
        private static final Alley NONE = new Alley(0.0D, 0.0D, 0.0D, 0.0D, 0.0D);
    }

    private record Plot(double x, double z, double radiusA, double radiusB, double bound, double cos, double sin, long seed, FieldType type) {
    }

    public record FarmMarker(int x, int z, BranchType type, int yardX, int yardZ, long seed) {
    }

    public record FarmGate(boolean present, int x, int z, int roadX, int roadZ, int sideX, int sideZ, long seed) {
        private static final FarmGate NONE = new FarmGate(false, 0, 0, 0, 0, 0, 0, 0L);
    }

    private record FarmSample(Ground ground, BranchType marker, FarmZone zone) {
        private static final FarmSample NONE = new FarmSample(Ground.NONE, BranchType.NONE, FarmZone.NONE);
    }
}
