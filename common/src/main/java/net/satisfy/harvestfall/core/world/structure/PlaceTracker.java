package net.satisfy.harvestfall.core.world.structure;

import dev.architectury.event.events.common.TickEvent;
import dev.architectury.networking.NetworkManager;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.satisfy.harvestfall.core.network.PlaceSyncPayload;
import net.satisfy.harvestfall.core.world.biome.surface.HarvestfallRoadLayer;

import java.util.Map;
import java.util.OptionalLong;
import java.util.WeakHashMap;

public final class PlaceTracker {
    public static final String HOLLOW_SEAM = "structure.harvestfall.the_hollow_seam";
    public static final String TOWN = "structure.harvestfall.millbrook";
    private static final String SMALL_MINE = "structure.harvestfall.small_mine.";
    private static final String FARMSTEAD = "structure.harvestfall.farmstead.";
    private static final int SMALL_MINE_NAMES = 9;
    private static final int FARMSTEAD_NAMES = 45;
    private static final int INTERVAL = 20;
    private static final double TOWN_MARGIN = 8.0D;
    private static final double YARD_REACH = 24.0D;
    private static final Map<ServerPlayer, String> PLACES = new WeakHashMap<>();

    private PlaceTracker() {
    }

    public static void init() {
        TickEvent.SERVER_LEVEL_POST.register(PlaceTracker::tick);
    }

    private static void tick(ServerLevel level) {
        if (level.getGameTime() % INTERVAL != 0) {
            return;
        }
        for (ServerPlayer player : level.players()) {
            String place = level.dimension() == Level.OVERWORLD ? placeAt(level, player.blockPosition()) : "";
            if (!place.equals(PLACES.put(player, place))) {
                NetworkManager.sendToPlayer(player, new PlaceSyncPayload(place));
            }
        }
    }

    private static String placeAt(ServerLevel level, BlockPos pos) {
        if (MineTracker.underground(level, pos)) {
            StructureStart mine = MineTracker.mineAt(level, pos);
            if (mine != null && MineTracker.small(mine)) {
                return SMALL_MINE + Math.floorMod(HarvestfallRoadLayer.hash2D(mine.getChunkPos().x, mine.getChunkPos().z), SMALL_MINE_NAMES);
            }
            return HOLLOW_SEAM;
        }
        if (HarvestfallRoadLayer.inTown(pos.getX(), pos.getZ(), TOWN_MARGIN)) {
            return TOWN;
        }
        OptionalLong farm = HarvestfallRoadLayer.farmsteadAt(pos.getX(), pos.getZ(), YARD_REACH);
        if (farm.isPresent()) {
            return FARMSTEAD + Math.floorMod(farm.getAsLong() ^ (farm.getAsLong() >>> 29), FARMSTEAD_NAMES);
        }
        return "";
    }
}
