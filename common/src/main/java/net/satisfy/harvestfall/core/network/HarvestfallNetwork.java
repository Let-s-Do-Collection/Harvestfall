package net.satisfy.harvestfall.core.network;

import dev.architectury.networking.NetworkManager;
import dev.architectury.platform.Platform;
import dev.architectury.utils.Env;
import net.minecraft.server.level.ServerLevel;
import net.satisfy.harvestfall.client.StaggeredClientState;
import net.minecraft.server.level.ServerPlayer;

public class HarvestfallNetwork {
    public static void init() {
        if (Platform.getEnvironment() == Env.CLIENT) {
            NetworkManager.registerReceiver(NetworkManager.s2c(), StaggeredSyncPayload.TYPE, StaggeredSyncPayload.CODEC, (payload, context) -> context.queue(() -> StaggeredClientState.handle(payload)));
        } else {
            NetworkManager.registerS2CPayloadType(StaggeredSyncPayload.TYPE, StaggeredSyncPayload.CODEC);
        }
    }

    public static void syncStaggered(ServerPlayer player, int duration) {
        if (player.level() instanceof ServerLevel level) {
            level.getChunkSource().broadcast(player, NetworkManager.toPacket(NetworkManager.s2c(), new StaggeredSyncPayload(player.getId(), duration), level.registryAccess()));
        }
    }
}
