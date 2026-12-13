package net.satisfy.harvestfall.core.world.structure;

import dev.architectury.event.events.common.TickEvent;
import dev.architectury.networking.NetworkManager;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.satisfy.harvestfall.Harvestfall;
import net.satisfy.harvestfall.core.network.MineSyncPayload;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

public final class MineTracker {
    public static final ResourceKey<Structure> MINE = ResourceKey.create(Registries.STRUCTURE, Harvestfall.identifier("the_hollow_seam"));
    private static final int INTERVAL = 20;
    private static final int RESYNC = 100;
    private static final String STEAM_ROOM = "harvestfall:mine/steam_room";
    private static final String ENTRANCE = "harvestfall:mine/mine_entrance";
    private static final String FARMHOUSE = "harvestfall:mine/farmhouse";
    private static final String SMALL_SILO = "harvestfall:mine/small_mine_silo";
    private static final String SMALL_ENTRANCE = "harvestfall:mine/small_mine_entrance";
    private static final String LEVEL_1 = "harvestfall:mine/level_1/";
    private static final String LEVEL_2 = "harvestfall:mine/level_2/";
    private static final String LEVEL_3 = "harvestfall:mine/level_3/";
    private static final String BOSS_ROOM = "harvestfall:mine/hoedown_showdown";
    private static final Set<ServerPlayer> INSIDE = Collections.newSetFromMap(new WeakHashMap<>());

    private MineTracker() {
    }

    public static void init() {
        TickEvent.SERVER_LEVEL_POST.register(MineTracker::tick);
    }

    public static @Nullable StructureStart mineAt(ServerLevel level, BlockPos pos) {
        Structure mine = level.registryAccess().registryOrThrow(Registries.STRUCTURE).get(MINE);
        if (mine == null) {
            return null;
        }
        StructureStart start = level.structureManager().getStructureWithPieceAt(pos, mine);
        return start.isValid() ? start : null;
    }

    public static boolean inSteamRoom(ServerLevel level, BlockPos pos) {
        return pieceAt(level, pos).contains(STEAM_ROOM);
    }

    public static int floorAt(ServerLevel level, BlockPos pos) {
        String piece = pieceAt(level, pos);
        if (piece.contains(ENTRANCE) || piece.contains(SMALL_ENTRANCE) || piece.contains(LEVEL_1)) {
            return 1;
        }
        if (piece.contains(LEVEL_2) || piece.contains(STEAM_ROOM)) {
            return 2;
        }
        if (piece.contains(LEVEL_3) || piece.contains(BOSS_ROOM)) {
            return 3;
        }
        return 0;
    }

    private static String pieceAt(ServerLevel level, BlockPos pos) {
        StructureStart start = mineAt(level, pos);
        if (start == null) {
            return "";
        }
        for (StructurePiece piece : start.getPieces()) {
            if (piece instanceof PoolElementStructurePiece pool && piece.getBoundingBox().isInside(pos)) {
                return pool.getElement().toString();
            }
        }
        return "";
    }

    public static boolean underground(ServerLevel level, BlockPos pos) {
        if (mineAt(level, pos) == null) {
            return false;
        }
        String piece = pieceAt(level, pos);
        return !piece.contains(FARMHOUSE) && !piece.contains(SMALL_SILO);
    }

    public static boolean small(StructureStart start) {
        for (StructurePiece piece : start.getPieces()) {
            if (piece instanceof PoolElementStructurePiece pool && pool.getElement().toString().contains(SMALL_SILO)) {
                return true;
            }
        }
        return false;
    }

    private static void tick(ServerLevel level) {
        if (level.getGameTime() % INTERVAL != 0) {
            return;
        }
        for (ServerPlayer player : level.players()) {
            boolean inside = underground(level, player.blockPosition());
            if (inside == INSIDE.contains(player) && level.getGameTime() % RESYNC != 0) {
                continue;
            }
            if (inside) {
                INSIDE.add(player);
            } else {
                INSIDE.remove(player);
            }
            NetworkManager.sendToPlayer(player, new MineSyncPayload(inside));
        }
    }
}
