package net.satisfy.harvestfall.core.world.biome.surface;

import static net.satisfy.harvestfall.core.world.biome.surface.FarmLayout.*;
import static net.satisfy.harvestfall.core.world.biome.surface.FarmGround.*;
import static net.satisfy.harvestfall.core.world.biome.surface.RoadNoise.*;
import static net.satisfy.harvestfall.core.world.biome.surface.HarvestfallRoadLayer.*;

final class RoadNetwork {
    private RoadNetwork() {
    }

    static final int SITE_CELL = 168;

    static final int SITE_MARGIN = 22;

    static final int SITE_SEARCH = 2;

    static final double WARP_SCALE = 220.0D;

    static final double WARP_AMPLITUDE = 38.0D;

    static final double WARP_MEANDER_SCALE = 78.0D;

    static final double WARP_MEANDER_AMPLITUDE = 24.0D;

    static final double WARP_DETAIL_SCALE = 57.0D;

    static final double WARP_DETAIL_AMPLITUDE = 4.0D;

    static final double EDGE_TOLERANCE = 0.75D;

    static final double ROAD_FADE = 1.5D;

    static final double BORDER_WIDTH = 1.0D;

    static final double MIN_HALF_WIDTH = 2.0D;

    static final double ROAD_MAX_HALF_WIDTH = 2.75D;

    static final double ROUTE_REACH = 70.0D;

    static double warpedX(double x, double z) {
        return x + (sampleSignedNoise2D(x, z, WARP_SCALE, 0x4F1BBCDCBFA54001L) * WARP_AMPLITUDE)
                + (sampleSignedNoise2D(x, z, WARP_MEANDER_SCALE, 0x8A5CD789635D2DFFL) * WARP_MEANDER_AMPLITUDE)
                + (sampleSignedNoise2D(x, z, WARP_DETAIL_SCALE, 0x94D049BB133111EBL) * WARP_DETAIL_AMPLITUDE);
    }

    static double warpedZ(double x, double z) {
        return z + (sampleSignedNoise2D(x, z, WARP_SCALE, 0x6A09E667F3BCC909L) * WARP_AMPLITUDE)
                + (sampleSignedNoise2D(x, z, WARP_MEANDER_SCALE, 0x121625E8A15B2A7FL) * WARP_MEANDER_AMPLITUDE)
                + (sampleSignedNoise2D(x, z, WARP_DETAIL_SCALE, 0x2545F4914F6CDD1DL) * WARP_DETAIL_AMPLITUDE);
    }

    static Site[] nearbySites(double px, double pz) {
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

    static Site site(int cellX, int cellZ) {
        long id = ((long) cellX << 32) ^ (cellZ & 0xFFFFFFFFL);
        long seed = hash2D(cellX, cellZ);
        double siteX = (cellX * (double) SITE_CELL) + SITE_MARGIN + rangedInt(seed ^ 0x9E3779B97F4A7C15L, 0, SITE_CELL - (SITE_MARGIN * 2));
        double siteZ = (cellZ * (double) SITE_CELL) + SITE_MARGIN + rangedInt(seed ^ 0xBF58476D1CE4E5B9L, 0, SITE_CELL - (SITE_MARGIN * 2));
        return new Site(id, seed, siteX, siteZ);
    }

    static Site nearestSite(Site[] sites, double px, double pz) {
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

    static Edge[] collectEdges(double px, double pz, Site home, Site[] sites) {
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

    static long edgeSeed(Site first, Site second) {
        return hash1D((int) (first.id() ^ (first.id() >>> 32)), second.seed() ^ 0x3C6EF372FE94F82BL);
    }

    static boolean isOnVoronoiEdge(double footX, double footZ, Site home, Site other, Site[] sites) {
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

    static double sampleCoreHalfWidth(int along, long edgeSeed) {
        double base = 2.0D + (unitDouble(edgeSeed ^ 0x9FB21C651E98DF25L) * 0.75D);
        double sway = sampleSignedNoise(along - 7.0D, edgeSeed ^ 0x165667B19E3779F9L, 13.0D) * 0.35D;
        return Math.max(MIN_HALF_WIDTH, Math.min(ROAD_MAX_HALF_WIDTH, base + sway));
    }

    static Ground sampleRoadGround(int x, int z, Edge edge) {
        return sampleTrackGround(x, z, edge.distance(), edge.coreHalfWidth(), ROAD_FADE, 0.0D);
    }

    static Ground sampleTrackGround(int x, int z, double distance, double halfWidth, double fade, double wear) {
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

    static double distanceToParcelEdge(double px, double pz, Site home, Site[] sites) {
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

    static double[] unwarp(double px, double pz) {
        double worldX = px;
        double worldZ = pz;
        for (int iteration = 0; iteration < 4; iteration++) {
            worldX += px - warpedX(worldX, worldZ);
            worldZ += pz - warpedZ(worldX, worldZ);
        }
        return new double[]{worldX, worldZ};
    }

    static Ground border(Ground ground) {
        return ground == Ground.FIELD_EDGE_COARSE || ground == Ground.FIELD_WHEAT ? Ground.FIELD_EDGE_COARSE : Ground.FIELD_EDGE_PARCHED;
    }

    record Site(long id, long seed, double x, double z) {
    }

    record Edge(double distance, double coreHalfWidth, int along, double alongExact, long seed, long sideSeed,
                        double midX, double midZ, double tangentX, double tangentZ, double inwardX, double inwardZ, long homeId) {
        double roadDistance() {
            return distance - coreHalfWidth;
        }
    }
}
